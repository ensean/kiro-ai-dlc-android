# 组件依赖关系

## 依赖矩阵

| 组件 | 依赖 |
|------|------|
| CameraViewModel | WatermarkManager, LocationRepository, PhotoRepository, PermissionHelper |
| GalleryViewModel | PhotoRepository |
| WatermarkManager | (无外部组件依赖) |
| LocationRepository | Android FusedLocationProviderClient, Geocoder |
| PhotoRepository | Android MediaStore, ContentResolver |
| PermissionHelper | (无外部组件依赖) |

## 数据流

```
用户点击拍照
    │
    ▼
CameraViewModel
    │
    ├──► CameraX (捕获照片 Bitmap)
    │
    ├──► LocationRepository (获取当前位置)
    │         │
    │         └──► Geocoder (地址解析)
    │
    ├──► WatermarkManager (合成水印)
    │         │
    │         ├── 时间戳
    │         ├── 位置信息
    │         └── 自定义文字
    │
    └──► PhotoRepository (保存到 MediaStore)
              │
              └──► 系统相册
```

## UI 导航结构

```
MainActivity (Compose Navigation Host)
    │
    ├── CameraScreen (主页 - 相机预览 + 拍照)
    │       │
    │       └── PhotoPreviewScreen (拍照后预览)
    │
    ├── GalleryScreen (相册网格)
    │       │
    │       └── PhotoDetailScreen (照片大图)
    │
    └── SettingsScreen (水印自定义文字设置)
```

## 通信模式
- ViewModel ↔ UI: StateFlow / Compose State
- ViewModel ↔ Repository: suspend 函数 + Flow
- 跨页面数据: Navigation arguments (照片 URI)
