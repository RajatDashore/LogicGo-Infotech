package com.example.logic.data.remote.repo

import android.content.ContentUris
import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.provider.MediaStore
import com.example.logic.ui.model.ImageItem
import com.example.logic.util.FaceDetectorHelper

class GalleryRepository(private val context: Context) {

    private var cachedImages: List<ImageItem>? = null
    private val faceDetector = FaceDetectorHelper()

    // ✅ FAST load (no detection here)
    fun getImages(): List<ImageItem> {
        return getImagesNormally()
    }

    // ✅ ONLY for HomeScreen badge
    suspend fun hasFace(uri: android.net.Uri): Boolean {
        return faceDetector.hasFace(context, uri)
    }

    // ✅ ONLY for DetailScreen (bounding boxes)
    suspend fun detectFaces(uri: android.net.Uri): List<Rect> {
        return faceDetector.detectFaces(context, uri)
    }

    private fun getImagesNormally(): List<ImageItem> {
        cachedImages?.let { return it }

        val images = mutableListOf<ImageItem>()

        val collection =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_ADDED
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            collection,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->

            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val uri = ContentUris.withAppendedId(collection, id)

                images.add(
                    ImageItem(
                        uri = uri,
                        id = id,
                        hasFace = false // initially false
                    )
                )
            }
        }

        cachedImages = images
        return images
    }
}