package com.raja.pixiro.android.screens.savedImags

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.raja.pixiro.android.constants.Routes
import com.raja.pixiro.android.localStore.ImageStorageManager
import com.raja.pixiro.android.localStore.ImageStorageManager.getImageByName
import com.raja.pixiro.android.screens.composable.CustomTopBar

@Composable
fun ViewImageScreen(
    navController: NavController,
    imagePath: String?
) {
    val context = LocalContext.current

    val imageName = remember(imagePath) {
        imagePath?.substringAfterLast("/") ?: "Untitled"
    }
    var menuExpanded by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    val file = remember(imageName) {
        getImageByName(context, imageName)
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color.Black),
        topBar = {
            CustomTopBarViewImage(
                icon = Icons.Default.KeyboardArrowLeft,
                titleText = imageName,
                onBackClick = { navController.navigate(Routes.HOMESCREEN) },
                menuIcon = Icons.Default.MoreVert,
                onMenuClick = { menuExpanded = true },
                menuContent = {
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        offset = with(density) {
                            DpOffset(x = 0.dp, y = 40.dp)
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Download") },
                            onClick = {
                                menuExpanded = false
                                file?.let {
                                    ImageStorageManager.downloadFileToGallery(context, it, imageName)
                                    Toast.makeText(context, "Saved to Gallery", Toast.LENGTH_SHORT).show()
                                } ?: Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Share") },
                            onClick = {
                                menuExpanded = false
                                file?.let {
                                    ImageStorageManager.shareImageFile(context, it)
                                } ?: Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                file?.let { file ->
                    val bitmap = remember(file) {
                        BitmapFactory.decodeFile(file.absolutePath)
                    }

                    bitmap?.let {
                        ZoomableImage(bitmap = it)
                    } ?: Text("Failed to load image", color = Color.White)
                } ?: Text("No image path provided", color = Color.White)

            }
        }

    )
}
@Composable
fun ZoomableImage(bitmap: Bitmap) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale *= zoomChange
        offset += offsetChange
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 5f) // zoom range 1x - 5x
                    offset += pan
                }
            }
    ) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Zoomable Image",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .align(Alignment.Center)
                .clip(RoundedCornerShape(12.dp))
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBarViewImage(
    icon: ImageVector,
    titleText: String,
    onBackClick: () -> Unit,
    menuIcon: ImageVector? = null,
    onMenuClick: (() -> Unit)? = null,
    menuContent: (@Composable () -> Unit)? = null
) {
    TopAppBar(
        title = { Text(text = titleText, color = Color.White) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(icon, contentDescription = "Back", tint = Color.White)
            }
        },
        actions = {
            if (menuIcon != null && onMenuClick != null) {
                Box {
                    IconButton(onClick = onMenuClick) {
                        Icon(menuIcon, contentDescription = "Menu", tint = Color.White)
                    }
                    menuContent?.invoke()
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Black
        )
    )
}

