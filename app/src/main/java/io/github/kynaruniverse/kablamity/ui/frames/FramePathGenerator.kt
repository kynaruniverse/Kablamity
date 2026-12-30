package io.github.kynaruniverse.kablamity.ui.frames

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import io.github.kynaruniverse.kablamity.config.Session2Config
import io.github.kynaruniverse.kablamity.config.TierPreviewPreset

/** Builds the shared 45-degree-corner staircase silhouette in millimetres, scaled to [size]. */
internal object FramePathGenerator {
    private data class PointMm(val x: Float, val y: Float)

    fun buildPath(
        size: Size,
        preset: TierPreviewPreset,
        insetMm: Float = 0f,
    ): Path {
        val widthMm = Session2Config.CARD_WIDTH_MM
        val heightMm = Session2Config.CARD_HEIGHT_MM
        val scaleX = size.width / widthMm
        val scaleY = size.height / heightMm
        val left = insetMm
        val top = insetMm
        val right = widthMm - insetMm
        val bottom = heightMm - insetMm
        val profile = cornerProfile(preset)
        val topLeft = profile.map { PointMm(left + it.x, top + it.y) }
        val topRight = profile.map { PointMm(right - it.x, top + it.y) }
        val bottomRight = profile.asReversed().map { PointMm(right - it.x, bottom - it.y) }
        val bottomLeft = profile.map { PointMm(left + it.x, bottom - it.y) }

        return Path().apply {
            moveTo(topLeft.first().x * scaleX, topLeft.first().y * scaleY)
            lineTo(topRight.first().x * scaleX, topRight.first().y * scaleY)
            appendRemaining(topRight.drop(1), scaleX, scaleY)
            lineTo(bottomRight.first().x * scaleX, bottomRight.first().y * scaleY)
            appendRemaining(bottomRight.drop(1), scaleX, scaleY)
            lineTo(bottomLeft.first().x * scaleX, bottomLeft.first().y * scaleY)
            appendRemaining(bottomLeft.drop(1), scaleX, scaleY)
            lineTo(topLeft.last().x * scaleX, topLeft.last().y * scaleY)
            appendRemaining(topLeft.asReversed().drop(1), scaleX, scaleY)
            close()
        }
    }

    private fun cornerProfile(preset: TierPreviewPreset): List<PointMm> {
        val points = mutableListOf<PointMm>()
        var x = preset.cornerSteps * preset.stepLengthMm + preset.cornerCutMm
        var y = 0f
        points += PointMm(x, y)
        repeat(preset.cornerSteps) {
            x -= preset.stepLengthMm
            points += PointMm(x, y)
            y += preset.stepDepthMm
            points += PointMm(x, y)
        }
        x = 0f
        y += preset.cornerCutMm
        points += PointMm(x, y)
        return points
    }

    private fun Path.appendRemaining(points: List<PointMm>, scaleX: Float, scaleY: Float) {
        points.forEach { point ->
            lineTo(point.x * scaleX, point.y * scaleY)
        }
    }
}
