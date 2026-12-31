package io.github.kynaruniverse.kablamity.render

import android.graphics.Paint
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.data.StarterContent
import io.github.kynaruniverse.kablamity.tokens.CardPalette
import io.github.kynaruniverse.kablamity.tokens.PipGeometry
import io.github.kynaruniverse.kablamity.tokens.TierSpec
import kotlin.math.max
import kotlin.math.min
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ClipOp
import io.github.kynaruniverse.kablamity.tokens.FinishRegistry

data class TitleFit(val sizePt: Float, val lines: List<String>, val overflow: Boolean, val lineHPx: Float)

class CardAssets(
    val oswald: Typeface, val anton: Typeface, val inter: Typeface, val italic: Typeface,
    val art: Painter, val cutout: Painter, val ornament: Painter,
    val holo: android.graphics.RuntimeShader?
)

data class CardOptions(val longTitle: Boolean, val showCutout: Boolean, val grayscale: Boolean)

/** 7.6: shrink 0.25 pt from 14 to 9; Syndicate splits into two balanced lines at word boundaries. */
fun fitTitle(tf: Typeface, text: String, zoneWmm: Float, barHmm: Float, stacked: Boolean, pxPerMm: Float): TitleFit {
    val zoneW = zoneWmm * pxPerMm
    val barH = barHmm * pxPerMm
    val p = TextPaint().apply { typeface = tf; isAntiAlias = true }
    fun lineH() = (p.fontMetrics.descent - p.fontMetrics.ascent) * 1.25f
    fun split(): Pair<String, String>? {
        val words = text.split(" ").filter { it.isNotEmpty() }
        if (words.size < 2) return null
        var best: Pair<String, String>? = null
        var bestW = Float.MAX_VALUE
        for (i in 1 until words.size) {
            val a = words.take(i).joinToString(" ")
            val b = words.drop(i).joinToString(" ")
            val w = max(p.measureText(a), p.measureText(b))
            if (w < bestW) { bestW = w; best = a to b }
        }
        return best
    }
    var size = 14f
    while (size >= 9f) {
        p.textSize = size * StarterContent.PT_TO_MM * pxPerMm
        if (!stacked) {
            if (p.measureText(text) <= zoneW) return TitleFit(size, listOf(text), false, lineH())
        } else {
            val s = split()
            if (s != null) {
                val w = max(p.measureText(s.first), p.measureText(s.second))
                if (w <= zoneW && 2 * lineH() <= barH) return TitleFit(size, listOf(s.first, s.second), false, lineH())
            } else if (p.measureText(text) <= zoneW && lineH() <= barH) {
                return TitleFit(size, listOf(text), false, lineH())
            }
        }
        size -= 0.25f
    }
    p.textSize = 9f * StarterContent.PT_TO_MM * pxPerMm
    val floorLineH = (p.fontMetrics.descent - p.fontMetrics.ascent) * 1.15f
    val lines = if (stacked) {
        val s = split()
        if (s != null) listOf(s.first, s.second) else listOf(text)
    } else listOf(text)
    return TitleFit(9f, lines.map { TextUtils.ellipsize(it, p, zoneW, TextUtils.TruncateAt.END).toString() }, true, floorLineH)
}

private fun Color.argbInt(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt()
)

