package com.example.finalproject.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import androidx.core.graphics.scale


object PhotoLoader {

    private const val MAX_SIDE = 1280

    fun createCapture(context: Context): CaptureTarget {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "src_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return CaptureTarget(uri, file.absolutePath)
    }

    fun decode(path: String, maxSide: Int = MAX_SIDE): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        val max = maxOf(bounds.outWidth, bounds.outHeight)
        while (max / (sample * 2) >= maxSide) sample *= 2

        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(path, options) ?: return null

        val decodedMax = maxOf(decoded.width, decoded.height)
        if (decodedMax <= maxSide) return decoded

        val k = maxSide.toFloat() / decodedMax
        val scaled = decoded.scale((decoded.width * k).toInt(), (decoded.height * k).toInt())
        if (scaled != decoded) decoded.recycle()
        return scaled
    }
}

data class CaptureTarget(val uri: Uri, val path: String)
