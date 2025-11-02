package com.raja.pixiro.android.screens.editPanelScreen.tools

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.raja.pixiro.android.R
import com.raja.pixiro.android.data.CurveChannel
import com.raja.pixiro.android.screens.composable.CustomSlider


@Composable
fun CurveToolPanel(
    selectedChannel: CurveChannel,
    onChannelChange: (CurveChannel) -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
            .height(48.dp)
            .background(colorResource(R.color.colorSurface))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Cancel icon
            Icon(
                Icons.Default.Clear,
                contentDescription = "Cancel",
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onCancel() },
                tint = androidx.compose.ui.graphics.Color.White
            )

            // Channel switcher
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(CurveChannel.RED, CurveChannel.GREEN, CurveChannel.BLUE).forEach { channel ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                when (channel) {
                                    CurveChannel.RED -> androidx.compose.ui.graphics.Color.Red
                                    CurveChannel.GREEN -> androidx.compose.ui.graphics.Color.Green
                                    CurveChannel.BLUE -> androidx.compose.ui.graphics.Color.Blue
                                }
                            )
                            .border(
                                width = if (channel == selectedChannel) 2.dp else 0.dp,
                                color = androidx.compose.ui.graphics.Color.White,
                                shape = CircleShape
                            )
                            .clickable { onChannelChange(channel) }
                    )
                }
            }

            // Apply icon
            Icon(
                Icons.Default.Done,
                contentDescription = "Apply",
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onApply() },
                tint = androidx.compose.ui.graphics.Color.White
            )
        }
    }
}
@Composable
fun CurveAdjustmentView(
    curveName: String,
    curveValues: Triple<Float, Float, Float>, // shadows, midtones, highlights
    onChange: (Triple<Float, Float, Float>) -> Unit,
    onLiveUpdate: (Triple<Float, Float, Float>) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        CustomSlider(
            label = "$curveName Shadows",
            value = curveValues.first,
            range = 0f..2f,
            onChange = {
                val updated = Triple(it, curveValues.second, curveValues.third)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
        CustomSlider(
            label = "$curveName Midtones",
            value = curveValues.second,
            range = 0f..2f,
            onChange = {
                val updated = Triple(curveValues.first, it, curveValues.third)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
        CustomSlider(
            label = "$curveName Highlights",
            value = curveValues.third,
            range = 0f..2f,
            onChange = {
                val updated = Triple(curveValues.first, curveValues.second, it)
                onChange(updated)
                onLiveUpdate(updated)
            }
        )
    }
}

fun applyCurveValue(value: Float, curve: Triple<Float, Float, Float>): Float {
    return when {
        value < 0.33f -> value * curve.first      // Shadows
        value < 0.66f -> value * curve.second     // Midtones
        else -> value * curve.third              // Highlights
    }
}
fun applyCurveToBitmap(
    original: Bitmap,
    redCurve: Triple<Float, Float, Float>,
    greenCurve: Triple<Float, Float, Float>,
    blueCurve: Triple<Float, Float, Float>
): Bitmap {
    val width = original.width
    val height = original.height
    val result = Bitmap.createBitmap(
        width,
        height,
        original.config ?: Bitmap.Config.ARGB_8888
    )

    for (x in 0 until width) {
        for (y in 0 until height) {
            val pixel = original.getPixel(x, y)

            val alpha = Color.alpha(pixel)
            val r = Color.red(pixel) / 255f
            val g = Color.green(pixel) / 255f
            val b = Color.blue(pixel) / 255f

            val newR = (applyCurveValue(r, redCurve) * 255).toInt().coerceIn(0, 255)
            val newG = (applyCurveValue(g, greenCurve) * 255).toInt().coerceIn(0, 255)
            val newB = (applyCurveValue(b, blueCurve) * 255).toInt().coerceIn(0, 255)

            result.setPixel(x, y, Color.argb(alpha, newR, newG, newB))
        }
    }

    return result
}
