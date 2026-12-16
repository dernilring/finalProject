package com.example.finalproject.effects

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.hypot
import kotlin.math.roundToInt
import androidx.core.graphics.scale

object EffectsProcessor {
    fun apply(
        source: Bitmap,
        analysis: Analysis,
        hairColor: Int?,
        eyeColor: Int?
    ): Bitmap {
        val result = source.copy(Bitmap.Config.ARGB_8888, true)
        if (hairColor != null && analysis.hairMask != null) {
            recolorHair(result, analysis.hairMask, hairColor)
        }
        if (eyeColor != null && analysis.landmarks != null) {
            recolorEyes(result, analysis.landmarks, eyeColor)
        }
        return result
    }

    fun scaleDown(source: Bitmap, maxSide: Int = 1024): Bitmap {
        val max = maxOf(source.width, source.height)
        if (max <= maxSide) return source
        val k = maxSide.toFloat() / max
        return source.scale((source.width * k).roundToInt(), (source.height * k).roundToInt())
    }

    private fun recolorHair(bitmap: Bitmap, mask: FloatMask, color: Int) {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val cr = Color.red(color)
        val cg = Color.green(color)
        val cb = Color.blue(color)

        for (y in 0 until h) {
            val my = (y.toFloat() * mask.height / h).toInt().coerceIn(0, mask.height - 1)
            for (x in 0 until w) {
                val mx = (x.toFloat() * mask.width / w).toInt().coerceIn(0, mask.width - 1)
                val a = mask.values[my * mask.width + mx]
                if (a <= 0.05f) continue

                val i = y * w + x
                val p = pixels[i]

                val lum = (0.299f * Color.red(p) + 0.587f * Color.green(p) + 0.114f * Color.blue(p)) / 255f
                val shade = 0.30f + 0.95f * lum

                val alpha = a.coerceAtMost(1f) * 0.88f
                val r = (cr * shade).toInt().coerceIn(0, 255)
                val g = (cg * shade).toInt().coerceIn(0, 255)
                val b = (cb * shade).toInt().coerceIn(0, 255)

                pixels[i] = Color.rgb(
                    (Color.red(p) * (1 - alpha) + r * alpha).roundToInt().coerceIn(0, 255),
                    (Color.green(p) * (1 - alpha) + g * alpha).roundToInt().coerceIn(0, 255),
                    (Color.blue(p) * (1 - alpha) + b * alpha).roundToInt().coerceIn(0, 255)
                )
            }
        }
        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }

    private fun recolorEyes(bitmap: Bitmap, landmarks: List<NormalizedLandmark>, color: Int) {
        if (landmarks.size < 478) return

        val canvas = Canvas(bitmap)
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)

        val irises = listOf(
            intArrayOf(468, 469, 470, 471, 472),
            intArrayOf(473, 474, 475, 476, 477)
        )

        for (points in irises) {
            val center = landmarks[points[0]]
            val cx = center.x() * w
            val cy = center.y() * h

            var radius = 0f
            for (k in 1..4) {
                val p = landmarks[points[k]]
                val d = hypot(p.x() * w - cx, p.y() * h - cy)
                if (d > radius) radius = d
            }
            if (radius < 2f) continue

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb(210, r, g, b),
                    Color.argb(200, r, g, b),
                    Color.argb(0, r, g, b)
                ),
                floatArrayOf(0f, 0.40f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, radius, paint)
        }
    }
}