/** H3 seed: one draw function serves the big card and every grid tile. Geometry only (session 2). */
fun DrawScope.drawTestCard(assets: CardAssets, tier: TierSpec, opts: CardOptions, fit: TitleFit, finishId: String) {
    val pxPerMm = size.width / StarterContent.TRIM_W_MM
    fun mm(v: Float) = v * pxPerMm
    fun pt(v: Float) = mm(v * StarterContent.PT_TO_MM)
    fun g(c: Color): Color = if (opts.grayscale) { val l = c.luminance(); Color(l, l, l, c.alpha) } else c
    val grayFilter = if (opts.grayscale) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null

    val w = StarterContent.TRIM_W_MM
    val h = StarterContent.TRIM_H_MM
    val bw = tier.borderWidthMm
    val ink = g(CardPalette.InkBlack)

    // Rule 7.2 zones (matches 7.1 exactly on poker).
    val nameH = tier.nameBarHMm
    val artTop = bw + nameH + 1f
    val footerTop = h - bw - 5f
    val rulesBottom = footerTop - 1f
    val rulesTop = rulesBottom - 22f
    val typeTop = rulesTop - 5.5f
    val artBottom = typeTop - 1f
    val textX = 5.5f
    val textW = w - 11f

    val outer = FramePaths.outerPath(w, h, tier, ::mm)
    val inner = FramePaths.innerPath(w, h, tier, ::mm)

    drawPath(outer, g(tier.band))
    drawPath(inner, g(CardPalette.Twilight900))
    for (k in 1..tier.trimLines) {
        drawPath(FramePaths.trimLinePath(k, w, h, tier, ::mm), g(tier.trim), style = Stroke(mm(tier.trimLineWidthMm)))
    }
    drawPath(outer, ink, style = Stroke(mm(tier.inkOutlineMm)))
    drawPath(inner, ink, style = Stroke(mm(tier.inkOutlineMm)))

    // Neon: layered translucent strokes, no blur (session 4 compares against blur).
    tier.neonOuter?.let { drawPath(inner, g(it).copy(alpha = 0.18f), style = Stroke(mm(2 * tier.neonOuterRadiusMm))) }
    tier.neonInner?.let { drawPath(inner, g(it).copy(alpha = 0.30f), style = Stroke(mm(2 * tier.neonInnerRadiusMm))) }
    tier.neonCore?.let { drawPath(inner, g(it), style = Stroke(mm(tier.neonCoreWidthMm))) }

    // Kingpin marquee dots: top and bottom band centrelines, clear of corner regions.
    if (tier.marqueeDots) {
        val extent = tier.cornerSteps * tier.stepLengthMm + tier.cornerCutMm + 2f
        val span = w - 2 * extent
        val count = (span / PipGeometry.MARQUEE_DOT_SPACING_MM).toInt() + 1
        val runW = (count - 1) * PipGeometry.MARQUEE_DOT_SPACING_MM
        val startX = (w - runW) / 2f
        val r = mm(PipGeometry.MARQUEE_DOT_DIA_MM / 2f)
        for (i in 0 until count) {
            val cx = mm(startX + i * PipGeometry.MARQUEE_DOT_SPACING_MM)
            listOf(mm(bw / 2f), mm(h - bw / 2f)).forEach { cy ->
                drawCircle(g(Color(0xFFF2D27A)), r, Offset(cx, cy))
                drawCircle(ink, r, Offset(cx, cy), style = Stroke(mm(0.3f)))
            }
        }
    }

    // Art window (rect clip; per-tier window shapes are OP-02), ornament.
    val artSize = Size(mm(w - 2 * bw), mm(artBottom - artTop))
    clipRect(mm(bw), mm(artTop), mm(w - bw), mm(artBottom)) {
        translate(mm(bw), mm(artTop)) { with(assets.art) { draw(artSize, colorFilter = grayFilter) } }
        if (opts.showCutout && tier.breakoutTopMm == 0f) {
            val s = min(artSize.width, artSize.height) * 0.8f
            translate(mm(bw) + (artSize.width - s) / 2f, mm(artTop) + (artSize.height - s) / 2f) {
                with(assets.cutout) { draw(Size(s, s), colorFilter = grayFilter) }
            }
        }
    }
    translate(mm(textX), mm(bw + (nameH - 5f) / 2f)) {
        with(assets.ornament) { draw(Size(mm(5f), mm(5f)), colorFilter = grayFilter) }
    }

    if (opts.showCutout && tier.breakoutTopMm > 0f) {
        val cw = mm(w - 2 * bw + 2 * tier.breakoutSideMm)
        val ch = mm(artBottom - (artTop - tier.breakoutTopMm))
        val s = min(cw, ch)
        translate(mm(bw - tier.breakoutSideMm) + (cw - s) / 2f, mm(artTop - tier.breakoutTopMm)) {
            with(assets.cutout) { draw(Size(s, s), colorFilter = grayFilter) }
        }
    }

// ---- Finish layer (9.5 order: above frame+art, below protected text/pip) ----
    when (finishId) {
        "sunsetHolo" -> assets.holo?.let { sh ->
            sh.setFloatUniform("iResolution", size.width, size.height)
            sh.setFloatUniform("iTilt", 0f, 0f)
            sh.setFloatUniform("iTime", 0f)
            sh.setFloatUniform("iIntensity", 0.8f)
            sh.setFloatUniform("iAngle", 90f)
            sh.setFloatUniform("iScale", 3f)
            sh.setFloatUniform("iSparkle", 0.35f)
            sh.setFloatUniform("iSeed", 7f)
            clipPath(outer) {
                clipRect(mm(bw), mm(artTop), mm(w - bw), mm(artBottom), ClipOp.Difference) {
                    drawRect(brush = ShaderBrush(sh), blendMode = BlendMode.Softlight, alpha = 0.85f)
                }
            }
        }
        "gilded" -> {
            clipPath(outer) {
                drawRect(g(Color(0xFFE8C25A)), blendMode = BlendMode.Softlight, alpha = 0.55f)
                drawRect(g(Color(0xFFFFF0B0)), alpha = 0.10f)
            }
        }
    }

    drawIntoCanvas { canvas ->
        val c = canvas.nativeCanvas
        fun paint(tf: Typeface, sizePx: Float, color: Color, align: Paint.Align = Paint.Align.LEFT) =
            TextPaint().apply {
                typeface = tf; textSize = sizePx; this.color = color.argbInt()
                isAntiAlias = true; textAlign = align
            }
        fun baseline(topMm: Float, heightMm: Float, p: Paint) =
            mm(topMm + heightMm / 2f) - (p.ascent() + p.descent()) / 2f

        // Type line, rules box, footer (session-1 logic, generator colours).
        val typePaint = paint(assets.inter, pt(6.5f), g(CardPalette.TextOnDark))
        c.drawText(StarterContent.TYPE, mm(textX), baseline(typeTop, 4.5f, typePaint), typePaint)
        val noir = tier.panelNoirDefault
        val boxColor = g(if (noir) CardPalette.PanelNoir else CardPalette.PaperLight)
        val textColor = g(if (noir) CardPalette.TextOnDark else CardPalette.TextOnPaper)
        drawRect(boxColor, topLeft = Offset(mm(textX), mm(rulesTop)), size = Size(mm(textW), mm(22f)))
        val rulesPaint = paint(assets.inter, pt(7.5f), textColor)
        val flavourPaint = paint(assets.italic, pt(6.5f), textColor)
        val widthPx = mm(textW - 2f).toInt()
        val rulesLayout = StaticLayout.Builder.obtain(StarterContent.RULES, 0, StarterContent.RULES.length, rulesPaint, widthPx).build()
        val flavourLayout = StaticLayout.Builder.obtain(StarterContent.FLAVOUR, 0, StarterContent.FLAVOUR.length, flavourPaint, widthPx).build()
        c.save()
        c.translate(mm(textX + 1f), mm(rulesTop + 1f))
        rulesLayout.draw(c)
        c.translate(0f, rulesLayout.height + mm(1f))
        flavourLayout.draw(c)
        c.restore()
        val onBand = if (tier.band.luminance() > 0.3f) ink else g(CardPalette.TextOnDark)
        StarterContent.STATS.forEachIndexed { i, (label, value) ->
            val x = textX + i * 10f
            drawRect(g(tier.band), topLeft = Offset(mm(x), mm(footerTop)), size = Size(mm(9f), mm(5f)))
            drawRect(ink, topLeft = Offset(mm(x), mm(footerTop)), size = Size(mm(9f), mm(5f)), style = Stroke(mm(0.3f)))
            c.drawText(label, mm(x + 1f), baseline(footerTop, 5f, paint(assets.inter, pt(6f), onBand)), paint(assets.inter, pt(6f), onBand))
            c.drawText(value, mm(x + 8f), baseline(footerTop, 5f, paint(assets.anton, pt(11f), onBand, Paint.Align.RIGHT)), paint(assets.anton, pt(11f), onBand, Paint.Align.RIGHT))
        }
    }

    // Title above everything (projected protect-text order).
    drawIntoCanvas { canvas ->
        val c = canvas.nativeCanvas
        val stacked = tier.id == "syndicate"
        val tf = if (stacked) assets.anton else assets.oswald
        val sizePx = fit.sizePt * StarterContent.PT_TO_MM * pxPerMm
        val n = fit.lines.size
        fit.lines.forEachIndexed { i, line ->
            val topMm = bw + (nameH - n * (fit.lineHPx / pxPerMm)) / 2f + i * (fit.lineHPx / pxPerMm)
            val p = TextPaint().apply {
                typeface = tf; textSize = sizePx; isAntiAlias = true; textAlign = Paint.Align.CENTER
                color = g(if (stacked) Color.White else CardPalette.TextOnDark).argbInt()
            }
            val y = mm(topMm + (fit.lineHPx / pxPerMm) / 2f) - (p.ascent() + p.descent()) / 2f
            if (stacked) {
                val shadow = TextPaint(p).apply { color = ink.argbInt() }
                c.drawText(line, mm(w / 2f + 0.35f), y + mm(0.35f), shadow)
                p.style = Paint.Style.FILL_AND_STROKE
                p.strokeWidth = mm(tier.inkOutlineMm)
                p.color = ink.argbInt()
                c.drawText(line, mm(w / 2f), y, p)
                p.style = Paint.Style.FILL
                p.color = g(Color.White).argbInt()
                c.drawText(line, mm(w / 2f), y, p)
            } else {
                c.drawText(line, mm(w / 2f), y, p)
            }
        }
    }

    // Pip plate + pip (6.3): fixed position, 10 px diameter floor at thumbnail sizes.
    val plateL = w - PipGeometry.CENTRE_INSET_MM - PipGeometry.PLATE_SIZE_MM / 2f
    val plateT = h - PipGeometry.CENTRE_INSET_MM - PipGeometry.PLATE_SIZE_MM / 2f
    drawRect(g(tier.band), topLeft = Offset(mm(plateL), mm(plateT)), size = Size(mm(PipGeometry.PLATE_SIZE_MM), mm(PipGeometry.PLATE_SIZE_MM)))
    drawRect(ink, topLeft = Offset(mm(plateL), mm(plateT)), size = Size(mm(PipGeometry.PLATE_SIZE_MM), mm(PipGeometry.PLATE_SIZE_MM)), style = Stroke(mm(PipGeometry.PLATE_STROKE_MM)))
    val cx = mm(w - PipGeometry.CENTRE_INSET_MM)
    val cy = mm(h - PipGeometry.CENTRE_INSET_MM)
    val r = max(mm(tier.pipDiameterMm / 2f), PipGeometry.THUMB_PIP_MIN_PX / 2f)
    if (finishId == "gilded" || finishId == "blackMarket") {
        val star = FramePaths.starburst(cx, cy, mm(3.5f), mm(0.9f))
        drawPath(star, g(Color(0xFFD4AF37)))
        drawPath(star, ink, style = Stroke(mm(0.5f)))
    }
    val pip = FramePaths.pipPath(cx, cy, r, tier.pipSides)
    drawPath(pip, g(tier.pipFill))
    drawPath(pip, ink, style = Stroke(mm(PipGeometry.PLATE_STROKE_MM)))
}

