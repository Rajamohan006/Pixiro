package com.raja.pixiro.android.screens.compress

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.raja.pixiro.android.R
import com.raja.pixiro.android.screens.composable.CustomSlider
import com.raja.pixiro.android.screens.composable.CustomTopBar
import com.raja.pixiro.android.screens.composable.saveBitmapToGallery
import java.io.ByteArrayOutputStream


@Composable
fun CompressImageScreen(
    navController: NavController
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageSizeInMB by remember { mutableStateOf(0f) }
    var compressionLevel by remember { mutableStateOf(100f) }
    var editingBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
        uri?.let {
            val compressed = compressBitmap(context, it, compressionLevel.toInt())
            if (compressed != null) {
                editingBitmap = compressed
                imageSizeInMB = getBitmapSizeInMB(compressed)
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color.Black),
        topBar = {
            CustomTopBar(
                icon = Icons.Default.KeyboardArrowLeft,
                titleText = "Compress Image",
                saveIcon = "save",
                onBackClick = { navController.popBackStack() },
                onSaveClick = {
                    val fileName = "Pixiro_${System.currentTimeMillis()}"
                    editingBitmap?.let { bitmap ->
                        val saved = saveBitmapToGallery(context, bitmap, fileName)
                        if (saved) {
                            Toast.makeText(context, "Image saved to gallery", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show()
                        }
                    } ?: run {
                        Toast.makeText(context, "No image to save", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color.Black),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (imageUri == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .clickable {
                                    imagePickerLauncher.launch("image/*")
                                }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.cloud_upload_24),
                                contentDescription = "Upload Image",
                                tint = Color.White,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    ) {
                        // Image with label on top
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 60.dp), // leave space for slider
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // 1. Compressed image size text above image
                            Text(
                                text = "Compressed Image Size: %.2f MB (at %d%%)".format(imageSizeInMB, compressionLevel.toInt()),
                                color = Color.White,
                                fontSize = 16.sp,
                                modifier = Modifier
                                    .padding(8.dp)
                            )

                            // 2. Full-size image (scaled to fit)
                            Image(
                                painter = rememberAsyncImagePainter(imageUri),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 16.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(colorResource(R.color.colorSurface))
                                .padding(16.dp)
                        ) {
                            CustomSlider(
                                label = "Compression",
                                value = compressionLevel,
                                range = 0f..100f,
                                onChange = { newValue ->
                                    compressionLevel = newValue
                                    imageUri?.let { uri ->
                                        val compressed = compressBitmap(context, uri, newValue.toInt())
                                        if (compressed != null) {
                                            editingBitmap = compressed
                                            imageSizeInMB = getBitmapSizeInMB(compressed)
                                        }
                                    }
                                }
                            )
                        }
                    }

                }
            }
        }
    )
}

fun compressBitmap(context: Context, uri: Uri, quality: Int): Bitmap? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        val outputStream = ByteArrayOutputStream()
        originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        BitmapFactory.decodeByteArray(outputStream.toByteArray(), 0, outputStream.size())
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getBitmapSizeInMB(bitmap: Bitmap): Float {
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
    return stream.size().toFloat() / (1024 * 1024)
}
