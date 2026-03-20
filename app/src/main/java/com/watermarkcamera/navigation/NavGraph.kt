package com.watermarkcamera.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.watermarkcamera.ui.camera.CameraScreen
import com.watermarkcamera.ui.gallery.GalleryScreen
import com.watermarkcamera.ui.gallery.PhotoDetailScreen
import com.watermarkcamera.ui.preview.PhotoPreviewScreen
import com.watermarkcamera.ui.settings.SettingsScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object Routes {
    const val CAMERA = "camera"
    const val PREVIEW = "preview/{photoUri}"
    const val GALLERY = "gallery"
    const val PHOTO_DETAIL = "photo_detail/{photoUri}"
    const val SETTINGS = "settings"
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.CAMERA) {
        composable(Routes.CAMERA) {
            CameraScreen(
                onNavigateToGallery = { navController.navigate(Routes.GALLERY) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToPreview = { uri ->
                    val encoded = URLEncoder.encode(uri, StandardCharsets.UTF_8.toString())
                    navController.navigate("preview/$encoded")
                }
            )
        }

        composable(
            route = Routes.PREVIEW,
            arguments = listOf(navArgument("photoUri") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("photoUri") ?: ""
            val photoUri = URLDecoder.decode(encodedUri, StandardCharsets.UTF_8.toString())
            PhotoPreviewScreen(
                photoUri = photoUri,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.GALLERY) {
            GalleryScreen(
                onNavigateBack = { navController.popBackStack() },
                onPhotoClick = { uri ->
                    val encoded = URLEncoder.encode(uri, StandardCharsets.UTF_8.toString())
                    navController.navigate("photo_detail/$encoded")
                }
            )
        }

        composable(
            route = Routes.PHOTO_DETAIL,
            arguments = listOf(navArgument("photoUri") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedUri = backStackEntry.arguments?.getString("photoUri") ?: ""
            val photoUri = URLDecoder.decode(encodedUri, StandardCharsets.UTF_8.toString())
            PhotoDetailScreen(
                photoUri = photoUri,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
