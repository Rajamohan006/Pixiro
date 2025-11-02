package com.raja.pixiro.android

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.raja.pixiro.Greeting
import com.raja.pixiro.android.screens.navigation.AppNavigation
import com.raja.pixiro.android.screens.navigation.AppStateManager
import com.raja.pixiro.android.screens.navigation.AppsNavigator

class MainActivity : ComponentActivity() {
    private lateinit var appUpdateManager: AppUpdateManager
    private val REQUEST_CODE_UPDATE = 1234

    private var lastPausedTime: Long = 0L
    private val SESSION_TIMEOUT = 3 * 60 * 1000
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            PixiroTheme {
                AppNavigation()
                appUpdateManager = AppUpdateManagerFactory.create(this)

                checkForAppUpdate()
            }
        }
    }
    override fun onPause() {
        super.onPause()
        lastPausedTime = System.currentTimeMillis()
    }

    override fun onResume() {
        super.onResume()
        val now = System.currentTimeMillis()
        val elapsed = now - lastPausedTime

        if (elapsed > SESSION_TIMEOUT) {
            // User was away too long
            resetToHomeAndClearState()
        }
    }

    private fun resetToHomeAndClearState() {
        // Use any mechanism to reset the app UI or state
        AppStateManager.reset() // custom singleton or ViewModel reset logic
        AppsNavigator.navigateToHomeScreen() // depends on how you’ve implemented navigation
    }
    private fun checkForAppUpdate() {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (
                appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                // IMMEDIATE or FLEXIBLE
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE, // or FLEXIBLE
                    this,
                    REQUEST_CODE_UPDATE
                )
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_UPDATE) {
            if (resultCode != RESULT_OK) {
                Toast.makeText(this, "Update cancelled", Toast.LENGTH_SHORT).show()
            }
        }
    }

}

