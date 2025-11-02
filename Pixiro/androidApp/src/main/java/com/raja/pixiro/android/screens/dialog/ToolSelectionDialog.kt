package com.raja.pixiro.android.screens.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.raja.pixiro.android.R
import com.raja.pixiro.android.constants.ToolType
import com.raja.pixiro.android.screens.editPanelScreen.ToolBoxViewComponent

@Composable
fun ToolSelectionDialog(
    onDismiss: () -> Unit,
    onSelectTool: (ToolType) -> Unit
) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF1E1E1E), // dark background
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onDismiss() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Tools",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.size(48.dp)) // Placeholder to balance close icon
                }

                Divider(color = Color.Gray)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ToolBoxViewComponent(
                            icon = R.drawable.tune_24,
                            text = ToolType.Tune.displayName,
                            onClick = {
                                onSelectTool(ToolType.Tune)
                                onDismiss()
                            }
                        )
                        ToolBoxViewComponent(
                            icon = R.drawable.curve,
                            text = ToolType.Curve.displayName,
                            onClick = {
                                onSelectTool(ToolType.Curve)
                                onDismiss()
                            }
                        )
                        ToolBoxViewComponent(
                            icon = R.drawable.whitebalance_24,
                            text = ToolType.WhiteBalance.displayName,
                            onClick = {
                                onSelectTool(ToolType.WhiteBalance)
                                onDismiss()
                            }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ToolBoxViewComponent(
                            icon = R.drawable.rotate_image_24,
                            text = ToolType.Rotation.displayName,
                            onClick = {
                                onSelectTool(ToolType.Rotation)
                                onDismiss()
                            }
                        )
                        ToolBoxViewComponent(
                            icon = R.drawable.crop_24,
                            text = ToolType.Crop.displayName,
                            onClick = {
                                onSelectTool(ToolType.Crop)
                                onDismiss()
                            }
                        )
                        ToolBoxViewComponent(
                            icon = R.drawable.perspective_24,
                            text = ToolType.Perspective.displayName,
                            onClick = {
                                onSelectTool(ToolType.Perspective)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun PreviewToolSelectionDialog() {
    ToolSelectionDialog(
        onDismiss = {},
        onSelectTool = {}
    )
}
