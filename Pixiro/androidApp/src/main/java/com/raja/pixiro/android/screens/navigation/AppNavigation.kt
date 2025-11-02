package com.raja.pixiro.android.screens.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raja.pixiro.android.constants.Routes
import com.raja.pixiro.android.screens.compress.CompressFileScreen
import com.raja.pixiro.android.screens.compress.CompressImageScreen
import com.raja.pixiro.android.screens.draftImages.DraftImagesScreen
import com.raja.pixiro.android.screens.home.HomeScreen
import com.raja.pixiro.android.screens.editPanelScreen.ToolScreen
import com.raja.pixiro.android.screens.savedImags.SavedImagesScreen
import com.raja.pixiro.android.screens.savedImags.ViewImageScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
        AppsNavigator.navController = navController

    NavHost(navController = navController, startDestination = Routes.HOMESCREEN) {
        composable(Routes.HOMESCREEN) { HomeScreen(navController) }
        composable(
            route = "${Routes.TOOLSCREEN}?isFromDraftScreen={isFromDraftScreen}&draftImagePath={draftImagePath}",
            arguments = listOf(
                navArgument("isFromDraftScreen") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("draftImagePath") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val isFromDraft = backStackEntry.arguments?.getBoolean("isFromDraftScreen") ?: false
            val draftPath = backStackEntry.arguments?.getString("draftImagePath")

            ToolScreen(
                navController = navController,
                isFromDraftScreen = isFromDraft,
                draftImagePath = draftPath
            )
        }

        composable(Routes.SAVEDIMAGESCREEN) { SavedImagesScreen(navController) }
        composable("${Routes.VIEWIMAGE}/{path}") { backStackEntry ->
            val imagePath = backStackEntry.arguments?.getString("path")
            ViewImageScreen(navController = navController, imagePath = imagePath)
        }
        composable(Routes.DRAFTSCREEN) { DraftImagesScreen(navController) }
        composable(Routes.COMPRESSIMAGE) { CompressImageScreen(navController) }
        composable(Routes.COMPRESSFILE) { CompressFileScreen(navController) }

    }
}
object AppsNavigator {
    lateinit var navController: NavHostController

    fun navigateToHomeScreen() {
        if (::navController.isInitialized) {
            navController.navigate(Routes.HOMESCREEN) {
                popUpTo(0) { inclusive = true } // Clears all backstack
                launchSingleTop = true
            }
        }
    }
}
object AppStateManager {
    fun reset() {
        //MyGlobalViewModel.clear() // ViewModel state clearing
      //  AuthSession.clear()       // Auth/session/token cleanup
       // DraftsManager.reset()     // Form/draft clearing
    }
}