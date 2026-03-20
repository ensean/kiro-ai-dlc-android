package com.watermarkcamera.data.model

import android.graphics.Color
import android.net.Uri

data class WatermarkConfig(
    val timestamp: String,
    val location: String? = null,
    val customText: String? = null,
    val textColor: Int = Color.WHITE,
    val textSize: Float = 14f,
    val backgroundColor: Int = Color.argb(128, 0, 0, 0)
)

data class PhotoItem(
    val uri: Uri,
    val displayName: String,
    val dateTaken: Long,
    val size: Long
)

sealed class PhotoCaptureState {
    data object Idle : PhotoCaptureState()
    data object Capturing : PhotoCaptureState()
    data class Success(val uri: Uri) : PhotoCaptureState()
    data class Error(val message: String) : PhotoCaptureState()
}

sealed class LocationState {
    data object Loading : LocationState()
    data class Success(val lat: Double, val lng: Double, val address: String?) : LocationState()
    data class Error(val message: String) : LocationState()
    data object Unavailable : LocationState()
}
