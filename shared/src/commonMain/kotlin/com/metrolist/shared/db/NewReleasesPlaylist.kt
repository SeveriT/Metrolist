package com.metrolist.shared.db

import com.metrolist.shared.api.YouTubeRepository
import com.metrolist.shared.api.isAlbumBrowseId
import com.metrolist.shared.db.entities.PlaylistEntity
import com.metrolist.shared.db.entities.PlaylistSongMap
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.new_releases_playlist
import com.metrolist.shared.generated.resources.new_releases_playlist_description
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playlist.PlaylistChanges
import com.metrolist.shared.settings.BlockedContent
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock
import kotlin.time.Instant

/*
 * Fork: "New releases for you", a Release Radar style playlist rebuilt once a week, after Friday.
 *
 * YouTube Music gives releases only a year, so "new" comes from two places:
 *  1. YouTube Music's New releases page (the last couple of weeks in the content country) by artists you listen to;
 *  2. releases that appeared on those artists' pages since last week's check (each artist's releases are remembered).
 * The rest is filled from the New releases page with artists similar to yours ("Fans might also like" on your top
 * artists' pages), never with unrelated picks. Blocked artists and songs never get in.
 */

const val NEW_RELEASES_PLAYLIST_ID = "LP_FORK_NEW_RELEASES"

/** Cover key; keys with this prefix are drawn by AutoPlaylistThumbnail via libraryCover. */
const val NEW_RELEASES_PLAYLIST_ICON = "auto_playlist_icon_new_releases"

private const val DAY_MS = 86_400_000L
private const val HISTORY_WINDOW_MS = 90 * DAY_MS
private const val TOP_ARTIST_COUNT = 30
private const val TRACK_LIMIT = 50
private const val TRACKS_PER_RELEASE = 3
private const val SIMILAR_PICKS = 15
private const val REMEMBERED_RELEASES_PER_ARTIST = 40
private const val PARALLEL_REQUESTS = 4

/** Bump when the way the playlist is built changes, so an update rebuilds it without waiting for Friday. */
private const val BUILD_VERSION = 2

private val refreshMutex = Mutex()
private val json = Json { ignoreUnknownKeys = true }

fun isNewReleasesPlaylistId(id: String): Boolean = id == NEW_RELEASES_PLAYLIST_ID

/** Hour on Friday (local time) when a new week starts, so the playlist has the night's releases. */
private const val WEEK_START_HOUR = 5

/**
 * Week number that changes every Friday at [WEEK_START_HOUR]:00 local time
 * (1970-01-01 was a Thursday, so day 1 is a Friday). Hours before it count as the previous day.
 */
internal fun releaseWeekKey(
    nowMs: Long,
    zone: TimeZone = TimeZone.currentSystemDefault(),
): Int {
    val local = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(zone)
    val days = local.date.toEpochDays().toLong() - if (local.hour < WEEK_START_HOUR) 1 else 0
    return (days - 1).floorDiv(7L).toInt()
}

/** Rebuilds the playlist once per week (Friday 05:00 to Friday 05:00); cheap no-op otherwise. */
suspend fun MusicDatabase.refreshNewReleasesPlaylist(
    repository: YouTubeRepository,
    nowMs: Long = Clock.System.now().toEpochMilliseconds(),
) {
    val settings = Settings.shared
    if (!settings.newReleasesPlaylistEnabled) {
        // Turning it back on rebuilds it straight away.
        if (settings.newReleasesWeek != -1) settings.newReleasesWeek = -1
        if (dao().findPlaylistEntity(NEW_RELEASES_PLAYLIST_ID) != null) {
            dao().deletePlaylistById(NEW_RELEASES_PLAYLIST_ID)
            PlaylistChanges.notifyChanged(NEW_RELEASES_PLAYLIST_ID)
        }
        return
    }
    val week = releaseWeekKey(nowMs)
    if (settings.newReleasesWeek == week && settings.newReleasesBuildVersion >= BUILD_VERSION) {
        // Keep the name and description current (app language changes, older builds without a description).
        val existing = dao().findPlaylistEntity(NEW_RELEASES_PLAYLIST_ID) ?: return
        val name = getString(Res.string.new_releases_playlist)
        val description = getString(Res.string.new_releases_playlist_description)
        if (existing.name != name || existing.description != description) {
            dao().upsert(existing.copy(name = name, description = description))
            PlaylistChanges.notifyChanged(NEW_RELEASES_PLAYLIST_ID)
        }
        return
    }
    if (!PlaybackNetworkStateStore.current.connected) return
    if (!refreshMutex.tryLock()) return
    try {
        buildNewReleasesPlaylist(repository, nowMs, week)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        // Try again on the next library load.
    } finally {
        refreshMutex.unlock()
    }
}

