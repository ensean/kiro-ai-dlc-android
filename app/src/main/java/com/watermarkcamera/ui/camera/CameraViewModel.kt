package com.watermarkcamera.ui.camera

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watermarkcamera.data.model.LocationState
import com.watermarkcamera.data.model.PhotoCaptureState
import com.watermarkcamera.data.model.WatermarkConfig
import com.watermarkcamera.data.repository.LocationRepository
import com.watermarkcamera.data.repository.PhotoRepository
import com.watermarkcamera.watermark.WatermarkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val photoRepository: PhotoRepository,
    private val watermarkManager: WatermarkManager
) : ViewModel() {

    private val _captureState = MutableStateFlow<PhotoCaptureState>(PhotoCaptureState.Idle)
    val captureState: StateFlow<PhotoCaptureState> = _captureState.asStateFlow()

    val locationState: StateFlow<LocationState> = locationRepository.locationState

    private val _customText = MutableStateFlow("")
    val customText: StateFlow<String> = _customText.asStateFlow()

    val imageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
        .build()

    private val cameraExecutor = Executors.newSingleThreadExecutor()

    fun refreshLocation() {
        viewModelScope.launch {
            locationRepository.refreshLocation()
        }
    }

    fun loadCustomText(context: Context) {
        val prefs = context.getSharedPreferences("watermark_prefs", Context.MODE_PRIVATE)
        _customText.value = prefs.getString("custom_text", "") ?: ""
    }

    fun takePhoto(context: Context) {
        if (_captureState.value is PhotoCaptureState.Capturing) return
        _captureState.value = PhotoCaptureState.Capturing

        val tempFile = File(context.cacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()

        imageCapture.takePicture(
            outputOptions,
            cameraExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    viewModelScope.launch {
                        try {
                            val bitmap = withContext(Dispatchers.IO) {
                                BitmapFactory.decodeFile(tempFile.absolutePath)
                            }
                            if (bitmap == null) {
                                _captureState.value = PhotoCaptureState.Error("无法解码照片")
                                return@launch
                            }

                            val config = buildWatermarkConfig()
                            val watermarkedBitmap = withContext(Dispatchers.Default) {
                                watermarkManager.applyWatermark(bitmap, config)
                            }

                            val savedUri = photoRepository.savePhoto(watermarkedBitmap)
                            bitmap.recycle()
                            watermarkedBitmap.recycle()
                            tempFile.delete()

                            if (savedUri != null) {
                                _captureState.value = PhotoCaptureState.Success(savedUri)
                            } else {
                                _captureState.value = PhotoCaptureState.Error("保存照片失败")
                            }
                        } catch (e: Exception) {
                            _captureState.value = PhotoCaptureState.Error(e.message ?: "处理照片失败")
                            tempFile.delete()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    _captureState.value = PhotoCaptureState.Error(exception.message ?: "拍照失败")
                    tempFile.delete()
                }
            }
        )
    }

    private fun buildWatermarkConfig(): WatermarkConfig {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val location = when (val state = locationState.value) {
            is LocationState.Success -> state.address ?: "${String.format(Locale.US, "%.4f", state.lat)}, ${String.format(Locale.US, "%.4f", state.lng)}"
            is LocationState.Unavailable -> "位置未知"
            is LocationState.Error -> "位置未知"
            is LocationState.Loading -> "定位中..."
        }
        val text = _customText.value.ifBlank { null }
        return WatermarkConfig(timestamp = timestamp, location = location, customText = text)
    }

    fun resetCaptureState() {
        _captureState.value = PhotoCaptureState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        cameraExecutor.shutdown()
    }
}
