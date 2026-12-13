package com.wanttoseeyourreality.cocai.strategy

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import android.net.Uri

enum class EntrySide { NORTH, EAST, SOUTH, WEST }

private data class GuideMarker(
    val number: Int,
    val label: String,
    val x: Float,
    val y: Float
)

/**
 * Draws review-only planning markers over a screenshot.
 * Coordinates are generic edge-based suggestions, not vision-detected weak points.
 * The player must verify every marker against the actual base before attacking.
 */
@Composable
fun DeploymentGuideOverlay(
    imageUri: Uri,
    entrySide: EntrySide,
    modifier: Modifier = Modifier
) {
    val painter = rememberAsyncImagePainter(imageUri)
    val intrinsic = painter.intrinsicSize
    val markers = remember(entrySide) { markersFor(entrySide) }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().height(280.dp),
        contentAlignment = Alignment.Center
    ) {
        val sourceWidth = intrinsic.width.takeIf { it.isFinite() && it > 0f } ?: 16f
        val sourceHeight = intrinsic.height.takeIf { it.isFinite() && it > 0f } ?: 9f
        val scale = minOf(maxWidth / sourceWidth, maxHeight / sourceHeight)
        val imageWidth = sourceWidth * scale
        val imageHeight = sourceHeight * scale

        Box(
            modifier = Modifier.size(imageWidth, imageHeight),
            contentAlignment = Alignment.TopStart
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Battle screenshot with suggested deployment markers",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            markers.forEach { marker ->
                GuidePin(
                    number = marker.number,
                    label = marker.label,
                    modifier = Modifier.offset(
                        x = imageWidth * marker.x - 18.dp,
                        y = imageHeight * marker.y - 18.dp
                    )
                )
            }
        }
    }
}

@Composable
private fun GuidePin(number: Int, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.shadow(4.dp, CircleShape),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Text(
            text = number.toString(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

private fun markersFor(side: EntrySide): List<GuideMarker> = when (side) {
    EntrySide.NORTH -> listOf(
        GuideMarker(1, "Entry", .50f, .08f),
        GuideMarker(2, "Funnel", .25f, .13f),
        GuideMarker(3, "Funnel", .75f, .13f),
        GuideMarker(4, "Main force", .50f, .20f),
        GuideMarker(5, "Spell review", .50f, .38f)
    )
    EntrySide.EAST -> listOf(
        GuideMarker(1, "Entry", .92f, .50f),
        GuideMarker(2, "Funnel", .87f, .25f),
        GuideMarker(3, "Funnel", .87f, .75f),
        GuideMarker(4, "Main force", .80f, .50f),
        GuideMarker(5, "Spell review", .62f, .50f)
    )
    EntrySide.SOUTH -> listOf(
        GuideMarker(1, "Entry", .50f, .92f),
        GuideMarker(2, "Funnel", .25f, .87f),
        GuideMarker(3, "Funnel", .75f, .87f),
        GuideMarker(4, "Main force", .50f, .80f),
        GuideMarker(5, "Spell review", .50f, .62f)
    )
    EntrySide.WEST -> listOf(
        GuideMarker(1, "Entry", .08f, .50f),
        GuideMarker(2, "Funnel", .13f, .25f),
        GuideMarker(3, "Funnel", .13f, .75f),
        GuideMarker(4, "Main force", .20f, .50f),
        GuideMarker(5, "Spell review", .38f, .50f)
    )
}
