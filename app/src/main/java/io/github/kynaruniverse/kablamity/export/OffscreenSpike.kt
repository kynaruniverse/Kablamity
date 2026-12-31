package io.github.kynaruniverse.kablamity.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlendMode
import android.graphics.HardwareRenderer
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import android.graphics.Typeface
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.graphics.asAndroidPath
import io.github.kynaruniverse.kablamity.R
import io.github.kynaruniverse.kablamity.render.FramePaths
import io.github.kynaruniverse.kablamity.render.Shaders
import kotlinx.coroutines.android.asCoroutineDispatcher
import java.io.File

data class SpikeResult(
    val width: Int, val height: Int, val ms: Long, val kb: Long,
    val ok: Boolean, val error: String? = null, val file: File? = null
)

/**
 * BX-3 / AC-05: RenderNode + HardwareRenderer + ImageReader offscreen render of the
 * shader finish at the two export sizes. Graphics-Canvas mirror of the finish plus a
 * protected title/pip (9.5 order). Either outcome closes AC-05; failure -> 14.2 fallback.
 */
object OffscreenSpike {
    private val thread = HandlerThread("kablamity-spike").apply { start() }
    private val dispatcher = Handler(thread.looper).asCoroutineDispatcher()
    fun dispatcher() = dispatcher

    suspend fun runBoth(context: Context): List<SpikeResult> =
        kotlinx.coroutines.withContext(dispatcher) {
            listOf(render(context, 815, 1110), render(context, 1630, 2220))
        }

    private fun render(context: Context, w: Int, h: Int): SpikeResult {
        val t0 = System.nanoTime()
        val reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2)
        val renderer = HardwareRenderer()
        return try {
            renderer.setSurface(reader.surface)
            val node = RenderNode("spike")
            renderer.setContentRoot(node)
            val c = node.beginRecording(w, h)

            val shader = RuntimeShader(Shaders.SUNSET_HOLO)
            shader.setFloatUniform("iResolution", w.toFloat(), h.toFloat())
            shader.setFloatUniform("iTilt", 0f, 0f)
            shader.setFloatUniform("iTime", 0f)
            shader.setFloatUniform("iIntensity", 0.8f)
            shader.setFloatUniform("iAngle", 90f)
            shader.setFloatUniform("iScale", 3f)
            shader.setFloatUniform("iSparkle", 0.35f)
            shader.setFloatUniform("iSeed", 7f)
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply {
                this.shader = shader
                blendMode = BlendMode.SOFT_LIGHT
            })

            // Frame band + protected layers, mirroring 9.5 draw order.
            val bw = w * 0.067f
            c.drawRect(bw, bw, w - bw, h - bw, Paint().apply { color = 0xFF14123A.toInt() })
            val title = Typeface.create(ResourcesCompat.getFont(context, R.font.oswald_variable), Typeface.NORMAL)
            c.drawText(
                "Neon Alley Cat", w / 2f, bw * 2.2f, Paint().apply {
                    typeface = title; textSize = w * 0.055f; textAlign = Paint.Align.CENTER
                    color = 0xFFF5F1FA.toInt(); isAntiAlias = true
                }
            )
            val pip = FramePaths.pipPath(w - bw * 1.5f, h - bw * 1.5f, w * 0.03f, 3)
            c.drawPath(pip.asAndroidPath(), Paint().apply { color = 0xFF3C424B.toInt(); style = Paint.Style.FILL })

            node.endRecording()
            val request = renderer.createRenderRequest()
            request.setWaitForPresent(true)
            request.syncAndDraw()

            val image = reader.acquireLatestImage()
                ?: return SpikeResult(w, h, ms(t0), 0, false, "no image acquired")
            val bmp = imageToBitmap(image, w, h)
            image.close()

            val dir = File(context.cacheDir, "export_spike").apply { mkdirs() }
            val file = File(dir, "spike_${w}x$h.png")
            file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bmp.recycle()
            SpikeResult(w, h, ms(t0), file.length() / 1024, true, null, file)
        } catch (t: Throwable) {
            SpikeResult(w, h, ms(t0), 0, false, t.javaClass.simpleName + ": " + (t.message ?: ""))
        } finally {
            renderer.destroy()
            reader.close()
        }
    }

    private fun ms(t0: Long) = (System.nanoTime() - t0) / 1_000_000

    private fun imageToBitmap(image: android.media.Image, w: Int, h: Int): Bitmap {
        val plane = image.planes[0]
        val buf = plane.buffer
        val ints = IntArray(w * h)
        for (y in 0 until h) {
            val row = y * plane.rowStride
            for (x in 0 until w) {
                val i = row + x * plane.pixelStride
                val r = buf.get(i).toInt() and 0xFF
                val g = buf.get(i + 1).toInt() and 0xFF
                val b = buf.get(i + 2).toInt() and 0xFF
                val a = buf.get(i + 3).toInt() and 0xFF
                ints[y * w + x] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        return Bitmap.createBitmap(ints, w, h, Bitmap.Config.ARGB_8888)
    }
}