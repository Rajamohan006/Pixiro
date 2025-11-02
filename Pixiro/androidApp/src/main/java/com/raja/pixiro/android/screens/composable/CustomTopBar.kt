package com.raja.pixiro.android.screens.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.raja.pixiro.android.R
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp





@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBar(
    icon: ImageVector? = null,
    titleText: String,
    saveIcon: String?,
    onBackClick:(() -> Unit)? = null,
    onSaveClick: (() -> Unit)? = null,
    undoIcon: Painter? = null,
    redoIcon: Painter? = null,
    onUndoClick: (() -> Unit)? = null,
    onRedoClick: (() -> Unit)? = null,
    ) {
    TopAppBar(
        title = {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left section: Back icon + title
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = "Back",
                            tint = colorResource(R.color.colorPrimary),
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { onBackClick?.invoke() }
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = titleText,
                        fontSize = 20.sp,
                        color = colorResource(R.color.colorPrimary),
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                }
                Row {
                    undoIcon?.let {
                        Icon(
                            painter = it,
                            contentDescription = null,
                            tint = colorResource(R.color.colorPrimary),
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.CenterVertically)
                                .clickable { onUndoClick?.invoke() }
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                        redoIcon?.let {
                            Icon(
                                painter = it,
                                contentDescription = null,
                                tint = colorResource(R.color.colorPrimary),
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.CenterVertically)
                                    .clickable { onRedoClick?.invoke() }
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        saveIcon?.let {
                            Text(
                                text = "SAVE",
                                color = colorResource(R.color.colorPrimary),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .clickable { onSaveClick?.invoke() }
                            )

                        }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Black
        )
    )

}
