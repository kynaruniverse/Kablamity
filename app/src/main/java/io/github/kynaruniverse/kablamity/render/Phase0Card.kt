package io.github.kynaruniverse.kablamity.render

import android.graphics.Paint
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.res.ResourcesCompat
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.data.StarterContent
import io.github.kynaruniverse.kablamity.tokens.CardPalette
import io.github.kynaruniverse.kablamity.tokens.TierSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Provisional session-1 card: proves fonts, bundled assets and offline rendering.
 * Session 2 replaces band/pip with the real 6.2 generator; V1 replaces text drawing
 * with the auto-fit engine. This is NOT the H3 renderer yet.
 */
@Composable
fun Phase0Card(tier: TierSpec, showCutout: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val oswald = remember { ResourcesCompat.getFont(context, R.font.oswald_variable)!! }
    val anton = remember { ResourcesCompat.getFont(context, R.font.anton_regular)!! }
    val inter = remember { ResourcesCompat.getFont(context, R.font.inter_variable)!! }
    val italic = remember { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_italic_variable)!! }
    val art = painterResource(R.drawable.starter_art)
    val cutout = painterResource(R.drawable.cutout_cat)
    val ornament = painterResource(R.drawable.ornament_fan)

    Canvas(modifier) {
        val pxPerMm = size.width / StarterContent.TRIM_W_MM
        fun mm(v: Float) = v * pxPerMm
        fun pt(v: Float) = mm(v * StarterContent.PT_TO_MM)   // physical points, font-scale immune
        val w = StarterContent.TRIM_W_MM
        val h = StarterContent.TRIM_H_MM
        val bw = tier.borderWidthMm
        val ink = CardPalette.InkBlack
        val onBand = if (tier.band.luminance() > 0.3f) ink else CardPalette.TextOnDark

        // Rule 7.2 zone arithmetic (provisional; full layout engine is V1).
        val nameH = if (tier.id == "syndicate") 10f else 7f
        val artTop = bw + nameH + 1f
        val footerTop = h - bw - 5f
        val rulesBottom = footerTop - 1f
        val rulesTop = rulesBottom - 22f
        val typeTop = rulesTop - 5.5f
        val artBottom = typeTop - 1f
        val textX = 5.5f
        val textW = w - 11f

        // Band: rough rectangle; stepped corners arrive in session 2.
        drawRect(tier.band)
        drawRect(ink, style = Stroke(mm(tier.inkOutlineMm)))
        val inner = Size(mm(w - 2 * bw), mm(h - 2 * bw))
        drawRect(Color(0xFF14123A), topLeft = Offset(mm(bw), mm(bw)), size = inner)
        drawRect(ink, topLeft = Offset(mm(bw), mm(bw)), size = inner, style = Stroke(mm(tier.inkOutlineMm)))

        // Art window, cutout (alpha proof), ornament.
        val artSize = Size(mm(w - 2 * bw), mm(artBottom - artTop))
        translate(mm(bw), mm(artTop)) { with(art) { draw(artSize) } }
        if (showCutout) {
            val s = min(artSize.width, artSize.height) * 0.8f
            translate(mm(bw) + (artSize.width - s) / 2f, mm(artTop) + (artSize.height - s) / 2f) {
                with(cutout) { draw(Size(s, s)) }
            }
        }
        translate(mm(textX), mm(bw + (nameH - 5f) / 2f)) { with(ornament) { draw(Size(mm(5f), mm(5f))) } }

        drawIntoCanvas { canvas ->
            val c = canvas.nativeCanvas
            fun paint(tf: Typeface, sizePx: Float, color: Color, align: Paint.Align = Paint.Align.LEFT) =
                TextPaint().apply {
                    typeface = tf
                    textSize = sizePx
                    this.color = android.graphics.Color.argb(
                        (color.alpha * 255).toInt(), (color.red * 255).toInt(),
                        (color.green * 255).toInt(), (color.blue * 255).toInt()
                    )
                    isAntiAlias = true
                    textAlign = align
                }
            fun baseline(topMm: Float, heightMm: Float, p: Paint) =
                mm(topMm + heightMm / 2f) - (p.ascent() + p.descent()) / 2f

            // Title: Oswald; Anton on Syndicate (stacked treatment is session 2).
            val titlePaint = paint(if (tier.id == "syndicate") anton else oswald, pt(14f), onBand, Paint.Align.CENTER)
            c.drawText(StarterContent.TITLE, mm(w / 2f), baseline(bw, nameH, titlePaint), titlePaint)

            // Type line.
            val typePaint = paint(inter, pt(6.5f), CardPalette.TextOnDark)
            c.drawText(StarterContent.TYPE, mm(textX), baseline(typeTop, 4.5f, typePaint), typePaint)

            // Rules box: tier default per 5.3.
            val noir = tier.panelNoirDefault
            val boxColor = if (noir) CardPalette.PanelNoir else CardPalette.PaperLight
            val textColor = if (noir) CardPalette.TextOnDark else CardPalette.TextOnPaper
            drawRect(boxColor, topLeft = Offset(mm(textX), mm(rulesTop)), size = Size(mm(textW), mm(22f)))
            val rulesPaint = paint(inter, pt(7.5f), textColor)
            val flavourPaint = paint(italic, pt(6.5f), textColor)
            val widthPx = mm(textW - 2f).toInt()
            val rulesLayout = StaticLayout.Builder
                .obtain(StarterContent.RULES, 0, StarterContent.RULES.length, rulesPaint, widthPx).build()
            val flavourLayout = StaticLayout.Builder
                .obtain(StarterContent.FLAVOUR, 0, StarterContent.FLAVOUR.length, flavourPaint, widthPx).build()
            c.save()
            c.translate(mm(textX + 1f), mm(rulesTop + 1f))
            rulesLayout.draw(c)
            c.translate(0f, rulesLayout.height + mm(1f))
            flavourLayout.draw(c)
            c.restore()

            // Footer stat chips: plain rectangles; stepped shapes are V1.
            StarterContent.STATS.forEachIndexed { i, (label, value) ->
                val x = textX + i * 10f
                drawRect(tier.band, topLeft = Offset(mm(x), mm(footerTop)), size = Size(mm(9f), mm(5f)))
                drawRect(ink, topLeft = Offset(mm(x), mm(footerTop)), size = Size(mm(9f), mm(5f)), style = Stroke(mm(0.3f)))
                val labelPaint = paint(inter, pt(6f), onBand)
                val valuePaint = paint(anton, pt(11f), onBand, Paint.Align.RIGHT)
                c.drawText(label, mm(x + 1f), baseline(footerTop, 5f, labelPaint), labelPaint)
                c.drawText(value, mm(x + 8f), baseline(footerTop, 5f, valuePaint), valuePaint)
            }
        }

        // Pip: exact 6.3 position and sides; plate + final geometry session 2.
        val cx = mm(w - 4.5f)
        val cy = mm(h - 4.5f)
        val r = mm(tier.pipDiameterMm / 2f)
        val pip = Path()
        for (k in 0 until tier.pipSides) {
            val a = -PI / 2 + k * 2 * PI / tier.pipSides
            val px = cx + (r * cos(a)).toFloat()
            val py = cy + (r * sin(a)).toFloat()
            if (k == 0) pip.moveTo(px, py) else pip.lineTo(px, py)
        }
        pip.close()
        drawPath(pip, tier.pipFill)
        drawPath(pip, ink, style = Stroke(mm(0.3f)))
    }
}