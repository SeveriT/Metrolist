package com.metrolist.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.metrolist.shared.ui.navigation.LocalRootContentActive

/**
 * Fork: lets the navbar's action button start the visible page's music: Play on albums, playlists and podcasts,
 * Shuffle on song lists and History, Radio on artists.
 */
object CollectionPlayRemote {
    enum class Kind { PLAY, SHUFFLE, RADIO }

    class Action(
        val kind: Kind,
        val run: () -> Unit,
    )

    /** The visible page's action, or null when it has none. */
    var action by mutableStateOf<Action?>(null)
        private set

    @Composable
    fun Register(
        kind: Kind = Kind.PLAY,
        enabled: Boolean = true,
        onAction: () -> Unit,
    ) {
        val active = LocalRootContentActive.current && enabled
        val currentOnAction by rememberUpdatedState(onAction)
        DisposableEffect(active, kind) {
            if (!active) return@DisposableEffect onDispose {}
            val registered = Action(kind) { currentOnAction() }
            action = registered
            onDispose { if (action === registered) action = null }
        }
    }
}
