package com.example.logic.ui.screens.detail

import android.graphics.BitmapFactory
import android.graphics.Rect
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.logic.ui.screens.home.viewmodel.GalleryViewModel

@Composable
fun DetailScreen(
    navController: NavController,
    imageUri: String?,
    viewModel: GalleryViewModel = viewModel()
) {

    val context = LocalContext.current
    val uri = imageUri?.let { Uri.parse(it) }

    var faces by remember { mutableStateOf<List<Rect>>(emptyList()) }
    var imageWidth by remember { mutableStateOf(1f) }
    var imageHeight by remember { mutableStateOf(1f) }


    LaunchedEffect(uri) {
        uri?.let {

            // Face detection
            faces = viewModel.detectFaces(it)

            // Get original image size
            context.contentResolver.openInputStream(it)?.use { stream ->
                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeStream(stream, null, options)
                imageWidth = options.outWidth.toFloat()
                imageHeight = options.outHeight.toFloat()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = rememberAsyncImagePainter(uri),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Canvas(modifier = Modifier.fillMaxSize()) {

            val scale = minOf(
                size.width / imageWidth,
                size.height / imageHeight
            )

            val scaledWidth = imageWidth * scale
            val scaledHeight = imageHeight * scale


            val offsetX = (size.width - scaledWidth) / 2
            val offsetY = (size.height - scaledHeight) / 2

            faces.forEach { rect ->

                val left = rect.left * scale + offsetX
                val top = rect.top * scale + offsetY
                val right = rect.right * scale + offsetX
                val bottom = rect.bottom * scale + offsetY

                val centerX = (left + right) / 2
                val centerY = (top + bottom) / 2

                val radius = maxOf(
                    (right - left),
                    (bottom - top)
                ) / 2

                drawCircle(
                    color = Color.Green,
                    radius = radius,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 5f)
                )
            }
        }
    }
}