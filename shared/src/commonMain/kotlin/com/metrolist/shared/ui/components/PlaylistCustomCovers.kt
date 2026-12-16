package com.metrolist.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import com.metrolist.shared.db.MusicDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.mp.KoinPlatform

/**
 * Fork: the covers the user set on their playlists, keyed by every id a playlist can appear under
 * (local id, YouTube browse id, with or without the "VL" / "local:" prefixes). Speed Dial pins, Home
 * shelves and search results only carry YouTube's thumbnail, so covers are looked up here when drawn.
 */
object PlaylistCustomCovers {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val covers: StateFlow<Map<String, String>> by lazy {
        val dao = KoinPlatform.getKoinOrNull()?.getOrNull<MusicDatabase>()?.dao()
        (dao?.customPlaylistCovers() ?: emptyFlow())
            .map { rows ->
                buildMap {
                    rows.forEach { row ->
                        val cover = row.customThumbnailUrl?.takeIf(String::isNotBlank) ?: return@forEach
                        put(key(row.id), cover)
                        row.browseId?.takeIf(String::isNotBlank)?.let { put(key(it), cover) }
                    }
                }
            }.stateIn(scope, SharingStarted.Eagerly, emptyMap())
    }

    fun key(id: String): String = id.removePrefix("local:").removePrefix("VL")

    fun coverFor(
        covers: Map<String, String>,
        id: String,
    ): String? = covers[key(id)]
}

@Composable
fun rememberPlaylistCustomCovers(): State<Map<String, String>> = PlaylistCustomCovers.covers.collectAsState()