private suspend fun MusicDatabase.buildNewReleasesPlaylist(
    repository: YouTubeRepository,
    nowMs: Long,
    week: Int,
) {
    val settings = Settings.shared
    val artists =
        historyArtistStatistics(nowMs - HISTORY_WINDOW_MS, nowMs)
            .filter { !it.id.isNullOrBlank() && !BlockedContent.isArtistBlocked(it.id) }
            .sortedWith(compareByDescending<HistoryArtistStatistic> { it.playCount }.thenByDescending { it.playTimeMs })
            .take(TOP_ARTIST_COUNT)
    if (artists.isEmpty()) return
    val artistIds = artists.mapNotNull { it.id }.toSet()
    val artistNames = artists.map { it.name.trim().lowercase() }.toSet()
    val currentYear = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(TimeZone.currentSystemDefault()).year

    val newReleasesPage =
        repository
            .getBrowseItems("FEmusic_new_releases_albums")
            .filterIsInstance<AlbumItem>()
            .filterNot(BlockedContent::isBlocked)
    val byYourArtists = LinkedHashMap<String, AlbumItem>()
    newReleasesPage
        .filter { album -> album.artists.any { it.id in artistIds || it.name.trim().lowercase() in artistNames } }
        .forEach { byYourArtists[it.id] = it }

    val remembered: Map<String, List<String>> =
        settings.newReleasesSeenJson
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { json.decodeFromString<Map<String, List<String>>>(it) }.getOrNull() }
            .orEmpty()
    val gate = Semaphore(PARALLEL_REQUESTS)
    val artistPages: List<Triple<String, List<AlbumItem>, List<ArtistItem>>> =
        coroutineScope {
            artists
                .mapNotNull { it.id }
                .map { id ->
                    async {
                        gate.withPermit {
                            val page = runCatching { repository.getArtist(id) }.getOrNull() ?: return@withPermit null
                            val items = page.sections.values.flatten()
                            val releases =
                                items
                                    .filterIsInstance<AlbumItem>()
                                    .filter { it.id.isAlbumBrowseId() }
                                    .distinctBy { it.id }
                            Triple(id, releases, items.filterIsInstance<ArtistItem>())
                        }
                    }
                }.awaitAll()
                .filterNotNull()
        }
    for ((artistId, releases, _) in artistPages) {
        // An artist checked for the first time has nothing to compare with, so only the New releases page counts for them.
        val before = remembered[artistId] ?: continue
        releases
            .filter { it.id !in before && (it.year?.trim()?.toIntOrNull() ?: currentYear) >= currentYear - 1 }
            .filterNot(BlockedContent::isBlocked)
            .forEach { byYourArtists.putIfAbsent(it.id, it) }
    }

    val songs = mutableListOf<SongItem>()
    suspend fun addFrom(
        release: AlbumItem,
        count: Int,
    ) {
        val tracks =
            runCatching { repository.getAlbum(release.id, loadAllPages = false) }
                .getOrNull()
                ?.songs
                .orEmpty()
                .filterNot { it.isUnavailable || BlockedContent.isBlocked(it) }
        songs += tracks.take(count)
    }
    for (release in byYourArtists.values) {
        if (songs.size >= TRACK_LIMIT) break
        addFrom(release, TRACKS_PER_RELEASE)
    }

    // Similar artists, scored by how many of your top artists list them.
    val similarScore = HashMap<String, Int>()
    artistPages
        .flatMap { it.third }
        .filter { it.id !in artistIds && !BlockedContent.isArtistBlocked(it.id) }
        .forEach { artist ->
            for (key in listOf(artist.id, artist.title.trim().lowercase())) similarScore[key] = (similarScore[key] ?: 0) + 1
        }
    fun score(album: AlbumItem): Int =
        album.artists.maxOfOrNull { maxOf(it.id?.let(similarScore::get) ?: 0, similarScore[it.name.trim().lowercase()] ?: 0) } ?: 0
    newReleasesPage
        .filter { it.id !in byYourArtists }
        .map { it to score(it) }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .take(SIMILAR_PICKS)
        .forEach { (album, _) -> if (songs.size < TRACK_LIMIT) addFrom(album, 1) }

    writeNewReleasesPlaylist(songs.distinctBy { it.id }.take(TRACK_LIMIT), nowMs)

    val updated = remembered.toMutableMap()
    artistPages.forEach { (id, releases, _) -> updated[id] = releases.map { it.id }.take(REMEMBERED_RELEASES_PER_ARTIST) }
    settings.newReleasesSeenJson = json.encodeToString(updated)
    settings.newReleasesWeek = week
    settings.newReleasesBuildVersion = BUILD_VERSION
}

private suspend fun MusicDatabase.writeNewReleasesPlaylist(
    songs: List<SongItem>,
    nowMs: Long,
) {
    val dao = dao()
    val existing = dao.findPlaylistEntity(NEW_RELEASES_PLAYLIST_ID)
    if (songs.isEmpty()) {
        if (existing != null) dao.deletePlaylistById(NEW_RELEASES_PLAYLIST_ID)
        PlaylistChanges.notifyChanged(NEW_RELEASES_PLAYLIST_ID)
        return
    }
    val now = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(TimeZone.UTC)
    val name = getString(Res.string.new_releases_playlist)
    val description = getString(Res.string.new_releases_playlist_description)
    withDatabaseTransaction {
        val entity =
            PlaylistEntity(
                id = NEW_RELEASES_PLAYLIST_ID,
                name = name,
                description = description,
                browseId = null,
                createdAt = existing?.createdAt ?: now,
                lastUpdateTime = now,
                isEditable = false,
                bookmarkedAt = existing?.bookmarkedAt ?: now,
                isLocal = true,
                customThumbnailUrl = existing?.customThumbnailUrl,
            )
        dao.upsert(entity)
        dao.clearPlaylist(NEW_RELEASES_PLAYLIST_ID)
        songs.forEachIndexed { index, song ->
            dao.upsertHistorySong(song)
            dao.insert(PlaylistSongMap(playlistId = NEW_RELEASES_PLAYLIST_ID, songId = song.id, position = index))
        }
        dao.playlistPreviewThumbnails(NEW_RELEASES_PLAYLIST_ID).firstOrNull()?.let { thumbnail ->
            dao.upsert(entity.copy(thumbnailUrl = thumbnail))
        }
    }
    PlaylistChanges.notifyChanged(NEW_RELEASES_PLAYLIST_ID)
}
