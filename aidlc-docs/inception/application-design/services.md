# 服务层设计

## 架构概览

采用 MVVM + Repository 模式，服务层通过 ViewModel 协调各组件。

## 服务定义

### 1. CameraService (由 CameraViewModel 协调)
- **职责**: 协调相机预览、拍照、水印合成、保存的完整流程
- **编排流程**:
  1. 用户点击拍照 → CameraX ImageCapture 捕获照片
  2. 获取当前 LocationState → 构建水印文本
  3. WatermarkManager 生成水印并合成到照片
  4. PhotoRepository 保存带水印照片到 MediaStore
  5. 返回保存结果给 UI 层

### 2. LocationService (由 LocationRepository 封装)
- **职责**: 提供位置信息的获取和地址解析
- **编排流程**:
  1. 检查位置权限
  2. 使用 FusedLocationProviderClient 获取位置
  3. 通过 Geocoder 解析地址
  4. 以 Flow 形式向上层提供位置状态

### 3. StorageService (由 PhotoRepository 封装)
- **职责**: 管理照片的持久化存储和查询
- **编排流程**:
  1. 通过 MediaStore API 保存照片
  2. 适配不同 Android 版本的存储策略
  3. 提供照片列表查询

## 依赖注入
- 使用 Hilt 进行依赖注入
- Repository 层注入到 ViewModel
- Manager/Helper 类通过 Hilt Module 提供
