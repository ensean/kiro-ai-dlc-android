# 构建指令

## 前置条件
- **构建工具**: Android Studio Ladybug (2024.2+) 或 Gradle 8.9+ CLI
- **JDK**: JDK 17
- **Android SDK**: API 35 (compileSdk), API 26 (minSdk)
- **系统要求**: macOS / Linux / Windows, 8GB+ RAM

## 构建步骤

### 1. 安装 Gradle Wrapper
项目未包含 Gradle Wrapper，需先生成：
```bash
# 在项目根目录执行（需要本地已安装 Gradle 8.9+）
gradle wrapper --gradle-version 8.9
```

或者直接用 Android Studio 打开项目，IDE 会自动处理 Wrapper。

### 2. 同步依赖
```bash
./gradlew dependencies
```

### 3. 编译项目
```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建
./gradlew assembleRelease
```

### 4. 验证构建成功
- **预期输出**: `BUILD SUCCESSFUL`
- **构建产物**: `app/build/outputs/apk/debug/app-debug.apk`
- **常见警告**: Compose 编译器版本警告可忽略

## 安装到设备

### 模拟器
```bash
# 创建模拟器（需要 Android SDK 命令行工具）
# 推荐: Pixel 6, API 33, Google Play
./gradlew installDebug
```

### 真机
```bash
# 确保 USB 调试已开启
adb devices  # 确认设备已连接
./gradlew installDebug
```

## 故障排除

### 依赖下载失败
- **原因**: 网络问题或仓库不可达
- **解决**: 检查网络，或在 `settings.gradle.kts` 中添加镜像仓库

### 编译错误: Unresolved reference
- **原因**: 依赖版本不兼容
- **解决**: 执行 `./gradlew clean` 后重新构建

### Hilt 编译错误
- **原因**: KSP 处理器未正确配置
- **解决**: 确认 `app/build.gradle.kts` 中 `ksp` 插件和 `hilt-compiler` 依赖正确
