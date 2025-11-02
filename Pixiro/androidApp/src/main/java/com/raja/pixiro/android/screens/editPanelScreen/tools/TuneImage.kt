package com.raja.pixiro.android.screens.editPanelScreen.tools

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.raja.pixiro.android.R
import com.raja.pixiro.android.data.TuneToolSettings
import com.raja.pixiro.android.screens.composable.CustomSlider



@Composable
fun TuneToolPanel(
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
            .height(42.dp)
            .background(Color.Black),

        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Default.Clear, contentDescription = "Cancel", modifier = Modifier
                .size(20.dp)
                .clickable { onCancel() }, tint = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
            }
            Spacer(modifier = Modifier.weight(1f))

            // Right-aligned icon
            Icon(Icons.Default.Done, contentDescription = "Apply", modifier = Modifier
                .size(20.dp)
                .clickable {onApply() }, tint = Color.White)
        }
    }

}
@Composable
fun TuneImageView(
    settings: TuneToolSettings,
    onChange: (TuneToolSettings) -> Unit,
    onLiveUpdate: (TuneToolSettings) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)
        .verticalScroll(rememberScrollState())) {
        CustomSlider(
            label = "Brightness",
            value = settings.brightness,
            range = 0f..2f,
            onChange = {
                val updated = settings.copy(brightness = it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
        CustomSlider(
            label = "Contrast",
            value = settings.contrast,
            range = 0f..3f,
            onChange = {
                val updated = settings.copy(contrast = it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
        CustomSlider(
            label = "Saturation",
            value = settings.saturation,
            range = 0f..3f,
            onChange = {
                val updated = settings.copy(saturation = it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
        CustomSlider(
            label = "Warmth",
            value = settings.warmth,
            range = -1f..1f,
            onChange = {
                val updated = settings.copy(warmth = it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
    }
}

fun applyTuneToBitmap(original: Bitmap, settings: TuneToolSettings): Bitmap {
    val colorMatrix = TuneImageColorMatrix(
        settings.brightness,
        settings.contrast,
        settings.saturation,
        settings.warmth
    )

    val paint = Paint().apply {
        colorFilter = ColorMatrixColorFilter(colorMatrix)
    }

    val result = Bitmap.createBitmap(original.width, original.height, original.config ?: Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)
    canvas.drawBitmap(original, 0f, 0f, paint)

    return result
}
fun TuneImageColorMatrix(
    brightness: Float, // Expected range: 0f..2f, default 1f
    contrast: Float,   // Expected range: 0f..3f, default 1f
    saturation: Float, // Expected range: 0f..3f, default 1f
    warmth: Float      // Expected range: -1f..1f, default 0f
): ColorMatrix {
    val matrix = ColorMatrix()

    // 1. Saturation
    val satMatrix = ColorMatrix()
    satMatrix.setSaturation(saturation)
    matrix.postConcat(satMatrix)

    // 2. Contrast
    // Center point for contrast is 128, we shift and scale around it.
    val contrastScale = contrast
    val translate = (1 - contrastScale) * 128f
    val contrastMatrix = ColorMatrix(
        floatArrayOf(
            contrastScale, 0f, 0f, 0f, translate,
            0f, contrastScale, 0f, 0f, translate,
            0f, 0f, contrastScale, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    matrix.postConcat(contrastMatrix)

    // 3. Brightness
    val brightnessOffset = (brightness - 1f) * 255f
    val brightnessMatrix = ColorMatrix(
        floatArrayOf(
            1f, 0f, 0f, 0f, brightnessOffset,
            0f, 1f, 0f, 0f, brightnessOffset,
            0f, 0f, 1f, 0f, brightnessOffset,
            0f, 0f, 0f, 1f, 0f
        )
    )
    matrix.postConcat(brightnessMatrix)

    // 4. Warmth – adjusts red and blue bias
    val warmthClamped = warmth.coerceIn(-1f, 1f)
    val redScale = 1f + warmthClamped
    val blueScale = 1f - warmthClamped
    val warmthMatrix = ColorMatrix(
        floatArrayOf(
            redScale, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, blueScale, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    matrix.postConcat(warmthMatrix)

    return matrix
}

