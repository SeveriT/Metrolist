package com.metrolist.shared.playback

import com.metrolist.shared.model.QueuePlaylist
import com.metrolist.shared.model.SongItem

const val QUEUE_SOURCE_ADDED_MANUALLY = "metrolist:queue-source:added-manually"
const val QUEUE_SOURCE_AUTO_MIX = "metrolist:queue-source:auto-mix"
const val QUEUE_SOURCE_RECOMMENDED = "metrolist:queue-source:recommended"

// Fork: recommendations Smart shuffle mixes in between a playlist's songs.
const val QUEUE_SOURCE_SMART_SHUFFLE = "metrolist:queue-source:smart-shuffle"

fun String?.isSmartShuffleQueueSource(): Boolean = this == QUEUE_SOURCE_SMART_SHUFFLE

/**
 * Fork: which queue entries the queue lists as suggested. Recommendations always are; autoplay's first
 * songs (auto mix) are too once a playlist or album (two or more of your own songs) has run out, so the
 * queue shows where it ends. A radio started from one song keeps its mix as the queue itself.
 */
fun suggestedQueueFlags(sources: List<String?>): List<Boolean> {
    var ownSongs = 0
    return sources.map { source ->
        when {
            source.isRecommendedQueueSource() -> true
            source.isAutoMixQueueSource() -> ownSongs >= 2
            else -> {
                if (!source.isSmartShuffleQueueSource()) ownSongs++
                false
            }
        }
    }
}

fun String?.isRecommendedQueueSource(): Boolean = this == QUEUE_SOURCE_RECOMMENDED || this == "Recommended"

fun String?.isAutoMixQueueSource(): Boolean = this == QUEUE_SOURCE_AUTO_MIX

fun String?.isRecommendationGeneratedQueueSource(): Boolean = isRecommendedQueueSource() || isAutoMixQueueSource()

fun SongItem.asManuallyAddedQueueItem(): SongItem = copy(queueSourceTitle = QUEUE_SOURCE_ADDED_MANUALLY)

/** The index after the songs the user queued right behind the current one. */
internal fun List<SongItem>.queuedSongsEnd(currentIndex: Int): Int {
    var end = (currentIndex + 1).coerceIn(0, size)
    while (end < size && this[end].queueSourceTitle == QUEUE_SOURCE_ADDED_MANUALLY) end++
    return end
}

/** The songs the user queued next to the one at [index] in the unshuffled order. Shuffle alone never puts a song in it. */
internal fun List<SongItem>.queuedBlock(index: Int): IntRange {
    if (index !in indices) return IntRange.EMPTY
    var start = index
    while (start > 0 && this[start - 1].queueSourceTitle == QUEUE_SOURCE_ADDED_MANUALLY) start--
    return start until queuedSongsEnd(index)
}

fun queuePlaylist(
    id: String?,
    title: String?,
): QueuePlaylist? {
    val playlistId = id?.removePrefix("VL")?.takeIf(String::isNotBlank)
    val name = title?.takeIf(String::isNotBlank)
    return if (playlistId == null && name == null) null else QueuePlaylist(playlistId, name)
}

fun SongItem.fromPlaylist(playlist: QueuePlaylist?): SongItem = if (playlist == null) this else copy(queuePlaylist = playlist)

fun List<SongItem>.fromPlaylist(playlist: QueuePlaylist?): List<SongItem> =
    if (playlist == null) this else map { it.copy(queuePlaylist = playlist) }

fun List<SongItem>.fromPlaylist(
    id: String?,
    title: String?,
): List<SongItem> = fromPlaylist(queuePlaylist(id, title))
