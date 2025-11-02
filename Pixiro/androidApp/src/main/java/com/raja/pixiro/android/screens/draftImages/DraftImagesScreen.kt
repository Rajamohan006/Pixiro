package com.raja.pixiro.android.screens.draftImages

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.raja.pixiro.android.R
import com.raja.pixiro.android.constants.Routes
import com.raja.pixiro.android.localStore.ImageStorageManager
import com.raja.pixiro.android.screens.composable.CustomTopBar
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DraftImagesScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var page by remember { mutableIntStateOf(0) }
    var images by remember { mutableStateOf<List<File>>(emptyList()) }

    fun loadImages() {
        val newImages = ImageStorageManager.getDraftImagesPaginated(context, page)
        images = images + newImages
    }

    LaunchedEffect(Unit) {
        loadImages()
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex == images.lastIndex && images.size % 50 == 0) {
                    page++
                    loadImages()
                }
            }
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color.Black),
        topBar = {
            CustomTopBar(
                icon = Icons.Default.KeyboardArrowLeft,
                titleText = "Draft Images",
                saveIcon = "save",
                onBackClick = { navController.navigate(Routes.HOMESCREEN) },
            )
        },
        content = { innerPadding ->
            LazyColumn(
                state = listState,
                contentPadding = innerPadding,
                modifier = Modifier.fillMaxSize()
            ) {
                items(images) { file ->
                    SavedImageCard(file = file) {
                        val fileName = file.name
                        val encodedPath = Uri.encode(file.absolutePath)
                        navController.navigate("${Routes.TOOLSCREEN}/$fileName?isFromDraftScreen=true&draftImagePath=$encodedPath") {
                            popUpTo(Routes.DRAFTSCREEN) { inclusive = false }
                        }

                    }

                }
            }
        }
    )
}
@Composable
fun SavedImageCard(
    file: File,
    onClick: () -> Unit
) {
    val rawBitmap = remember(file) { BitmapFactory.decodeFile(file.absolutePath) }
    val bitmap = rawBitmap?.asImageBitmap()
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateString = formatter.format(Date(file.lastModified()))
    var menuExpanded by remember { mutableStateOf(false) }
    var iconButtonSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val context = LocalContext.current
    val displayName = "Pixiro_${formatter.format(Date())}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .clickable(enabled = bitmap != null) { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray),
                contentAlignment = Alignment.Center
            ) {
                Text("Error", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = file.name, style = MaterialTheme.typography.bodyMedium)
            Text(text = dateString, style = MaterialTheme.typography.bodySmall)
        }

        Box(
            modifier = Modifier
                .wrapContentSize()
                .onGloballyPositioned { iconButtonSize = it.size }
        ) {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.menu_overflow),
                    contentDescription = "Menu"
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                offset = with(density) {
                    DpOffset(x = 0.dp, y = iconButtonSize.height.toDp())
                }
            ) {
                DropdownMenuItem(
                    text = { Text("Download") },
                    onClick = {
                        menuExpanded = false
                        ImageStorageManager.downloadFileToGallery(context, file, displayName)
                        Toast.makeText(context, "Saved to Gallery", Toast.LENGTH_SHORT).show()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Share") },
                    onClick = {
                        menuExpanded = false
                        ImageStorageManager.shareImageFile(context, file)
                    }
                )
            }
        }
    }
}
