package com.raja.pixiro.android.screens.editPanelScreen

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.raja.pixiro.android.R
import com.raja.pixiro.android.data.CurveChannel
import com.raja.pixiro.android.constants.Routes
import com.raja.pixiro.android.constants.ToolType
import com.raja.pixiro.android.data.RotationChannel
import com.raja.pixiro.android.data.TuneToolSettings
import com.raja.pixiro.android.data.WhiteBalanceSettings
import com.raja.pixiro.android.localStore.ImageStorageManager
import com.raja.pixiro.android.screens.composable.CustomTopBar
import com.raja.pixiro.android.screens.composable.ToolHistoryManager
import com.raja.pixiro.android.screens.composable.saveBitmapToGallery
import com.raja.pixiro.android.screens.dialog.ToolSelectionDialog
import com.raja.pixiro.android.screens.editPanelScreen.tools.CurveAdjustmentView
import com.raja.pixiro.android.screens.editPanelScreen.tools.CurveToolPanel
import com.raja.pixiro.android.screens.editPanelScreen.tools.MirrorAdjustmentView
import com.raja.pixiro.android.screens.editPanelScreen.tools.PerspectiveHandles
import com.raja.pixiro.android.screens.editPanelScreen.tools.RotationAdjustmentView
import com.raja.pixiro.android.screens.editPanelScreen.tools.RotationToolPanel
import com.raja.pixiro.android.screens.editPanelScreen.tools.TuneImageView
import com.raja.pixiro.android.screens.editPanelScreen.tools.TuneToolPanel
import com.raja.pixiro.android.screens.editPanelScreen.tools.WhiteBalanceImageView
import com.raja.pixiro.android.screens.editPanelScreen.tools.WhiteBalanceToolPanel
import com.raja.pixiro.android.screens.editPanelScreen.tools.applyCurveToBitmap
import com.raja.pixiro.android.screens.editPanelScreen.tools.applyTuneToBitmap
import com.raja.pixiro.android.screens.editPanelScreen.tools.applyWhiteBalance
import com.raja.pixiro.android.screens.editPanelScreen.tools.mirrorBitmap
import com.raja.pixiro.android.screens.editPanelScreen.tools.rotateBitmap
import com.raja.pixiro.android.utils.SharedPreferencesManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@SuppressLint("UnrememberedMutableState")
@Composable
fun ToolScreen(
    navController: NavController,
    isFromDraftScreen: Boolean = false,
    draftImagePath: String? = null
) {
    val context = LocalContext.current
    val prefs = remember { SharedPreferencesManager(context) }
    val imageUri = remember { if (!isFromDraftScreen) prefs.getImageUri() else null }    //dialog
    var showToolDialog by remember { mutableStateOf(false) }
    val imageBitmap = remember(imageUri, draftImagePath, isFromDraftScreen) {
        try {
            when {
                isFromDraftScreen && !draftImagePath.isNullOrEmpty() -> {
                    val file = File(draftImagePath)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else null
                }

                imageUri != null -> {
                    val source = ImageDecoder.createSource(context.contentResolver, imageUri)
                    ImageDecoder.decodeBitmap(source).asImageBitmap()
                }

                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
    // Show dummy gray bitmap if null
    val originalBitmap = remember {
        imageBitmap?.asAndroidBitmap()?.copy(Bitmap.Config.ARGB_8888, true)
            ?: Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888).apply {
                eraseColor(android.graphics.Color.GRAY)
            }
    }

    // Editing state
    var editingBitmap by remember {
        mutableStateOf(originalBitmap.copy(Bitmap.Config.ARGB_8888, true))
    }

    var previewBitmap by remember {
        mutableStateOf(editingBitmap.asImageBitmap())
    }
    //history
    val bitmapHistory = remember { ToolHistoryManager().apply { push(editingBitmap) } } // push initial state
    var currentHistoryBitmap by remember { mutableStateOf<Bitmap?>(editingBitmap) }
    // 75% of screen height
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp
    val targetHeight = screenHeightDp * 0.60f
    //save image in gallery
    val scope = rememberCoroutineScope()
    //ondestory life cycle
    val lifecycleOwner = LocalLifecycleOwner.current

    // To avoid saving the same image multiple times
    var isSaved by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && editingBitmap != null && !isSaved) {
                ImageStorageManager.saveDraftImagesLocally(context, editingBitmap)
                isSaved = true
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


        // Tune selection & history
    var selectedTool by remember { mutableStateOf<ToolType?>(null) }
    var previewSettings by remember { mutableStateOf(TuneToolSettings()) } // last applied
    var currentSettings by remember { mutableStateOf(previewSettings) } // currently editing

    // Curve editing
    var redCurve by remember { mutableStateOf(Triple(1f, 1f, 1f)) }
    var greenCurve by remember { mutableStateOf(Triple(1f, 1f, 1f)) }
    var blueCurve by remember { mutableStateOf(Triple(1f, 1f, 1f)) }
    var savedRedCurve by remember { mutableStateOf(redCurve) }
    var savedGreenCurve by remember { mutableStateOf(greenCurve) }
    var savedBlueCurve by remember { mutableStateOf(blueCurve) }

    var selectedCurveChannel by remember { mutableStateOf(CurveChannel.RED) }

    //whiteBalance
    var draftWhiteBalanceSettings by remember { mutableStateOf(WhiteBalanceSettings()) }
    var committedWhiteBalanceSettings by remember { mutableStateOf(WhiteBalanceSettings()) }
    val coroutineScope = rememberCoroutineScope()
    //rotation
    var selectedRotationChannel by remember { mutableStateOf(RotationChannel.ROTATE) }
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var isMirrored by remember { mutableStateOf(false) }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color.Black),
        topBar = {
            CustomTopBar(
                icon = Icons.Default.KeyboardArrowLeft,
                titleText = "Edit Panel",
                saveIcon = "save",
                onBackClick = {
                    if(isFromDraftScreen){
                        navController.navigate(Routes.DRAFTSCREEN)
                    }else{
                        navController.navigate(Routes.HOMESCREEN)
                    }},
                onSaveClick = {
                    scope.launch {
                        val fileName = "Pixiro_${System.currentTimeMillis()}"

                        // Save to Gallery (MediaStore)
                        val gallerySaved = saveBitmapToGallery(context, editingBitmap, fileName)

                        // Save to Internal Storage
                        val savedFile = ImageStorageManager.saveBitmapToAppStorage(context, editingBitmap)

                        if (gallerySaved && savedFile.exists()) {
                            isSaved = true
                            bitmapHistory.reset()
                            Toast.makeText(context, "Image successfully saved to gallery.", Toast.LENGTH_SHORT).show()
                            navController.navigate(Routes.HOMESCREEN) {
                                popUpTo(Routes.TOOLSCREEN) { inclusive = true }
                            }
                        } else {
                            Toast.makeText(context, "Failed to save the image. Try again later.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                undoIcon = painterResource(R.drawable.undo),
                onUndoClick = {
                    bitmapHistory.undo()?.let {
                        currentHistoryBitmap = it.copy(Bitmap.Config.ARGB_8888, true)
                        editingBitmap = currentHistoryBitmap!!
                        previewBitmap = editingBitmap.asImageBitmap()
                    }
                },
                onRedoClick = {
                    bitmapHistory.redo()?.let {
                        currentHistoryBitmap = it.copy(Bitmap.Config.ARGB_8888, true)
                        editingBitmap = currentHistoryBitmap!!
                        previewBitmap = editingBitmap.asImageBitmap()                     }
                },
                redoIcon = painterResource(R.drawable.redo),
            )
        },
        content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Log.d("selectedTool==>", selectedTool.toString())
                    if (selectedTool in listOf(ToolType.Tune, ToolType.WhiteBalance, ToolType.Curve)) {
                        AndroidView(
                            factory = {
                                ImageView(context).apply {
                                    scaleType = ImageView.ScaleType.FIT_CENTER
                                    adjustViewBounds = true
                                }
                            },
                            update = { it.setImageBitmap(previewBitmap.asAndroidBitmap()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(targetHeight)
                        )
                    }

                    if (selectedTool != null) {
                        val tool = selectedTool
                        tool?.let {
                            when (it) {
                                ToolType.Tune -> {
                                        TuneToolPanel(
                                            onApply = {
                                                previewSettings = currentSettings
                                                editingBitmap = previewBitmap.asAndroidBitmap()
                                                selectedTool = null
                                                currentHistoryBitmap= previewBitmap.asAndroidBitmap()
                                                bitmapHistory.push(currentHistoryBitmap!!)
                                            },
                                            onCancel = {
                                                currentSettings = previewSettings
                                                selectedTool = null
                                            },
                                        )

                                        TuneImageView(
                                            settings = currentSettings,
                                            onChange = { currentSettings = it },
                                            onLiveUpdate = {
                                                // Trigger live bitmap update with new settings
                                                coroutineScope.launch {
                                                    delay(16)
                                                    val tuned = applyTuneToBitmap(editingBitmap, it)
                                                    previewBitmap = tuned.asImageBitmap()
                                                }
                                            }
                                        )
                                    }
                                ToolType.Curve -> {
                                    // Top Curve tool panel with channel switch, Apply, Cancel
                                    CurveToolPanel(
                                        selectedChannel = selectedCurveChannel,
                                        onChannelChange = { selectedCurveChannel = it },
                                        onApply = {
                                            savedRedCurve = redCurve
                                            savedGreenCurve = greenCurve
                                            savedBlueCurve = blueCurve
                                            editingBitmap = previewBitmap.asAndroidBitmap() // ✅ Save curve result
                                            selectedTool = null
                                            currentHistoryBitmap= previewBitmap.asAndroidBitmap()
                                            bitmapHistory.push(currentHistoryBitmap!!) // ✅ Push to undo stack
                                        },
                                        onCancel = {
                                            redCurve = savedRedCurve
                                            greenCurve = savedGreenCurve
                                            blueCurve = savedBlueCurve
                                            selectedTool = null
                                        }
                                    )

                                    // Curve sliders for selected channel with live preview
                                    when (selectedCurveChannel) {
                                        CurveChannel.RED -> CurveAdjustmentView(
                                            curveName = "Red",
                                            curveValues = redCurve,
                                            onChange = { redCurve = it },
                                            onLiveUpdate = {
                                                coroutineScope.launch {
                                                    delay(16)
                                                    val curveAdjusted = applyCurveToBitmap(
                                                        editingBitmap,
                                                        redCurve = it,
                                                        greenCurve = greenCurve,
                                                        blueCurve = blueCurve
                                                    )
                                                    previewBitmap = curveAdjusted.asImageBitmap()
                                                }
                                            }
                                        )

                                        CurveChannel.GREEN -> CurveAdjustmentView(
                                            curveName = "Green",
                                            curveValues = greenCurve,
                                            onChange = { greenCurve = it },
                                            onLiveUpdate = {
                                                coroutineScope.launch {
                                                    delay(16)
                                                    val curveAdjusted = applyCurveToBitmap(
                                                        editingBitmap,
                                                        redCurve = redCurve,
                                                        greenCurve = it,
                                                        blueCurve = blueCurve
                                                    )
                                                    previewBitmap = curveAdjusted.asImageBitmap()
                                                }
                                            }
                                        )

                                        CurveChannel.BLUE -> CurveAdjustmentView(
                                            curveName = "Blue",
                                            curveValues = blueCurve,
                                            onChange = { blueCurve = it },
                                            onLiveUpdate = {
                                                coroutineScope.launch {
                                                    delay(16)
                                                    val curveAdjusted = applyCurveToBitmap(
                                                        editingBitmap,
                                                        redCurve = redCurve,
                                                        greenCurve = greenCurve,
                                                        blueCurve = it
                                                    )
                                                    previewBitmap = curveAdjusted.asImageBitmap()
                                                }
                                            }
                                        )
                                    }
                                }
                                ToolType.WhiteBalance -> {
                                    WhiteBalanceToolPanel(
                                        onApply = {
                                            committedWhiteBalanceSettings = draftWhiteBalanceSettings
                                            editingBitmap = previewBitmap.asAndroidBitmap() // ✅ Commit changes
                                            selectedTool = null
                                            currentHistoryBitmap= previewBitmap.asAndroidBitmap()
                                            bitmapHistory.push(currentHistoryBitmap!!)                                        },
                                        onCancel = {
                                            draftWhiteBalanceSettings = committedWhiteBalanceSettings
                                            selectedTool = null
                                        }
                                    )

                                    WhiteBalanceImageView(
                                        settings = draftWhiteBalanceSettings,
                                        onChange = { draftWhiteBalanceSettings = it },
                                        onLiveUpdate = {
                                            coroutineScope.launch {
                                                delay(16)
                                                val adjusted = applyWhiteBalance(editingBitmap, it)
                                                previewBitmap = adjusted.asImageBitmap()
                                            }
                                        }
                                    )

                                }
                                ToolType.Rotation -> {
                                    RotationToolPanel(
                                        selectedChannel = selectedRotationChannel,
                                        onChannelChange = { selectedRotationChannel = it },
                                        onApply = {
                                            editingBitmap = previewBitmap.asAndroidBitmap()
                                            selectedTool = null
                                            currentHistoryBitmap= previewBitmap.asAndroidBitmap()
                                            bitmapHistory.push(currentHistoryBitmap!!)
                                        },
                                        onCancel = {
                                            previewBitmap = editingBitmap.asImageBitmap()
                                            selectedTool = null
                                        }
                                    )

                                    when (selectedRotationChannel) {
                                        RotationChannel.ROTATE -> {
                                            RotationAdjustmentView(
                                                selectedChannel = selectedRotationChannel,
                                                angle = rotationAngle,
                                                onAngleChange = { newAngle ->
                                                    rotationAngle = newAngle
                                                    coroutineScope.launch {
                                                        delay(16)
                                                        val rotated = rotateBitmap(editingBitmap, newAngle)
                                                        previewBitmap = rotated.asImageBitmap()
                                                    }
                                                }
                                            )
                                        }

                                        RotationChannel.MIRROR -> {
                                            MirrorAdjustmentView(
                                                isMirrored = isMirrored,
                                                onToggleMirror = {
                                                    isMirrored = !isMirrored
                                                    coroutineScope.launch {
                                                        delay(16)
                                                        val rotated = rotateBitmap(editingBitmap, rotationAngle)
                                                        val finalBitmap = if (isMirrored) mirrorBitmap(rotated) else rotated
                                                        previewBitmap = finalBitmap.asImageBitmap()
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                                ToolType.Perspective ->  {
                                    PerspectiveHandles()
                                }
                                ToolType.Crop -> {

                                }




                            }
                        }
                    }else{
                        if (showToolDialog) {
                            ToolSelectionDialog(
                                onDismiss = { showToolDialog = false },
                                onSelectTool = { tool ->
                                    selectedTool = tool
                                    showToolDialog = false
                                }
                            )
                        } else {
                            TabToSelectTools(
                                onClick = { showToolDialog = true }
                            )
                        }
                    }
                }
        }
    )
}
@Composable
@Preview(showBackground = true)
fun PreviewTabToSelectTools() {
    TabToSelectTools {

    }
    
}
@Composable
fun TabToSelectTools(
    onClick: () -> Unit
){
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth()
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
                Icon(
                    Icons.Default.Clear, contentDescription = "Cancel", modifier = Modifier
                        .size(20.dp)
                        .clickable { }, tint = Color.White
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                }
                Spacer(modifier = Modifier.weight(1f))

                // Right-aligned icon
                Icon(
                    Icons.Default.Done, contentDescription = "Apply", modifier = Modifier
                        .size(20.dp)
                        .clickable {

                        }, tint = Color.White
                )
            }

        }
        Column(
            modifier = Modifier
                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                .fillMaxSize()
                .clickable { onClick() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.padding(10.dp)
                    .padding(42.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tap to select Tools",
                    color = colorResource(R.color.colorSecondary),
                    fontSize = 24.sp,
                    fontFamily = FontFamily(Font(R.font.poppins_regular)),
                )
            }
        }
    }

}

@Composable
@Preview(showBackground = false)
fun ToolScreenPreview() {
    ToolScreen(
        navController = rememberNavController()
    )
}

