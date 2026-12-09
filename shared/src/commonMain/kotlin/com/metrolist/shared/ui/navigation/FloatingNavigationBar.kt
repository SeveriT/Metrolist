@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.ModernMiniPlayerHorizontalPadding
import com.metrolist.shared.ui.components.FabMenuPopup
import com.metrolist.shared.ui.components.focusOutline

val LocalFloatingNavBar = compositionLocalOf { false }

private val FloatingBarHeight = 64.dp
private val FloatingItemHeight = 48.dp
private val FloatingBarShadow = 6.dp

// Fork: Overclock's FAB rounding (16 dp on a 56 dp button), scaled to this 64 dp button.
private val FloatingActionShape = RoundedCornerShape(18.dp)

@Composable
internal fun <T> FloatingNavigation(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    navigationVisible: Boolean,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    onBarHeightChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
    action: FloatingNavAction? = null,
    showActionSlot: Boolean = false,
) {
    val density = LocalDensity.current
    AnimatedVisibility(
        visible = navigationVisible,
        modifier = modifier,
        enter =
            expandVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                expandFrom = Alignment.Bottom,
            ),
        exit =
            shrinkVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                shrinkTowards = Alignment.Bottom,
            ),
    ) {
        FloatingNavigationBar(
            items = items,
            selectedKey = selectedKey,
            onSelect = onSelect,
            separateKey = separateKey,
            itemModifier = itemModifier,
            action = action,
            showActionSlot = showActionSlot,
            modifier =
                Modifier.onSizeChanged { size ->
                    onBarHeightChanged(with(density) { size.height.toDp() })
                },
        )
    }
}

@Composable
private fun <T> FloatingNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    action: FloatingNavAction?,
    showActionSlot: Boolean,
    modifier: Modifier = Modifier,
) {
    // Fork: with an action slot (Overclock/Overtime style) every tab sits in the pill.
    val pillItems = if (showActionSlot) items else items.filter { it.key != separateKey }
    val separateItem = if (showActionSlot) null else items.firstOrNull { it.key == separateKey }

    Row(
        modifier =
            modifier
                // Fork: with the action button, pill + button span the same width as the mini player.
                .then(if (showActionSlot) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
                .windowInsetsPadding(ShortNavigationBarDefaults.windowInsets)
                // Fork: Overclock's 16 dp around the bar. The mini player adds its own 6 dp above it, so 8 dp here
                // leaves a 14 dp gap between the mini player and the bar.
                .padding(
                    start = if (showActionSlot) ModernMiniPlayerHorizontalPadding else 16.dp,
                    end = if (showActionSlot) ModernMiniPlayerHorizontalPadding else 16.dp,
                    top = if (showActionSlot) 8.dp else 2.dp,
                    bottom = if (showActionSlot) 16.dp else 8.dp,
                ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier =
                (if (showActionSlot) Modifier.weight(1f) else Modifier.wrapContentWidth()).height(FloatingBarHeight),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = FloatingBarShadow,
        ) {
            Row(
                modifier =
                    (if (showActionSlot) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
                        .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                pillItems.forEach { item ->
                    val selected = item.key == selectedKey
                    // Fork: in the wide pill the tabs share its width, so the open tab's background fills its share;
                    // the open tab gets a bigger share for its icon.
                    val share by animateFloatAsState(
                        if (selected) 1.4f else 0.8f,
                        spring(dampingRatio = 0.9f, stiffness = 700f),
                        label = "floatingItemShare",
                    )
                    FloatingNavigationItem(
                        item = item,
                        selected = selected,
                        onClick = { onSelect(item.key) },
                        modifier = (if (showActionSlot) Modifier.weight(share) else Modifier).then(itemModifier(item.key)),
                        horizontalPadding = if (showActionSlot) 8.dp else 16.dp,
                    )
                }
            }
        }

        if (showActionSlot) {
            FloatingNavActionButton(action)
        }

        if (separateItem != null) {
            val selected = separateItem.key == selectedKey
            val container by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                label = "floatingSearchContainer",
            )
            val content by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                label = "floatingSearchContent",
            )
            Surface(
                onClick = { onSelect(separateItem.key) },
                modifier = Modifier.size(FloatingBarHeight).then(itemModifier(separateItem.key)),
                shape = CircleShape,
                color = container,
                contentColor = content,
                shadowElevation = FloatingBarShadow,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = if (selected) separateItem.selectedIcon else separateItem.icon,
                        contentDescription = separateItem.label,
                    )
                }
            }
        }
    }
}

/**
 * Fork: the screen's main action, shown as a button next to the floating pill (like Overclock and Overtime).
 * With [menu] a tap opens it above the button; otherwise a tap runs [onClick].
 */
class FloatingNavAction(
    val key: String,
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit = {},
    val menu: (@Composable ColumnScope.(dismiss: () -> Unit) -> Unit)? = null,
    // Draws the whole button instead of the standard one (it handles its own click).
    val content: (@Composable (Modifier) -> Unit)? = null,
)

@Composable
private fun FloatingNavActionButton(action: FloatingNavAction?) {
    // The slot keeps its size when there is no action, so the pill never shifts between screens.
    AnimatedContent(
        targetState = action,
        contentKey = { it?.key },
        transitionSpec = {
            (fadeIn() + scaleIn(initialScale = 0.6f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.6f))
        },
        contentAlignment = Alignment.Center,
        label = "floatingNavAction",
    ) { current ->
        if (current == null) {
            Spacer(Modifier.size(FloatingBarHeight))
        } else if (current.content != null) {
            current.content.invoke(Modifier.size(FloatingBarHeight))
        } else {
            var menuOpen by remember { mutableStateOf(false) }
            Box {
                Surface(
                    onClick = { if (current.menu != null) menuOpen = true else current.onClick() },
                    modifier = Modifier.size(FloatingBarHeight).focusOutline(FloatingActionShape),
                    shape = FloatingActionShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = FloatingBarShadow,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(imageVector = current.icon, contentDescription = current.contentDescription)
                    }
                }
                current.menu?.let { menu ->
                    FabMenuPopup(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        menu { menuOpen = false }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> FloatingNavigationItem(
    item: AdaptiveNavigationItem<T>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
) {
    val indicator by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0f),
        label = "floatingItemIndicator",
    )
    val contentColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "floatingItemContent",
    )
    Row(
        modifier =
            modifier
                .height(FloatingItemHeight)
                .clip(CircleShape)
                .background(indicator)
                .focusOutline(CircleShape)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                ).padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(spring(dampingRatio = 0.9f, stiffness = 700f)),
            exit = fadeOut() + shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 700f)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = item.selectedIcon, contentDescription = null, tint = contentColor)
                Spacer(Modifier.width(8.dp))
            }
        }
        Text(
            text = item.label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
