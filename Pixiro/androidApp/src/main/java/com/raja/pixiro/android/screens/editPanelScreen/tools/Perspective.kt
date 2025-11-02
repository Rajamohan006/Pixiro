package com.raja.pixiro.android.screens.editPanelScreen.tools

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import com.raja.pixiro.android.R


import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.positionInRoot

@Composable
fun PerspectiveHandles(){
    var scale by remember { mutableStateOf(1f) }
    var rotation by remember { mutableStateOf(0f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var rotationX by remember { mutableStateOf(0f) }
    var rotationY by remember { mutableStateOf(0f) }

    val density = LocalDensity.current.density
    val center = remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEEEEEE))
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, rotationDelta ->
                    offsetX += pan.x
                    offsetY += pan.y
                    scale *= zoom
                    rotation += rotationDelta
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .onGloballyPositioned {
                    val position = it.positionInRoot()
                    val size = it.size
                    center.value = Offset(
                        position.x + size.width / 2,
                        position.y + size.height / 2
                    )
                }
                .graphicsLayer {
                    translationX = offsetX
                    translationY = offsetY
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation
                    rotationX = rotationX
                    rotationY = rotationY
                    cameraDistance = 16 * density
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.compress_24),
                contentDescription = null,
                modifier = Modifier.size(250.dp)
            )

            // Rotation handle at top-right
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 12.dp, y = (-12).dp)
                    .background(Color.Blue, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val handlePos = change.position
                            val dx = handlePos.x - center.value.x
                            val dy = handlePos.y - center.value.y
                            val angle = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
                            rotation = angle
                        }
                    }
            )
        }

        // Optional: Tilt controls at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Text("Tilt X: ${rotationX.toInt()}")
            Slider(value = rotationX, onValueChange = { rotationX = it }, valueRange = -45f..45f)

            Text("Tilt Y: ${rotationY.toInt()}")
            Slider(value = rotationY, onValueChange = { rotationY = it }, valueRange = -45f..45f)
        }
    }
}