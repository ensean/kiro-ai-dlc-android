# 单元测试指令

## 测试范围

由于这是一个 Android 客户端应用，核心可测试逻辑集中在以下组件：

### 可单元测试的组件
1. **WatermarkManager** - 水印文本构建逻辑
2. **Models** - 数据模型的创建和状态转换
3. **PermissionHelper** - 权限列表生成逻辑

### 需要 Android Instrumented Test 的组件
1. **LocationRepository** - 依赖 FusedLocationProviderClient
2. **PhotoRepository** - 依赖 MediaStore / ContentResolver
3. **CameraViewModel** - 依赖 CameraX + Repository
4. **UI Screens** - Compose UI 测试

## 运行单元测试

### 1. 执行所有本地单元测试
```bash
./gradlew testDebugUnitTest
```

### 2. 执行 Instrumented 测试（需要设备/模拟器）
```bash
./gradlew connectedDebugAndroidTest
```

### 3. 查看测试报告
- **本地测试报告**: `app/build/reports/tests/testDebugUnitTest/index.html`
- **Instrumented 测试报告**: `app/build/reports/androidTests/connected/index.html`

## 手动验证清单

由于相机应用高度依赖硬件，以下功能需要在真机上手动验证：

### 相机功能
- [ ] 应用启动后正确请求相机权限
- [ ] 相机预览画面流畅显示
- [ ] 点击拍照按钮成功拍照
- [ ] 拍照后跳转到预览页面

### 水印功能
- [ ] 水印预览层正确显示在相机画面上
- [ ] 水印包含时间戳
- [ ] 水印包含 GPS 位置信息（授权后）
- [ ] 水印包含自定义文字（设置后）
- [ ] 位置权限拒绝时显示 "位置未知"

### 存储功能
- [ ] 照片成功保存到系统相册
- [ ] 保存的照片文件名以 "WM_" 开头
- [ ] 保存成功后显示 Toast 提示

### 相册功能
- [ ] 相册页面正确显示已拍摄的照片
- [ ] 照片按时间降序排列
- [ ] 点击照片可查看大图
- [ ] 无照片时显示空状态提示

### 设置功能
- [ ] 可输入自定义水印文字
- [ ] 文字限制 50 个字符
- [ ] 保存后返回相机页面
- [ ] 下次拍照使用新的自定义文字

### 权限处理
- [ ] 首次启动请求所有必要权限
- [ ] 相机权限拒绝时显示提示页面
- [ ] 位置权限拒绝时仍可拍照（水印显示 "位置未知"）
