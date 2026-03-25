package com.example.logic.ui.screens.home.viewmodel

import android.app.Application
import android.graphics.Rect
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.logic.data.remote.repo.GalleryRepository
import com.example.logic.ui.model.ImageItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GalleryRepository(application)
    private val faceCache = mutableMapOf<String, List<Rect>>()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _images = MutableStateFlow<List<ImageItem>>(emptyList())
    val images: StateFlow<List<ImageItem>> = _images


    fun loadImages() {
        viewModelScope.launch {

            _isLoading.value = true


            val images = repo.getImages()
            _images.value = images

            _isLoading.value = false


            images.forEachIndexed { index, image ->

                launch(Dispatchers.IO) {

                    val hasFace = repo.hasFace(image.uri)

                    val updatedList = _images.value.toMutableList()
                    updatedList[index] = image.copy(hasFace = hasFace)

                    _images.value = updatedList
                }
            }
        }
    }

    suspend fun detectFaces(uri: Uri): List<Rect> {

        val key = uri.toString()


        faceCache[key]?.let { return it }

        val faces = repo.detectFaces(uri)

        faceCache[key] = faces

        return faces
    }
}