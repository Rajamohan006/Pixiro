package com.raja.pixiro.android.screens.editPanelScreen

import android.graphics.Bitmap
import android.graphics.Matrix

fun applyRotationAndMirror(bitmap: Bitmap, rotation: Float, mirror: Boolean): Bitmap {
    val matrix = Matrix()

    // Mirror if needed
    if (mirror) {
        matrix.preScale(-1f, 1f) // flip horizontally
    }

    // Rotate if needed
    if (rotation != 0f) {
        matrix.postRotate(rotation)
    }

    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
