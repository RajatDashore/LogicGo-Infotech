package com.example.logic.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FaceDetectorHelper {

    private val detector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()

        FaceDetection.getClient(options)
    }

    // ✅ For HomeScreen (FAST)
    suspend fun hasFace(context: Context, uri: Uri): Boolean {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val faces = detector.process(image).await()
            faces.isNotEmpty() // ✅ correct
        } catch (e: Exception) {
            false
        }
    }

    // ✅ For DetailScreen (BOUNDING BOXES)
    suspend fun detectFaces(context: Context, uri: Uri): List<Rect> {
        return try {

            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)

            val originalWidth = bitmap.width.toFloat()
            val originalHeight = bitmap.height.toFloat()

            // ✅ Resize for fast detection
            val resizedWidth = 480f
            val resizedHeight = 480f

            val resized = Bitmap.createScaledBitmap(
                bitmap,
                resizedWidth.toInt(),
                resizedHeight.toInt(),
                true
            )

            val image = InputImage.fromBitmap(resized, 0)

            val faces = detector.process(image).await()

            // ✅ Scale back to ORIGINAL coordinates
            val scaleX = originalWidth / resizedWidth
            val scaleY = originalHeight / resizedHeight

            faces.map { face ->

                val rect = face.boundingBox

                Rect(
                    (rect.left * scaleX).toInt(),
                    (rect.top * scaleY).toInt(),
                    (rect.right * scaleX).toInt(),
                    (rect.bottom * scaleY).toInt()
                )
            }

        } catch (e: Exception) {
            emptyList()
        }
    }

    // ✅ Coroutine await
    private suspend fun <T> Task<T>.await(): T =
        suspendCancellableCoroutine { cont ->
            addOnSuccessListener { cont.resume(it) }
            addOnFailureListener { cont.resumeWithException(it) }
        }
}