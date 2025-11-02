package com.raja.pixiro.android.localStore

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageStorageManager {
    private const val IMAGES_FOLDER = "saved_images"
    private const val DRAFT_IMAGES_FOLDER = "draft_images"

    fun saveBitmapToAppStorage(context: Context, bitmap: Bitmap): File {
        val formatter = SimpleDateFormat("ddMMyyyy_HHmmss", Locale.getDefault())
        val formattedDate = formatter.format(Date())
        val dir = File(context.filesDir, IMAGES_FOLDER).apply { mkdirs() }
        val filename = "pixiro_img_$formattedDate.png"
        val file = File(dir, filename)
        FileOutputStream(file).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        return file
    }
    fun saveDraftImagesLocally(context: Context, bitmap: Bitmap): File {
        val formatter = SimpleDateFormat("ddMMyyyy_HHmmss", Locale.getDefault())
        val formattedDate = formatter.format(Date())
        val dir = File(context.filesDir, DRAFT_IMAGES_FOLDER).apply { mkdirs() }
        val filename = "pixiro_img_$formattedDate.png"
        val file = File(dir, filename)
        FileOutputStream(file).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        return file
    }
    fun getAllDraftImages(context: Context): List<File> {
        val dir = File(context.filesDir, DRAFT_IMAGES_FOLDER)
        return dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun getAllImages(context: Context): List<File> {
        val dir = File(context.filesDir, IMAGES_FOLDER)
        return dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun getImagesPaginated(context: Context, page: Int, pageSize: Int = 50): List<File> {
        val allImages = getAllImages(context)
        val fromIndex = page * pageSize
        val toIndex = minOf((page + 1) * pageSize, allImages.size)
        return if (fromIndex < toIndex) allImages.subList(fromIndex, toIndex) else emptyList()
    }
    fun getDraftImagesPaginated(context: Context, page: Int, pageSize: Int = 50): List<File> {
        val allImages = getAllDraftImages(context)
        val fromIndex = page * pageSize
        val toIndex = minOf((page + 1) * pageSize, allImages.size)
        return if (fromIndex < toIndex) allImages.subList(fromIndex, toIndex) else emptyList()
    }
    fun getImageByName(context: Context, imageName: String): File? {
        val dir = File(context.filesDir, IMAGES_FOLDER)
        return dir.listFiles()?.firstOrNull { it.name == imageName }
    }
    fun getDraftImageByName(context: Context, imageName: String): File? {
        val dir = File(context.filesDir, DRAFT_IMAGES_FOLDER)
        return dir.listFiles()?.firstOrNull { it.name == imageName }
    }

    fun shareImageFile(context: Context, fileName: File) {
        val file = File(context.filesDir, "saved_images/$fileName")

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Image"))
    }
    fun downloadFileToGallery(context: Context, file: File, displayName: String): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Pixiro")
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                FileInputStream(file).use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
        }

        return uri
    }
    // compressed images
    fun saveCompressedImageToGallery(context: Context, bitmap: Bitmap): Uri? {
        val filename = "compressed_${System.currentTimeMillis()}.jpg"
        val resolver = context.contentResolver
        val imageCollection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val imageUri = resolver.insert(imageCollection, contentValues)
        imageUri?.let { uri ->
            resolver.openOutputStream(uri)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            }

            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }

        return imageUri
    }

}
