package com.raja.pixiro.android.screens.editPanelScreen.tools

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.text.Layout
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import com.raja.pixiro.android.R
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raja.pixiro.android.data.CurveChannel
import com.raja.pixiro.android.data.RotationChannel
import com.raja.pixiro.android.screens.composable.CustomSlider
import kotlin.math.roundToInt


@Composable
fun RotationToolPanel(
    selectedChannel: RotationChannel,
    onChannelChange: (RotationChannel) -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
            .height(48.dp)
            .background(colorResource(com.raja.pixiro.android.R.color.colorSurface))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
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
                tint = Color.White
            )

            // Channel switcher
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(RotationChannel.ROTATE, RotationChannel.MIRROR).forEach { channel ->
                    val iconRes = when (channel) {
                        RotationChannel.ROTATE -> R.drawable.rotate_image_24
                        RotationChannel.MIRROR -> R.drawable.mirror_image
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(32.dp) // bigger box for better touch target
                            .clip(CircleShape)
                            .background(colorResource(R.color.colorSurface))
                            .border(
                                width = if (channel == selectedChannel) 2.dp else 0.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                            .clickable { onChannelChange(channel) },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = "Channel Icon",
                            modifier = Modifier
                                .size(20.dp), // icon size inside the circle
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                    }
                }
            }

            // Apply icon
            Icon(
                Icons.Default.Done,
                contentDescription = "Apply",
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onApply() },
                tint = Color.White
            )
        }
    }
}

@Composable
fun RotationAdjustmentView(
    selectedChannel: RotationChannel,
    angle: Float,
    onAngleChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        if (selectedChannel == RotationChannel.ROTATE) {
            ScrollableAnglePicker(angle = angle, onAngleChange = onAngleChange)
        }
    }
}
@Composable
fun MirrorAdjustmentView(
    isMirrored: Boolean,
    onToggleMirror: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(top = 24.dp)
            .height(64.dp)
            .width(92.dp)
            .background(color = colorResource(R.color.colorSurface), shape = CircleShape)
            .clickable { onToggleMirror() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isMirrored) "Unmirror" else "Mirror",
            color = Color.White
        )
    }
}

fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

fun mirrorBitmap(bitmap: Bitmap): Bitmap {
    val matrix = Matrix().apply { preScale(-1f, 1f) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
@Composable
fun ScrollableAnglePicker(
    angle: Float,
    onAngleChange: (Float) -> Unit
) {
    val scrollState = rememberScrollableState { delta ->
        onAngleChange((angle + delta / 4f).coerceIn(-180f, 180f))
        delta
    }
    val indicatorColor = Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .scrollable(state = scrollState, orientation = Orientation.Horizontal)
            .background(Color.Black)
    ) {
        val density = LocalDensity.current
        val tickSpacingPx = with(density) { 10.dp.toPx() }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${angle.roundToInt()}°",
                color = Color.White
            )

            Canvas(modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)) {

                val centerX = size.width / 2
                val centerY = size.height / 2
                val tickSpacingPx = 10f

                val halfRange = (size.width / (2 * tickSpacingPx)).toInt()
                val start = maxOf(-180, (angle - halfRange).toInt())
                val end = minOf(180, (angle + halfRange).toInt())

                for (i in start..end) {
                    val offsetFromCenter = (i - angle).toFloat()
                    val x = centerX + offsetFromCenter * tickSpacingPx

                    if (x in 0f..size.width) {
                        val isMajorTick = i % 15 == 0
                        val isCenterTick = i.toFloat().roundToInt() == angle.roundToInt()

                        val lineHeight = when {
                            isCenterTick -> 100f
                            isMajorTick -> 70f
                            else -> 40f
                        }

                        drawLine(
                            color = Color.White,
                            start = Offset(x, centerY - lineHeight / 2),
                            end = Offset(x, centerY + lineHeight / 2),
                            strokeWidth = 2f
                        )

                        if (isMajorTick) {
                            drawContext.canvas.nativeCanvas.apply {
                                drawText(
                                    "$i",
                                    x,
                                    centerY + lineHeight + 20f,
                                    android.graphics.Paint().apply {
                                        color = android.graphics.Color.WHITE
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        textSize = 28f
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }


    }
}

