package com.foroq.ksub.ui.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.foroq.ksub.ui.theme.KsubTheme
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.sqrt

val navBarPadding = 12.dp
val navBarHeight = 60.dp

// Every other size is a ratio of the bar height. The rounded ends have radius H / 2.
private const val BLOB = 0.5f    // blob radius; 0.5 matches the rounded ends
private const val RISE = 0.2f    // how far the circle and blob move up
private const val FILLET = 0.2f  // radius of the soft join between blob and bar
private const val CIRCLE = 0.82f // inner circle diameter; the rest is the ring around it
private val minBarHeight = 48.dp

@Composable
fun MainScreenNavBar(
    selectedKey: Route,
    onSelectKey: (Route) -> Unit,
    modifier: Modifier = Modifier,
    destinations: List<Pair<Route, NavItemData>> = TOP_LEVEL_DESTINATIONS,
    maxBarHeight: Dp = navBarHeight,
    maxItemWidth: Dp = 96.dp // stops the items drifting apart on tablets
) {
    require(destinations.size >= 2) { "The nav bar needs at least 2 destinations" }

    val barColor = MaterialTheme.colorScheme.primary

    // One 0..1 value per item drives both the bar shape and the item itself.
    val progress = destinations.map { (route, _) ->
        key(route) {
            animateFloatAsState(
                targetValue = if (route == selectedKey) 1f else 0f,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "selection"
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(navBarPadding)
            .padding(top = maxBarHeight * RISE)
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = maxItemWidth * destinations.size)
            .fillMaxWidth()
    ) {
        // Shrink the whole bar on narrow screens, and never let the items overlap.
        val slot = maxWidth / destinations.size
        val preferred = min(slot * 0.85f, maxWidth * 0.16f).coerceAtLeast(minBarHeight)
        val barHeight = min(min(preferred, maxBarHeight), slot)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                // Animation values are read while drawing, so no recomposition per frame.
                .graphicsLayer {
                    shape = navBarShape(progress.map { it.value })
                    shadowElevation = 20.dp.toPx()
                }
                .drawBehind {
                    val shape = navBarShape(progress.map { it.value })
                    drawOutline(shape.createOutline(size, layoutDirection, this), barColor)
                }
                .selectableGroup(),
            // Puts the end circles exactly in the middle of the rounded ends.
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            destinations.forEachIndexed { index, (route, item) ->
                BottomNavItem(
                    item = item,
                    isSelected = route == selectedKey,
                    progress = { progress[index].value },
                    circleSize = barHeight * CIRCLE,
                    onClick = { onSelectKey(route) },
                    modifier = Modifier
                        .width(barHeight)
                        .fillMaxHeight()
                )
            }
        }
    }
}

private fun navBarShape(progress: List<Float>): Shape =
    GenericShape { size, layoutDirection ->
        // Row mirrors the items in right-to-left layouts, so mirror the blobs too.
        val ordered =
            if (layoutDirection == LayoutDirection.Rtl) progress.asReversed() else progress
        addNavBarOutline(size, ordered)
    }

/**
 * The pill plus, for each item, a circle that rises out of the top edge. The end circles
 * start exactly inside the rounded ends, so they only ever move straight up.
 */
private fun Path.addNavBarOutline(size: Size, progress: List<Float>) {
    val radius = size.height / 2
    val fillet = size.height * FILLET
    val spacing = (size.width - size.height) / progress.lastIndex

    // Below 0.5 - RISE the lifted blob would no longer reach the top of the bar.
    val liftedRadius = max(size.height * BLOB, radius - size.height * RISE)

    moveTo(0f, radius)
    progress.forEachIndexed { index, value ->
        val isFirst = index == 0
        val isLast = index == progress.lastIndex
        val lift = size.height * RISE * value.coerceIn(0f, 1f)
        val centerX = radius + spacing * index
        val centerY = radius - lift
        // The blob's radius changes from the end radius to BLOB as it rises.
        val blob = radius + (liftedRadius - radius) * value.coerceIn(0f, 1f)
        val bulge = (blob - centerY).coerceAtLeast(0f) // height above the bar
        val sideMiddle = (radius + centerY) / 2
        // Horizontal distance to the small circle that touches both the blob and the bar.
        val reach = sqrt(bulge * (2 * blob + 2 * fillet - bulge))
        val angle = Math.toDegrees(atan2(centerY + fillet, reach).toDouble()).toFloat()

        if (isFirst) {
            // Vertical at both ends, so any blob radius joins the rounded end smoothly.
            cubicTo(0f, sideMiddle, centerX - blob, sideMiddle, centerX - blob, centerY)
        } else {
            val join = Rect(Offset(centerX - reach, -fillet), fillet)
            arcTo(join, 90f, angle - 90f, false)
        }

        // -180 rather than 180: the sweep below is end - start and must be positive (clockwise).
        val start = if (isFirst) -180f else angle - 180f
        val end = if (isLast) 0f else -angle
        arcTo(Rect(Offset(centerX, centerY), blob), start, end - start, false)

        if (isLast) {
            val side = centerX + blob
            cubicTo(side, sideMiddle, size.width, sideMiddle, size.width, radius)
        } else {
            val join = Rect(Offset(centerX + reach, -fillet), fillet)
            arcTo(join, 180f - angle, angle - 90f, false)
        }
    }

    // Rounded bottom.
    arcTo(Rect(Offset(size.width - radius, radius), radius), 0f, 90f, false)
    arcTo(Rect(Offset(radius, radius), radius), 90f, 90f, false)
}

@Composable
fun BottomNavItem(
    item: NavItemData,
    isSelected: Boolean,
    progress: () -> Float,
    circleSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val circleColor = MaterialTheme.colorScheme.background
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.primaryContainer,
        label = "icon_color"
    )

    Box(
        modifier = modifier.selectable(
            selected = isSelected,
            onClick = onClick,
            role = Role.Tab,
            indication = null,
            interactionSource = remember { MutableInteractionSource() }
        ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .graphicsLayer {
                    translationY = -size.height / CIRCLE * RISE * progress()
                    alpha = progress().coerceIn(0f, 1f)
                }
                .background(circleColor, CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = circleSize)
                .graphicsLayer {
                    translationY = -circleSize.toPx() / CIRCLE * RISE * progress()
                }
        ) {
            Icon(
                imageVector = item.icon,
                // The visible label already names the selected item.
                contentDescription = if (isSelected) null else item.title,
                tint = iconColor,
                modifier = Modifier
                    .size(circleSize * 0.38f)
                    .graphicsLayer {
                        val scale = 1f + 0.2f * progress()
                        scaleX = scale
                        scaleY = scale
                    }
            )

            AnimatedVisibility(visible = isSelected) {
                val fontSize = (circleSize.value * 0.17f).coerceAtLeast(8f).sp
                Text(
                    text = item.title,
                    color = iconColor,
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.2f,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(name = "Narrow", widthDp = 320)
@Preview(name = "Phone", widthDp = 411)
@Preview(name = "Tablet", widthDp = 800)
@Composable
fun MainScreenNavBarPreview() {
    KsubTheme {
        var selectedKey by remember { mutableStateOf(TOP_LEVEL_DESTINATIONS.first().first) }
        MainScreenNavBar(
            selectedKey = selectedKey,
            onSelectKey = { selectedKey = it }
        )
    }
}
