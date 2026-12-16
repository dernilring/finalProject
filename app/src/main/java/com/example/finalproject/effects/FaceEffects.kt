package com.example.finalproject.effects

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenter
import java.nio.ByteBuffer
class FaceEffects(context: Context) : AutoCloseable {

    private val segmenter: ImageSegmenter = ImageSegmenter.createFromOptions(
        context,
        ImageSegmenter.ImageSegmenterOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(HAIR_MODEL).build())
            .setRunningMode(RunningMode.IMAGE)
            .setOutputConfidenceMasks(true)
            .setOutputCategoryMask(false)
            .build()
    )

    private val landmarker: FaceLandmarker = FaceLandmarker.createFromOptions(
        context,
        FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(FACE_MODEL).build())
            .setRunningMode(RunningMode.IMAGE)
            .setNumFaces(1)
            .setOutputFaceBlendshapes(false)
            .build()
    )

    private val hairMaskIndex: Int = run {
        val index = segmenter.labels.indexOfFirst { it.equals("hair", ignoreCase = true) }
        if (index >= 0) index else 1
    }

    fun analyze(bitmap: Bitmap): Analysis {
        val input = bitmap.copy(Bitmap.Config.ARGB_8888, false)
        val mpImage = BitmapImageBuilder(input).build()
        try {
            var mask: FloatMask? = null
            val segResult = segmenter.segment(mpImage)
            val masks = segResult.confidenceMasks().orElse(null)
            if (masks != null && hairMaskIndex < masks.size) {
                val hair = masks[hairMaskIndex]
                val buffer: ByteBuffer = ByteBufferExtractor.extract(hair)
                val values = FloatArray(hair.width * hair.height)
                buffer.asFloatBuffer().get(values)
                mask = FloatMask(values, hair.width, hair.height)
            }

            val faceResult = landmarker.detect(mpImage)
            val landmarks = faceResult.faceLandmarks().firstOrNull()

            return Analysis(mask, landmarks)
        } finally {
            mpImage.close()
        }
    }

    override fun close() {
        segmenter.close()
        landmarker.close()
    }

    companion object {
        private const val HAIR_MODEL = "hair_segmenter.tflite"
        private const val FACE_MODEL = "face_landmarker.task"
    }
}

class FloatMask(val values: FloatArray, val width: Int, val height: Int)

data class Analysis(
    val hairMask: FloatMask?,
    val landmarks: List<NormalizedLandmark>?
)
