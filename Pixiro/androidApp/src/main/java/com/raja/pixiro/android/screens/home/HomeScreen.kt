package com.raja.pixiro.android.screens.home

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.raja.pixiro.android.R
import com.raja.pixiro.android.constants.Routes
import com.raja.pixiro.android.utils.SharedPreferencesManager
import com.raja.pixiro.android.utils.Utils


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val activity = context as Activity
    val prefs = remember { SharedPreferencesManager(context) }

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            prefs.saveImageUri(it) //  Save URI to SharedPreferences
            navController.navigate(Routes.TOOLSCREEN) {
                popUpTo(Routes.HOMESCREEN) { inclusive = false } //  Clear backstack
            }
        }
    }
    val message = stringResource(R.string.permissions_denied)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            imagePickerLauncher.launch("image/*")
        } else {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color.Black),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        modifier = Modifier
                            .padding(16.dp),
                        fontSize = 30.sp,
                        color = colorResource(R.color.colorPrimary),
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        },

        content = { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "add_Photo",
                            tint = Color.White,
                            modifier = Modifier
                                .size(200.dp)
                                .clickable {
                                    if (Utils.hasMediaPermission(context)) {
                                        imagePickerLauncher.launch("image/*")
                                    } else {
                                        Utils.requestMediaPermission(activity, permissionLauncher)
                                    }
                                }
                        )
                    }

                    // This Box keeps the Card pinned at the bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(colorResource(R.color.colorSurface))
                                        .weight(1f)
                                        .clickable{
                                            navController.navigate(Routes.COMPRESSIMAGE) {
                                                popUpTo(Routes.HOMESCREEN) { inclusive = false } //  Clear backstack
                                            }
                                        },                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.compress_24),
                                        contentDescription = "Compress Image",
                                        tint = Color.White,
                                        modifier = Modifier.padding(top = 16.dp).size(42.dp)


                                    )
                                    Text(text = "Compress Images", color = Color.White,
                                        modifier = Modifier.padding(16.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis)
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(colorResource(R.color.colorSurface))
                                        .weight(1f)
                                        .clickable{
                                            navController.navigate(Routes.COMPRESSFILE) {
                                                popUpTo(Routes.HOMESCREEN) { inclusive = false } //  Clear backstack
                                            }
                                        },                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.compress_24),
                                        contentDescription = "Saved",
                                        modifier = Modifier.padding(top = 16.dp).size(42.dp)


                                    )
                                    Text(text = "Compress File", color = Color.White,
                                        modifier = Modifier.padding(12.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(colorResource(R.color.colorSurface))
                                        .weight(1f)
                                        .clickable{
                                            navController.navigate(Routes.DRAFTSCREEN) {
                                                popUpTo(Routes.HOMESCREEN) { inclusive = false } //  Clear backstack
                                            }
                                        },                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.edit_image),
                                        contentDescription = "Draft",
                                        tint = Color.White,
                                        modifier = Modifier.padding(top = 16.dp).size(42.dp)


                                    )
                                    Text(text = "Draft Images", color = Color.White,
                                        modifier = Modifier.padding(16.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis)
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(colorResource(R.color.colorSurface))
                                        .weight(1f)
                                        .clickable{
                                            navController.navigate(Routes.SAVEDIMAGESCREEN) {
                                                popUpTo(Routes.HOMESCREEN) { inclusive = false } //  Clear backstack
                                            }
                                        },                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.photo_library),
                                        contentDescription = "Saved",
                                        modifier = Modifier.padding(top = 16.dp).size(42.dp)


                                    )
                                    Text(text = "Saved Images", color = Color.White,
                                        modifier = Modifier.padding(12.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
@Composable
@Preview(showBackground = false)
fun HomeScreenPreview(){
    HomeScreen(navController = rememberNavController())
}