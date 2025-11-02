package com.raja.pixiro.android.screens.compress

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.itextpdf.text.pdf.PdfReader
import com.itextpdf.text.pdf.PdfStamper

import com.raja.pixiro.android.R
import com.raja.pixiro.android.screens.composable.CustomSlider

import com.raja.pixiro.android.screens.composable.CustomTopBar
import java.io.File
import java.io.FileOutputStream

@Composable
fun CompressFileScreen(
    navController: NavController
) {
    val context = LocalContext.current

    var inputPdfUri by remember { mutableStateOf<Uri?>(null) }
    var inputPdfName by remember { mutableStateOf("") }
    var originalSize by remember { mutableStateOf<Float?>(null) }
    var compressedSize by remember { mutableStateOf<Float?>(null) }
    var outputFile by remember { mutableStateOf<File?>(null) }
    var compressionLevel by remember { mutableStateOf(5f) } // Between 0 (none) and 9 (best)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        inputPdfUri = uri
        compressedSize = null
        outputFile = null

        uri?.let {
            val fileName = getFileNameFromUri(context, it)
            inputPdfName = fileName ?: "Selected PDF"

            val inputFile = File(context.cacheDir, "input.pdf")
            val inputStream = context.contentResolver.openInputStream(it)
            inputStream?.use { stream -> inputFile.outputStream().use { stream.copyTo(it) } }

            originalSize = inputFile.length().toFloat() / (1024 * 1024)

            val outFile = File(context.cacheDir, "compressed_output.pdf")
            compressPdf(inputFile, outFile, compressionLevel.toInt())
            outputFile = outFile
            compressedSize = outFile.length().toFloat() / (1024 * 1024)
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                icon = Icons.Default.KeyboardArrowLeft,
                titleText = "Compress PDF",
                saveIcon = "save",
                onBackClick = { navController.popBackStack() },
                onSaveClick = {
                    outputFile?.let { file ->
                        val saved = saveFileToDownloads(context, file)
                        Toast.makeText(
                            context,
                            if (saved) "Saved to Downloads" else "Save failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    } ?: Toast.makeText(context, "No file to save", Toast.LENGTH_SHORT).show()
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (inputPdfUri == null) {
                IconButton(onClick = { launcher.launch("application/pdf") }) {
                    Icon(
                        painter = painterResource(id = R.drawable.cloud_upload_24),
                        contentDescription = "Upload PDF",
                        tint = Color.White,
                        modifier = Modifier.size(100.dp)
                    )
                }
            } else {
                Text(text = inputPdfName, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Original Size: %.2f MB".format(originalSize ?: 0f), color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Compressed Size: %.2f MB (at level %.0f)".format(
                        compressedSize ?: 0f,
                        compressionLevel
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
                CustomSlider(
                    label = "Compression Level (0-9)",
                    value = compressionLevel,
                    range = 0f..9f,
                    onChange = { newValue ->
                        compressionLevel = newValue
                        inputPdfUri?.let {
                            val inputFile = File(context.cacheDir, "input.pdf")
                            val outFile = File(context.cacheDir, "compressed_output.pdf")
                            compressPdf(inputFile, outFile, compressionLevel.toInt())
                            outputFile = outFile
                            compressedSize = outFile.length().toFloat() / (1024 * 1024)
                        }
                    }
                )
            }
        }
    }
}

// ✅ Compression using iTextG
fun compressPdf(inputFile: File, outputFile: File, compression: Int) {
    try {
        val reader = PdfReader(inputFile.absolutePath) // from itextg
        val stamper = PdfStamper(reader, FileOutputStream(outputFile))
        stamper.setFullCompression()
        stamper.writer.setCompressionLevel(compression)
        stamper.close()
        reader.close()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}


// ✅ Extract filename
fun getFileNameFromUri(context: Context, uri: Uri): String? {
    val returnCursor = context.contentResolver.query(uri, null, null, null, null)
    returnCursor?.use {
        val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        it.moveToFirst()
        return it.getString(nameIndex)
    }
    return null
}

// ✅ Save file to Downloads
fun saveFileToDownloads(context: Context, file: File): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, file.name)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    file.inputStream().copyTo(outputStream)
                }
                true
            } ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    } else {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val destFile = File(downloadsDir, file.name)
            file.copyTo(destFile, overwrite = true)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}


