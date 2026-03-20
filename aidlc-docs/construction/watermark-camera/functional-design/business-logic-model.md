# 业务逻辑模型

## 1. 拍照流程

```
用户打开应用
    │
    ▼
检查权限 (Camera + Location)
    │
    ├── 权限未授予 → 请求权限 → 拒绝 → 显示提示，功能受限
    │
    └── 权限已授予
         │
         ▼
    启动相机预览 (CameraX Preview)
    同时启动位置更新 (LocationRepository)
         │
         ▼
    实时显示水印预览层 (Overlay)
    水印内容: 时间戳 + 位置 + 自定义文字
         │
         ▼
    用户点击拍照按钮
         │
         ▼
    CameraX ImageCapture 捕获照片
         │
         ▼
    获取当前时间戳 + 当前位置信息
         │
         ▼
    WatermarkManager 合成水印到照片
         │
         ▼
    跳转到预览页面 (显示带水印照片)
         │
         ├── 用户点击"保存" → PhotoRepository 保存到 MediaStore → 返回相机页
         │
         └── 用户点击"重拍" → 丢弃照片 → 返回相机页
```

## 2. 水印合成逻辑

### 输入
- 原始照片 Bitmap
- 当前时间戳 (格式: yyyy-MM-dd HH:mm:ss)
- GPS 位置信息 (可选，权限拒绝时为空)
- 自定义文字 (可选，用户未设置时为空)

### 处理
1. 创建与原始照片同尺寸的 Canvas
2. 绘制原始照片到 Canvas
3. 计算水印区域（左下角，留 margin）
4. 根据照片尺寸动态计算字体大小（照片宽度 / 50）
5. 绘制半透明黑色背景条（提高可读性）
6. 逐行绘制水印文本：
   - 第一行: 时间戳
   - 第二行: 位置信息（如有）
   - 第三行: 自定义文字（如有）
7. 返回合成后的 Bitmap

### 输出
- 带水印的 Bitmap

## 3. 位置获取逻辑

### 流程
1. 检查 ACCESS_FINE_LOCATION 权限
2. 使用 FusedLocationProviderClient 请求位置
3. 设置超时 10 秒，超时则使用上次已知位置
4. 获取到经纬度后，通过 Geocoder 解析地址
5. 地址解析失败时，显示经纬度格式: "lat, lng"
6. 以 StateFlow 形式持续更新位置状态

### 位置更新策略
- 更新间隔: 30 秒
- 最小距离: 10 米
- 优先级: PRIORITY_BALANCED_POWER_ACCURACY

## 4. 照片存储逻辑

### 保存流程
1. 生成文件名: "WM_yyyyMMdd_HHmmss.jpg"
2. 通过 MediaStore.Images.Media 插入记录
3. 通过 ContentResolver 获取 OutputStream
4. 将 Bitmap 压缩为 JPEG (质量 95%) 写入
5. 更新 MediaStore 记录标记为完成 (IS_PENDING = 0)
6. 返回保存的 Uri

### 版本适配
- API >= 29: 使用 MediaStore + IS_PENDING 机制
- API < 29: 使用 MediaStore + 直接写入 DCIM 目录

## 5. 相册浏览逻辑

### 查询流程
1. 通过 ContentResolver 查询 MediaStore.Images.Media
2. 过滤条件: DISPLAY_NAME LIKE "WM_%"（仅显示本应用拍摄的照片）
3. 按 DATE_TAKEN 降序排列
4. 返回 PhotoItem 列表

### 大图查看
- 通过 Navigation 传递照片 Uri
- 使用 AsyncImage (Coil) 加载大图
- 支持双指缩放
