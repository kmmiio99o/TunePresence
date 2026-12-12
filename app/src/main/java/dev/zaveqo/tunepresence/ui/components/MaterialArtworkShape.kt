package dev.zaveqo.tunepresence.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val CONTOUR_SAMPLES = 120
private const val TAU = 2.0 * PI

internal class MaterialArtworkMorphShape(
    private val from: MaterialArtworkShape,
    private val to: MaterialArtworkShape,
    private val progress: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline {
        val radius = min(size.width, size.height) * 0.48f
        val center = Offset(size.width / 2f, size.height / 2f)
        val points = List(CONTOUR_SAMPLES) { index ->
            val angle = -PI / 2.0 + TAU * index / CONTOUR_SAMPLES
            val start = from.radiusAt(angle)
            val end = to.radiusAt(angle)
            val pointRadius = radius * (start + (end - start) * progress).toFloat()
            Offset(
                x = center.x + cos(angle).toFloat() * pointRadius,
                y = center.y + sin(angle).toFloat() * pointRadius
            )
        }
        return Outline.Generic(smoothClosedPath(points))
    }
}

private fun MaterialArtworkShape.radiusAt(angle: Double): Double = when (this) {
    MaterialArtworkShape.FLOWER ->
        0.78 + 0.16 * cos(8.0 * angle)
    MaterialArtworkShape.COOKIE ->
        0.79 + 0.12 * cos(10.0 * angle + 0.12 * sin(3.0 * angle))
    MaterialArtworkShape.SUNBURST ->
        0.72 + 0.22 * cos(12.0 * angle)
    MaterialArtworkShape.CLOVER ->
        0.78 + 0.17 * cos(4.0 * angle)
    MaterialArtworkShape.SOFT_BURST ->
        0.78 + 0.13 * cos(6.0 * angle)
}

private fun smoothClosedPath(points: List<Offset>): Path = Path().apply {
    val count = points.size
    moveTo(points.first().x, points.first().y)
    for (index in points.indices) {
        val previous = points[(index - 1 + count) % count]
        val start = points[index]
        val end = points[(index + 1) % count]
        val next = points[(index + 2) % count]
        cubicTo(
            start.x + (end.x - previous.x) / 6f,
            start.y + (end.y - previous.y) / 6f,
            end.x - (next.x - start.x) / 6f,
            end.y - (next.y - start.y) / 6f,
            end.x,
            end.y
        )
    }
    close()
}
