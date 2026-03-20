# 应用组件设计

## 项目包名
`aws.demo.camera`

## 架构模式
MVVM (Model-View-ViewModel) + Repository Pattern

## 组件总览

### 1. CameraComponent (相机组件)
- **职责**: 管理相机预览、拍照操作
- **接口**:
  - 启动/停止相机预览
  - 执行拍照并返回图片数据
  - 管理相机生命周期
- **依赖**: CameraX Library

### 2. WatermarkComponent (水印组件)
- **职责**: 生成水印内容、将水印合成到照片上
- **接口**:
  - 根据配置生成水印 Bitmap
  - 将水印叠加到原始照片上
  - 提供水印预览层
- **依赖**: LocationComponent

### 3. LocationComponent (定位组件)
- **职责**: 获取 GPS 位置、地址解析
- **接口**:
  - 请求位置更新
  - 获取当前位置（经纬度）
  - 将经纬度转换为可读地址（Geocoder）
- **依赖**: Android Location Services

### 4. StorageComponent (存储组件)
- **职责**: 照片保存到系统相册
- **接口**:
  - 保存带水印照片到 MediaStore
  - 查询已保存的照片列表
  - 删除照片
- **依赖**: MediaStore API

### 5. GalleryComponent (相册组件)
- **职责**: 浏览已拍摄的水印照片
- **接口**:
  - 加载照片列表（网格展示）
  - 查看照片大图
- **依赖**: StorageComponent

### 6. PermissionComponent (权限组件)
- **职责**: 统一管理运行时权限请求
- **接口**:
  - 检查权限状态
  - 请求权限
  - 处理权限结果回调
- **权限列表**: CAMERA, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, READ_MEDIA_IMAGES (API 33+) / READ_EXTERNAL_STORAGE (API < 33)
