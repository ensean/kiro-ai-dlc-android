# 水印相机 - 代码生成计划

## 项目结构 (Greenfield - Android/Kotlin/Compose)

```
app/
├── build.gradle.kts
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/watermarkcamera/
│   │   ├── WatermarkCameraApp.kt          # Application + Hilt
│   │   ├── MainActivity.kt                # 入口 Activity
│   │   ├── navigation/
│   │   │   └── NavGraph.kt                # Navigation 路由
│   │   ├── ui/
│   │   │   ├── camera/
│   │   │   │   ├── CameraScreen.kt        # 相机预览页
│   │   │   │   └── CameraViewModel.kt     # 相机 ViewModel
│   │   │   ├── preview/
│   │   │   │   └── PhotoPreviewScreen.kt  # 拍照预览页
│   │   │   ├── gallery/
│   │   │   │   ├── GalleryScreen.kt       # 相册网格页
│   │   │   │   ├── GalleryViewModel.kt    # 相册 ViewModel
│   │   │   │   └── PhotoDetailScreen.kt   # 照片大图页
│   │   │   ├── settings/
│   │   │   │   └── SettingsScreen.kt      # 水印文字设置页
│   │   │   └── theme/
│   │   │       └── Theme.kt               # Material 3 主题
│   │   ├── data/
│   │   │   ├── model/
│   │   │   │   └── Models.kt              # 数据模型
│   │   │   └── repository/
│   │   │       ├── LocationRepository.kt  # 位置仓库
│   │   │       └── PhotoRepository.kt     # 照片仓库
│   │   ├── watermark/
│   │   │   └── WatermarkManager.kt        # 水印管理器
│   │   ├── permission/
│   │   │   └── PermissionHelper.kt        # 权限工具
│   │   └── di/
│   │       └── AppModule.kt               # Hilt DI 模块
│   └── res/
│       └── values/
│           └── strings.xml
├── build.gradle.kts (project-level)
├── settings.gradle.kts
└── gradle.properties
```

## 代码生成步骤

### Step 1: 项目配置文件
- [x] 生成 settings.gradle.kts
- [x] 生成 project-level build.gradle.kts
- [x] 生成 app/build.gradle.kts (依赖: CameraX, Hilt, Compose, Coil, Location)
- [x] 生成 gradle.properties

### Step 2: 应用入口和清单
- [x] 生成 AndroidManifest.xml (权限声明 + Activity)
- [x] 生成 WatermarkCameraApp.kt (Hilt Application)
- [x] 生成 MainActivity.kt (Compose 入口)

### Step 3: 数据层
- [x] 生成 Models.kt (WatermarkConfig, PhotoItem, PhotoCaptureState, LocationState)
- [x] 生成 LocationRepository.kt (GPS + Geocoder)
- [x] 生成 PhotoRepository.kt (MediaStore CRUD)

### Step 4: 业务逻辑层
- [x] 生成 WatermarkManager.kt (水印合成)
- [x] 生成 PermissionHelper.kt (权限管理)
- [x] 生成 AppModule.kt (Hilt DI)

### Step 5: UI 层 - 相机
- [x] 生成 CameraViewModel.kt
- [x] 生成 CameraScreen.kt (CameraX 预览 + 水印 Overlay + 拍照按钮)

### Step 6: UI 层 - 预览和相册
- [x] 生成 PhotoPreviewScreen.kt (拍照后预览 + 保存/重拍)
- [x] 生成 GalleryViewModel.kt
- [x] 生成 GalleryScreen.kt (照片网格)
- [x] 生成 PhotoDetailScreen.kt (大图查看)

### Step 7: UI 层 - 设置和导航
- [x] 生成 SettingsScreen.kt (自定义水印文字)
- [x] 生成 Theme.kt (Material 3 主题)
- [x] 生成 NavGraph.kt (Navigation 路由)
- [x] 生成 strings.xml (字符串资源)
