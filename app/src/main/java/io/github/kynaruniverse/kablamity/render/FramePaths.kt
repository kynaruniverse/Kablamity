package io.github.kynaruniverse.kablamity.render

import androidx.compose.ui.graphics.Path
import io.github.kynaruniverse.kablamity.tokens.TierSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object FramePaths {

    /** Top-left corner points in mm, local origin at the corner, ordered left-edge -> top-edge. */
    private fun cornerPoints(tier: TierSpec): List<Pair<Float, Float>> {
        val n = tier.cornerSteps
        val l = tier.stepLengthMm
        val d = tier.stepDepthMm
        val c = tier.cornerCutMm
        val pts = ArrayList<Pair<Float, Float>>()
        var x = 0f
        var y = c + n * d
        pts += x to y
        repeat(n) {
            x += l; pts += x to y
            y -= d; pts += x to y
        }
        pts += (x + c) to (y - c)   // 45-degree chamfer onto the top edge
        return pts
    }

    /** Stepped silhouette for rect (left, top, right, bottom) in mm; mm() converts to px. */
    fun steppedPath(
        left: Float, top: Float, right: Float, bottom: Float,
        tier: TierSpec, mm: (Float) -> Float
    ): Path {
        val tl = cornerPoints(tier)
        val w = right - left
        val h = bottom - top
        val path = Path()
        tl.forEachIndexed { i, (x, y) ->
            val px = mm(left + x); val py = mm(top + y)
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        tl.asReversed().forEach { (x, y) -> path.lineTo(mm(left + w - x), mm(top + y)) }        // TR
        tl.forEach { (x, y) -> path.lineTo(mm(left + w - x), mm(top + h - y)) }                  // BR
        tl.asReversed().forEach { (x, y) -> path.lineTo(mm(left + x), mm(top + h - y)) }         // BL
        path.close()
        return path
    }

    fun outerPath(wMm: Float, hMm: Float, tier: TierSpec, mm: (Float) -> Float): Path =
        steppedPath(0f, 0f, wMm, hMm, tier, mm)

    fun innerPath(wMm: Float, hMm: Float, tier: TierSpec, mm: (Float) -> Float): Path {
        val bw = tier.borderWidthMm
        return steppedPath(bw, bw, wMm - bw, hMm - bw, tier, mm)
    }

    fun trimLinePath(k: Int, wMm: Float, hMm: Float, tier: TierSpec, mm: (Float) -> Float): Path {
        val inset = tier.borderWidthMm - k * tier.trimGapMm
        return steppedPath(inset, inset, wMm - inset, hMm - inset, tier, mm)
    }

    /** Regular pip polygon, centred (cx, cy) px, radius px. */
    fun pipPath(cx: Float, cy: Float, radiusPx: Float, sides: Int): Path {
        val path = Path()
        for (k in 0 until sides) {
            val a = -PI / 2 + k * 2 * PI / sides
            val px = cx + (radiusPx * cos(a)).toFloat()
            val py = cy + (radiusPx * sin(a)).toFloat()
            if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        return path
    }
    
    /** 6.4 Chase starburst: 4-point Deco plate, 7.0 mm tip to tip. */
    fun starburst(cx: Float, cy: Float, tipPx: Float, waistPx: Float): Path {
        val p = Path()
        p.moveTo(cx, cy - tipPx)
        p.lineTo(cx + waistPx, cy - waistPx)
        p.lineTo(cx + tipPx, cy)
        p.lineTo(cx + waistPx, cy + waistPx)
        p.lineTo(cx, cy + tipPx)
        p.lineTo(cx - waistPx, cy + waistPx)
        p.lineTo(cx - tipPx, cy)
        p.lineTo(cx - waistPx, cy - waistPx)
        p.close()
        return p
    }
    
}