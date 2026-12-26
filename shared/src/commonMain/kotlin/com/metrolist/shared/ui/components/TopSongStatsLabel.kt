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
import com.metrolist.shared.ui.screens.hasMeasuredPlayTime
import com.metrolist.shared.ui.screens.statisticsDuration
import org.jetbrains.compose.resources.pluralStringResource

/** Fork: "42 times" over the total listening time, beside a Top 100 song. */
@Composable
fun TopSongStatsLabel(
    playCount: Int,
    playTimeMs: Long,
    modifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.End, modifier = modifier.padding(start = 8.dp)) {
        Text(
            pluralStringResource(Res.plurals.n_time, playCount, playCount),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
        if (hasMeasuredPlayTime(playTimeMs)) {
            Text(
                statisticsDuration(playTimeMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
