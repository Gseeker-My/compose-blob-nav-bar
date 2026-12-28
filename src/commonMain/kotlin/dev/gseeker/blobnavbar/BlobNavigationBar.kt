package dev.gseeker.blobnavbar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class BlobNavItem(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private enum class BlobPose {
    FIRST, MIDDLE, LAST
}

private val navBarPadding = 12.dp
private val navBarHeight = 80.dp

@Composable
fun BlobNavigationBar(
    items: List<BlobNavItem>,
    selectedKey: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val navBarColor = MaterialTheme.colorScheme.primary
    val bottomInset = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(navBarHeight + bottomInset)
            .padding(navBarPadding)
            .padding(bottom = bottomInset)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    shadowElevation = 20.dp.toPx()
                    shape = RoundedCornerShape(50)
                    clip = false
                }
                .background(navBarColor, RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val pose = when (index) {
                        0 -> BlobPose.FIRST
                        items.lastIndex -> BlobPose.LAST
                        else -> BlobPose.MIDDLE
                    }

                    BlobNavItemView(
                        item = item,
                        pose = pose,
                        isSelected = selectedKey == item.key,
                        onClick = { onItemSelected(item.key) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun BlobNavItemView(
    item: BlobNavItem,
    pose: BlobPose,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val primary = MaterialTheme.colorScheme.primary
    val background = MaterialTheme.colorScheme.background

    val scale by animateFloatAsState(
        animationSpec = SpringSpec(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        targetValue = if (isSelected) 1.2f else 1f,
        label = "nav_item_scale"
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) background else Color.Transparent,
        label = "nav_item_background"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) primary else primaryContainer,
        label = "nav_item_icon_color"
    )
    val controlPointY by animateFloatAsState(
        targetValue = with(LocalDensity.current) {
            if (isSelected) -navBarPadding.toPx() else 0f
        },
        label = "nav_item_blob_position"
    )

    Box(
        modifier = modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
            onClick = onClick
        ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            BlobSelectionIndicator(
                pose = pose,
                controlPointY = controlPointY,
                color = primary
            )
        }

        Box(
            modifier = Modifier
                .offset(y = if (isSelected) (-scale * 4).dp else 0.dp)
                .size(50.dp)
                .clip(RoundedCornerShape(50))
                .background(backgroundColor)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .offset(y = if (isSelected) (-scale * 4).dp else 0.dp)
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = iconColor,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
            )
            if (isSelected) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.label,
                    fontSize = 10.sp,
                    color = iconColor
                )
            }
        }
    }
}

@Composable
private fun BlobSelectionIndicator(
    pose: BlobPose,
    controlPointY: Float,
    color: Color
) {
    val radius = with(LocalDensity.current) { 25.dp.toPx() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val path = Path()
        when (pose) {
            BlobPose.FIRST -> drawFirstPosePath(path, width, height, controlPointY, radius)
            BlobPose.MIDDLE -> drawMiddlePosePath(path, width, controlPointY, radius)
            BlobPose.LAST -> drawLastPosePath(path, width, height, controlPointY, radius)
        }
        drawPath(path = path, color = color, style = Fill)
    }
}

private fun drawFirstPosePath(
    path: Path,
    width: Float,
    height: Float,
    controlPointY: Float,
    radius: Float
) {
    val start = Offset(width / 2 - radius, 15f)
    val control = Offset(width / 2, controlPointY)
    val end = Offset(width / 2 + radius, 0f)

    path.moveTo(start.x, start.y)
    path.cubicTo(
        control.x - radius, start.y,
        control.x - radius / 2, control.y,
        control.x, control.y
    )
    path.cubicTo(
        control.x + radius / 2, control.y,
        control.x + radius / 2, end.y,
        end.x, end.y
    )
    path.lineTo(width, 0f)
    path.lineTo(width, height)
    path.lineTo(0f, height)
    path.lineTo(0f, 0f)
    path.close()
}

private fun drawMiddlePosePath(
    path: Path,
    width: Float,
    controlPointY: Float,
    radius: Float
) {
    val start = Offset(width / 2 - radius, 0f)
    val control = Offset(width / 2, controlPointY)
    val end = Offset(width / 2 + radius, 0f)

    path.moveTo(start.x, start.y)
    path.cubicTo(
        control.x - radius / 2, start.y,
        control.x - radius / 2, control.y,
        control.x, control.y
    )
    path.cubicTo(
        control.x + radius / 2, control.y,
        control.x + radius / 2, end.y,
        end.x, end.y
    )
    path.lineTo(width, 0f)
    path.lineTo(width, 80f)
    path.lineTo(0f, 80f)
    path.close()
}

private fun drawLastPosePath(
    path: Path,
    width: Float,
    height: Float,
    controlPointY: Float,
    radius: Float
) {
    val start = Offset(width / 2 + radius, 15f)
    val control = Offset(width / 2, controlPointY)
    val end = Offset(width / 2 - radius, 0f)

    path.moveTo(start.x, start.y)
    path.cubicTo(
        control.x + radius, start.y,
        control.x + radius / 2, controlPointY,
        control.x, controlPointY
    )
    path.cubicTo(
        control.x - radius / 2, controlPointY,
        control.x - radius / 2, end.y,
        end.x, end.y
    )
    path.lineTo(0f, 0f)
    path.lineTo(0f, height)
    path.lineTo(width, height)
    path.lineTo(width, 0f)
    path.close()
}
