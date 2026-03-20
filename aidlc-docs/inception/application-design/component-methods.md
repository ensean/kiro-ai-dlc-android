# 组件方法签名

## 1. CameraViewModel
```kotlin
class CameraViewModel : ViewModel() {
    // 拍照并返回图片 URI
    fun takePhoto(context: Context): Flow<PhotoCaptureState>
    // 获取相机预览用例
    fun getPreviewUseCase(): Preview
    // 获取拍照用例
    fun getImageCaptureUseCase(): ImageCapture
}
```

## 2. WatermarkManager
```kotlin
class WatermarkManager {
    // 生成水印 Bitmap
    fun createWatermarkBitmap(config: WatermarkConfig): Bitmap
    // 将水印合成到照片
    fun applyWatermark(photo: Bitmap, watermark: Bitmap): Bitmap
    // 生成水印文本内容
    fun buildWatermarkText(timestamp: String, location: String?, customText: String?): String
}
```

## 3. LocationRepository
```kotlin
class LocationRepository {
    // 获取当前位置 Flow
    fun getCurrentLocation(): Flow<LocationState>
    // 将经纬度转为地址
    fun reverseGeocode(lat: Double, lng: Double): String?
    // 启动位置更新
    fun startLocationUpdates()
    // 停止位置更新
    fun stopLocationUpdates()
}
```

## 4. PhotoRepository
```kotlin
class PhotoRepository {
    // 保存照片到 MediaStore
    suspend fun savePhoto(bitmap: Bitmap, displayName: String): Uri?
    // 查询所有水印照片
    fun getAllPhotos(): Flow<List<PhotoItem>>
    // 删除照片
    suspend fun deletePhoto(uri: Uri): Boolean
}
```

## 5. GalleryViewModel
```kotlin
class GalleryViewModel : ViewModel() {
    // 照片列表状态
    val photos: StateFlow<List<PhotoItem>>
    // 加载照片列表
    fun loadPhotos()
    // 选中照片查看大图
    fun selectPhoto(photo: PhotoItem)
}
```

## 6. PermissionHelper
```kotlin
object PermissionHelper {
    // 获取所需权限列表（适配不同 API 版本）
    fun getRequiredPermissions(): List<String>
    // 检查是否所有权限已授予
    fun hasAllPermissions(context: Context): Boolean
}
```

## 数据模型

```kotlin
// 水印配置
data class WatermarkConfig(
    val timestamp: String,
    val location: String?,
    val customText: String?,
    val textColor: Int = Color.WHITE,
    val textSize: Float = 14f
)

// 照片项
data class PhotoItem(
    val uri: Uri,
    val displayName: String,
    val dateTaken: Long,
    val size: Long
)

// 拍照状态
sealed class PhotoCaptureState {
    object Idle : PhotoCaptureState()
    object Capturing : PhotoCaptureState()
    data class Success(val uri: Uri) : PhotoCaptureState()
    data class Error(val message: String) : PhotoCaptureState()
}

// 位置状态
sealed class LocationState {
    object Loading : LocationState()
    data class Success(val lat: Double, val lng: Double, val address: String?) : LocationState()
    data class Error(val message: String) : LocationState()
}
```
