package com.metrolist.shared.playback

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

fun SongItem.asManuallyAddedQueueItem(): SongItem =
    copy(
        queueSourceTitle =
            queueSourceTitle
                ?.takeUnless(String::isRecommendationGeneratedQueueSource)
                ?: QUEUE_SOURCE_ADDED_MANUALLY,
    )

private fun String?.queuePlaylistId(): String? = this?.removePrefix("VL")?.takeIf(String::isNotBlank)

fun SongItem.fromPlaylist(playlistId: String?): SongItem = playlistId.queuePlaylistId()?.let { copy(queuePlaylistId = it) } ?: this

fun List<SongItem>.fromPlaylist(playlistId: String?): List<SongItem> {
    val id = playlistId.queuePlaylistId() ?: return this
    return map { it.copy(queuePlaylistId = id) }
}
