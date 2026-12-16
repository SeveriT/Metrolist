package com.metrolist.shared.ui.screens

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.settings.Settings

/** Fork: playlists pinned to the top of Library. Pinned playlists can be dragged into any order with a long press. */
object LibraryPins {
    fun ids(): List<String> = parse(Settings.shared.pinnedLibraryPlaylists)

    fun parse(stored: String): List<String> = stored.split('\n').filter(String::isNotBlank).distinct()

    fun isPinned(item: YTItem): Boolean = item is PlaylistItem && item.id in ids()

    fun toggle(item: PlaylistItem) {
        val current = ids()
        save(if (item.id in current) current - item.id else current + item.id)
    }

    fun save(ids: List<String>) {
        Settings.shared.pinnedLibraryPlaylists = ids.distinct().joinToString("\n")
    }
}

/** Puts pinned playlists first, in pinned order; everything else keeps its sorted position. */
internal fun List<YTItem>.withPinnedPlaylistsFirst(pinnedIds: List<String>): List<YTItem> {
    if (pinnedIds.isEmpty()) return this
    val rank = pinnedIds.withIndex().associate { (index, id) -> id to index }
    val pinned = filter { it is PlaylistItem && it.id in rank }.sortedBy { rank.getValue(it.id) }
    if (pinned.isEmpty()) return this
    val pinnedSet = pinned.toSet()
    return pinned + filterNot { it in pinnedSet }
}

/** Moves [fromId] to [toId]'s place in the pinned order. */
internal fun List<String>.movePinned(
    fromId: String,
    toId: String,
): List<String> {
    val from = indexOf(fromId)
    val to = indexOf(toId)
    if (from < 0 || to < 0 || from == to) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

/**
 * Fork: given to a pinned playlist's item container on Android: builds the long-press drag modifier.
 * [onLongPressWithoutMove] runs when the long press ends without moving, so the item menu still opens.
 */
val LocalLibraryPinDrag = compositionLocalOf<((onLongPressWithoutMove: () -> Unit) -> Modifier)?> { null }
