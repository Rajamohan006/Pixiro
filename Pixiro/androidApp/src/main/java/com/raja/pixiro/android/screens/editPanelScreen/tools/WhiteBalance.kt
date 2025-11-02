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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.raja.pixiro.android.R
import com.raja.pixiro.android.data.WhiteBalanceSettings
import com.raja.pixiro.android.screens.composable.CustomSlider


@Composable
fun WhiteBalanceToolPanel(
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
            .height(42.dp)
            .background(colorResource(R.color.colorSurface)),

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
fun WhiteBalanceImageView(
    settings: WhiteBalanceSettings,
    onChange: (WhiteBalanceSettings) -> Unit,
    onLiveUpdate: (WhiteBalanceSettings) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)
        .verticalScroll(rememberScrollState())) {
        CustomSlider(
            label = "Temperature",
            value = settings.temperature,
            range = -1f..1f,
            onChange = {
                val updated = settings.copy(temperature = it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
        CustomSlider(
            label = "Tint",
            value = settings.tint,
            range = -1f..1f,
            onChange = {
                val updated = settings.copy(tint = it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
    }
}
fun applyWhiteBalance(bitmap: Bitmap, settings: WhiteBalanceSettings): Bitmap {
    val colorMatrix = ColorMatrix()

    // Temperature: adjust blue-yellow
    val temp = settings.temperature
    val r = 1f + temp * 0.2f
    val b = 1f - temp * 0.2f

    val temperatureMatrix = ColorMatrix(
        floatArrayOf(
            r, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, b, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    // Tint: adjust green-magenta
    val tint = settings.tint
    val g = 1f + tint * 0.2f
    val m = 1f - tint * 0.2f

    val tintMatrix = ColorMatrix(
        floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, g, 0f, 0f, 0f,
            0f, 0f, m, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    colorMatrix.postConcat(temperatureMatrix)
    colorMatrix.postConcat(tintMatrix)

    return applyWhiteBalanceColorMatrix(bitmap, colorMatrix)
}
fun applyWhiteBalanceColorMatrix(source: Bitmap, colorMatrix: ColorMatrix): Bitmap {
    val result = Bitmap.createBitmap(source.width, source.height, source.config ?: Bitmap.Config.ARGB_8888)

    val canvas = Canvas(result)
    val paint = Paint()

    val colorFilter = ColorMatrixColorFilter(colorMatrix)
    paint.colorFilter = colorFilter

    canvas.drawBitmap(source, 0f, 0f, paint)

    return result
}

