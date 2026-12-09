package com.metrolist.shared.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.metrolist.shared.ui.navigation.LocalRootContentActive

/** Fork: lets the navbar's Play button on album and playlist pages start the page's songs, like its Play button. */
object CollectionPlayRemote {
    /** The visible album or playlist page's Play action, or null when none is showing. */
    var play by mutableStateOf<(() -> Unit)?>(null)
        private set

    @Composable
    fun Register(onPlay: () -> Unit) {
        val active = LocalRootContentActive.current
        val currentOnPlay by rememberUpdatedState(onPlay)
        DisposableEffect(active) {
            if (!active) return@DisposableEffect onDispose {}
            val handler: () -> Unit = { currentOnPlay() }
            play = handler
            onDispose { if (play === handler) play = null }
        }
    }
}
