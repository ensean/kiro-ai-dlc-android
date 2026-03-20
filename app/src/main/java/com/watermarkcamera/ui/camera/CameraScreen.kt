package com.watermarkcamera.ui.camera

import android.content.Context
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.watermarkcamera.data.model.LocationState
import com.watermarkcamera.data.model.PhotoCaptureState
import com.watermarkcamera.permission.PermissionHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPreview: (String) -> Unit,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val permissionsState = rememberMultiplePermissionsState(
        permissions = PermissionHelper.getRequiredPermissions()
    )
    val captureState by viewModel.captureState.collectAsState()
    val locationState by viewModel.locationState.collectAsState()
    val customText by viewModel.customText.collectAsState()

    LaunchedEffect(Unit) {
        permissionsState.launchMultiplePermissionRequest()
        viewModel.loadCustomText(context)
        // Initial location refresh
        if (PermissionHelper.hasLocationPermission(context)) {
            viewModel.refreshLocation()
        }
    }

    // Refresh location when permissions change
    LaunchedEffect(permissionsState.allPermissionsGranted, permissionsState.revokedPermissions.size) {
        if (PermissionHelper.hasLocationPermission(context)) {
            viewModel.refreshLocation()
        }
    }

    // Periodically refresh location every 30 seconds
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000)
            if (PermissionHelper.hasLocationPermission(context)) {
                viewModel.refreshLocation()
            }
        }
    }

    LaunchedEffect(captureState) {
        if (captureState is PhotoCaptureState.Success) {
            val uri = (captureState as PhotoCaptureState.Success).uri
            viewModel.resetCaptureState()
            onNavigateToPreview(uri.toString())
        }
    }

    if (!PermissionHelper.hasCameraPermission(context)) {
        PermissionRequiredScreen(onRequestPermission = {
            permissionsState.launchMultiplePermissionRequest()
        })
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            // Camera preview
            CameraPreview(viewModel = viewModel)

            // Watermark overlay
            WatermarkOverlay(
                locationState = locationState,
                customText = customText,
                modifier = Modifier.align(Alignment.BottomStart)
            )

            // Capture indicator
            if (captureState is PhotoCaptureState.Capturing) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }

            // Error message
            if (captureState is PhotoCaptureState.Error) {
                Text(
                    text = (captureState as PhotoCaptureState.Error).message,
                    color = Color.Red,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(8.dp)
                )
            }

            // Bottom controls
            BottomControls(
                onGalleryClick = onNavigateToGallery,
                onCaptureClick = { viewModel.takePhoto(context) },
                onSettingsClick = onNavigateToSettings,
                isCapturing = captureState is PhotoCaptureState.Capturing,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun CameraPreview(viewModel: CameraViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    viewModel.imageCapture
                )
            } catch (_: Exception) { }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
            } catch (_: Exception) { }
        }
    }

    AndroidView(
        factory = {
            previewView.apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun WatermarkOverlay(
    locationState: LocationState,
    customText: String,
    modifier: Modifier = Modifier
) {
    val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    val locationText = when (locationState) {
        is LocationState.Success -> locationState.address ?: "${String.format(Locale.US, "%.4f", locationState.lat)}, ${String.format(Locale.US, "%.4f", locationState.lng)}"
        is LocationState.Loading -> "定位中..."
        is LocationState.Unavailable -> "位置未知"
        is LocationState.Error -> "位置未知"
    }

    Column(
        modifier = modifier
            .padding(start = 16.dp, bottom = 100.dp)
            .background(Color.Black.copy(alpha = 0.5f), MaterialTheme.shapes.small)
            .padding(8.dp)
    ) {
        Text(text = timestamp, color = Color.White, fontSize = 12.sp)
        Text(text = locationText, color = Color.White, fontSize = 12.sp)
        if (customText.isNotBlank()) {
            Text(text = customText, color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
private fun BottomControls(
    onGalleryClick: () -> Unit,
    onCaptureClick: () -> Unit,
    onSettingsClick: () -> Unit,
    isCapturing: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 32.dp, end = 32.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onGalleryClick) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "相册",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        // Capture button
        IconButton(
            onClick = onCaptureClick,
            enabled = !isCapturing,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (isCapturing) 0.5f else 0.9f))
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }

        IconButton(onClick = onSettingsClick) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "设置",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun PermissionRequiredScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "需要相机权限才能使用",
                style = MaterialTheme.typography.titleMedium
            )
            androidx.compose.material3.TextButton(onClick = onRequestPermission) {
                Text("授予权限")
            }
        }
    }
}
