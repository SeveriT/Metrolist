package com.metrolist.shared.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

// Fork: the Smart shuffle icon is the shape of the "sparkles" emoji (U+2728) from Twemoji, tinted like the
// other icons.
// Twemoji graphics: Copyright 2020 Twitter, Inc and other contributors, licensed under CC-BY 4.0
// (https://creativecommons.org/licenses/by/4.0/), https://github.com/jdecked/twemoji.

private const val BIG_SPARKLE =
    "M34.347 16.893l-8.899-3.294-3.323-10.891c-.128-.42-.517-.708-.956-.708-.439 0-.828.288-.956.708l-3.322 " +
        "10.891-8.9 3.294c-.393.146-.653.519-.653.938 0 .418.26.793.653.938l8.895 3.293 3.324 11.223c.126.424.516" +
        ".715.959.715.442 0 .833-.291.959-.716l3.324-11.223 8.896-3.293c.391-.144.652-.518.652-.937 0-.418-.261-.792-.653-.938z"

private const val SMALL_SPARKLES =
    "M14.347 27.894l-2.314-.856-.9-3.3c-.118-.436-.513-.738-.964-.738-.451 0-.846.302-.965.737l-.9 3.3-2.313.856c-.393" +
        ".145-.653.52-.653.938 0 .418.26.793.653.938l2.301.853.907 3.622c.112.444.511.756.97.756.459 0 .858-.312.97-.757l" +
        ".907-3.622 2.301-.853c.393-.144.653-.519.653-.937 0-.418-.26-.793-.653-.937zM10.009 6.231l-2.364-.875-.876-2.365c" +
        "-.145-.393-.519-.653-.938-.653-.418 0-.792.26-.938.653l-.875 2.365-2.365.875c-.393.146-.653.52-.653.938 0 .418.26" +
        ".793.653.938l2.365.875.875 2.365c.146.393.52.653.938.653.418 0 .792-.26.938-.653l.875-2.365 2.365-.875c.393-.146" +
        ".653-.52.653-.938 0-.418-.26-.792-.653-.938z"

private fun sparkles(name: String): ImageVector =
    ImageVector
        .Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 36f,
            viewportHeight = 36f,
        ).apply {
            addPath(pathData = PathParser().parsePathString(BIG_SPARKLE).toNodes(), fill = SolidColor(Color.Black))
            addPath(pathData = PathParser().parsePathString(SMALL_SPARKLES).toNodes(), fill = SolidColor(Color.Black))
        }.build()

/** The shuffle button while Smart shuffle is on (and the album/playlist Smart button). */
val SmartShuffleIcon: ImageVector by lazy { sparkles("Fork.SmartShuffle") }

/** Queue rows and the player of songs Smart shuffle mixed in. */
val SmartShuffleSparkleIcon: ImageVector by lazy { sparkles("Fork.SmartShuffleSparkle") }
