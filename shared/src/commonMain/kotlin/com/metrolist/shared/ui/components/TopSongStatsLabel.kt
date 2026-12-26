package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.n_time
import com.metrolist.shared.generated.resources.top_song_average_play
import com.metrolist.shared.ui.screens.statisticsDuration
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Fork: beside a Top 100 song, "42 times · avg 3:24" (real plays and average listening time) over the
 * capped total the ranking uses.
 */
@Composable
fun TopSongStatsLabel(
    playCount: Int,
    playTimeMs: Long,
    rankTimeMs: Long,
    modifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.End, modifier = modifier.padding(start = 8.dp)) {
        val times = pluralStringResource(Res.plurals.n_time, playCount, playCount)
        val average =
            if (playCount > 0 && playTimeMs > 0) {
                stringResource(Res.string.top_song_average_play, minutesSeconds(playTimeMs / playCount))
            } else {
                null
            }
        Text(
            if (average != null) "$times · $average" else times,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
        if (rankTimeMs > 0) {
            Text(
                if (rankTimeMs >= 60_000) statisticsDuration(rankTimeMs) else minutesSeconds(rankTimeMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private fun minutesSeconds(milliseconds: Long): String {
    val totalSeconds = milliseconds / 1000
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}
