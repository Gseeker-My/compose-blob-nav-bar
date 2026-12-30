package dev.gseeker.blobnavbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.math.PI

val navBarPadding = 12.dp
val navBarHeight = 60.dp

private const val BLOB = 0.5f
private const val RISE = 0.2f
private const val FILLET = 0.2f
private const val CIRCLE = 0.82f
private val minBarHeight = 48.dp

/**
 * An item displayed by [BlobNavigationBar].
 *
 * @param key Stable identity used to track the selected destination.
 * @param label Text shown below the icon for the selected destination.
 * @param icon Icon displayed for this destination.
 */
data class BlobNavItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * An animated, pill-shaped bottom navigation bar.
 *
 * The selected item rises into the bar as a smooth blob. Colors are read from
 * [MaterialTheme.colorScheme], while labels and icons are supplied by [items].
 */
@Composable
fun BlobNavigationBar(
    items: List<BlobNavItem>,
    selectedKey: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    maxBarHeight: Dp = navBarHeight,
    maxItemWidth: Dp = 96.dp,
) {
    require(items.size >= 2) { "The navigation bar needs at least 2 items" }

    val barColor = MaterialTheme.colorScheme.primary
    val progress = items.map { item ->
        key(item.key) {
            animateFloatAsState(
                targetValue = if (item.key == selectedKey) 1f else 0f,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "selection",
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(navBarPadding)
            .padding(top = maxBarHeight * RISE)
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = maxItemWidth * items.size)
            .fillMaxWidth(),
    ) {
        val slot = maxWidth / items.size
        val preferred = min(slot * 0.85f, maxWidth * 0.16f).coerceAtLeast(minBarHeight)
        val barHeight = min(min(preferred, maxBarHeight), slot)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .graphicsLayer {
                    shape = navBarShape(progress.map { it.value })
                    shadowElevation = 20.dp.toPx()
                }
                .drawBehind {
                    val shape = navBarShape(progress.map { it.value })
                    drawOutline(shape.createOutline(size, layoutDirection, this), barColor)
                }
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            items.forEachIndexed { index, item ->
                BlobNavBarItem(
                    item = item,
                    isSelected = item.key == selectedKey,
                    progress = { progress[index].value },
                    circleSize = barHeight * CIRCLE,
                    onClick = { onItemSelected(item.key) },
                    modifier = Modifier
                        .width(barHeight)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

private fun navBarShape(progress: List<Float>): Shape =
    GenericShape { size, layoutDirection ->
        val ordered =
            if (layoutDirection == LayoutDirection.Rtl) progress.asReversed() else progress
        addNavBarOutline(size, ordered)
    }

private fun Path.addNavBarOutline(size: Size, progress: List<Float>) {
    val radius = size.height / 2
    val fillet = size.height * FILLET
    val spacing = (size.width - size.height) / progress.lastIndex
    val liftedRadius = max(size.height * BLOB, radius - size.height * RISE)

    moveTo(0f, radius)
    progress.forEachIndexed { index, value ->
        val isFirst = index == 0
        val isLast = index == progress.lastIndex
        val lift = size.height * RISE * value.coerceIn(0f, 1f)
        val centerX = radius + spacing * index
        val centerY = radius - lift
        val blob = radius + (liftedRadius - radius) * value.coerceIn(0f, 1f)
        val bulge = (blob - centerY).coerceAtLeast(0f)
        val sideMiddle = (radius + centerY) / 2
        val reach = sqrt(bulge * (2 * blob + 2 * fillet - bulge))
        val angle = (atan2(centerY + fillet, reach)*180/ PI).toFloat()

        if (isFirst) {
            cubicTo(0f, sideMiddle, centerX - blob, sideMiddle, centerX - blob, centerY)
        } else {
            val join = Rect(Offset(centerX - reach, -fillet), fillet)
            arcTo(join, 90f, angle - 90f, false)
        }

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

    arcTo(Rect(Offset(size.width - radius, radius), radius), 0f, 90f, false)
    arcTo(Rect(Offset(radius, radius), radius), 90f, 90f, false)
}

@Composable
private fun BlobNavBarItem(
    item: BlobNavItem,
    isSelected: Boolean,
    progress: () -> Float,
    circleSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val circleColor = MaterialTheme.colorScheme.background
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        label = "icon_color",
    )

    Box(
        modifier = modifier.selectable(
            selected = isSelected,
            onClick = onClick,
            role = Role.Tab,
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
        ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .graphicsLayer {
                    translationY = -size.height / CIRCLE * RISE * progress()
                    alpha = progress().coerceIn(0f, 1f)
                }
                .background(circleColor, CircleShape),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = circleSize)
                .graphicsLayer {
                    translationY = -circleSize.toPx() / CIRCLE * RISE * progress()
                },
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = if (isSelected) null else item.label,
                tint = iconColor,
                modifier = Modifier
                    .size(circleSize * 0.38f)
                    .graphicsLayer {
                        val scale = 1f + 0.2f * progress()
                        scaleX = scale
                        scaleY = scale
                    },
            )

            AnimatedVisibility(visible = isSelected) {
                val fontSize = (circleSize.value * 0.17f).coerceAtLeast(8f).sp
                Text(
                    text = item.label,
                    color = iconColor,
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.2f,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