@Composable
fun TestCard(
    tier: TierSpec,
    opts: CardOptions,
    showFitChip: Boolean,
    resolved: FinishRegistry.Resolved,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val oswald = remember { ResourcesCompat.getFont(context, R.font.oswald_variable)!! }
    val anton = remember { ResourcesCompat.getFont(context, R.font.anton_regular)!! }
    val inter = remember { ResourcesCompat.getFont(context, R.font.inter_variable)!! }
    val italic = remember { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_italic_variable)!! }
    val art = painterResource(R.drawable.starter_art)
    val cutout = painterResource(R.drawable.cutout_cat)
    val ornament = painterResource(R.drawable.ornament_fan)
    val holo = remember {
        try { android.graphics.RuntimeShader(Shaders.SUNSET_HOLO) } catch (t: Throwable) { null }  // ERR-40
    }
    val assets = remember(oswald, anton, inter, italic, art, cutout, ornament, holo) {
        CardAssets(oswald, anton, inter, italic, art, cutout, ornament, holo)
    }
    val title = if (opts.longTitle) StarterContent.LONG_TITLE else StarterContent.TITLE
    Column(modifier) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val pxPerMm = constraints.maxWidth.toFloat() / StarterContent.TRIM_W_MM
            val fit = remember(tier.id, opts.longTitle, pxPerMm) {
                fitTitle(
                    if (tier.id == "syndicate") assets.anton else assets.oswald,
                    title, StarterContent.TRIM_W_MM - 11f, tier.nameBarHMm,
                    tier.id == "syndicate", pxPerMm
                )
            }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(StarterContent.TRIM_W_MM / StarterContent.TRIM_H_MM)
            ) { drawTestCard(assets, tier, opts, fit, resolved.builtId) }
            if (fit.overflow && showFitChip) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_overflow),
                        contentDescription = stringResource(R.string.cd_overflow),
                        tint = CardPalette.Warn,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(stringResource(R.string.title_overflow), style = MaterialTheme.typography.bodySmall, color = CardPalette.Warn)
                }
            }
        }
        if (resolved.builtId == "sunsetHolo" && holo == null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_overflow),
                    contentDescription = stringResource(R.string.cd_smoke_fail),
                    tint = CardPalette.Warn,
                    modifier = Modifier.size(16.dp)
                )
                Text(stringResource(R.string.err40_shader), style = MaterialTheme.typography.bodySmall, color = CardPalette.Warn)
            }
        }
    }
}