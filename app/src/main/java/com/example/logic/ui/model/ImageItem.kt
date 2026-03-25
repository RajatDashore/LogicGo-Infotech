package com.example.logic.ui.model

import android.graphics.Rect
import android.net.Uri

data class ImageItem(
    val uri: Uri,
    val id: Long,
    val hasFace: Boolean = false,
    val faces: List<Rect> = emptyList()
)