package com.example.logic.ui.screens.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.logic.ui.screens.home.viewmodel.GalleryViewModel
import com.example.logic.util.getImagePermission
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: GalleryViewModel = viewModel()
) {

    val context = LocalContext.current
    val images by viewModel.images.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showOnlyFaces by remember { mutableStateOf(false) }

    val permissionState = rememberPermissionState(
        permission = getImagePermission()
    )

    LaunchedEffect(Unit) {
        permissionState.launchPermissionRequest()
    }

    when {


        permissionState.status.isGranted -> {

            LaunchedEffect(Unit) {
                viewModel.loadImages()
            }

            val filteredImages = if (showOnlyFaces) {
                images.filter { it.hasFace }
            } else {
                images
            }

            Column(modifier = Modifier.fillMaxSize()) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = if (showOnlyFaces) "Showing: Faces Only" else "Showing: All Images"
                    )

                    Switch(
                        checked = showOnlyFaces,
                        onCheckedChange = {
                            showOnlyFaces = it
                        }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredImages, key = { it.id }) { image ->

                            Box {
                                Image(
                                    painter = rememberAsyncImagePainter(image.uri),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clickable {
                                            val encodedUri =
                                                android.net.Uri.encode(image.uri.toString())

                                            navController.navigate("detail/$encodedUri")
                                        },
                                    contentScale = ContentScale.Crop
                                )


                                if (image.hasFace) {
                                    Text(
                                        text = "🙂",
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }

        permissionState.status.shouldShowRationale -> {

            // ✅ Show explanation + request again
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Permission is required to show images")

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = {
                    permissionState.launchPermissionRequest()
                }) {
                    Text("Grant Permission")
                }
            }
        }

        else -> {


            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text("Permission permanently denied.\nEnable it from Settings.")

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = {

                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )

                    context.startActivity(intent)

                }) {
                    Text("Open Settings")
                }
            }
        }

    }
}