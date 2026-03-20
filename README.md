# 水印相机 (Watermark Camera)

一个简单的 Android 水印相机应用，拍照时自动在照片上叠加时间戳、GPS 位置和自定义文字水印。

## 功能

- 📷 相机拍照（后置摄像头）
- 🏷️ 自动水印叠加（时间戳 + GPS 地址 + 自定义文字）
- 🖼️ 拍照后预览，支持保存或重拍
- 📁 相册浏览已拍摄的水印照片
- ⚙️ 自定义水印文字设置
- 💾 照片保存到系统相册

## 技术栈

- Kotlin
- Jetpack Compose + Material Design 3
- CameraX
- Hilt (依赖注入)
- Coil (图片加载)
- Google Play Services Location (GPS 定位)

## 环境要求

- Android Studio Ladybug (2024.2+) 或 Gradle 8.9+ CLI
- JDK 17
- Android SDK API 35
- 最低支持 Android 8.0 (API 26)

## 构建运行

```bash
# 生成 Gradle Wrapper（如果没有）
gradle wrapper --gradle-version 8.9

# 编译
./gradlew assembleDebug

# 安装到设备
./gradlew installDebug
```

## 项目结构

```
app/src/main/java/com/watermarkcamera/
├── MainActivity.kt              # 入口
├── WatermarkCameraApp.kt        # Hilt Application
├── navigation/NavGraph.kt       # 页面路由
├── ui/
│   ├── camera/                  # 相机预览 + 拍照
│   ├── preview/                 # 拍照预览
│   ├── gallery/                 # 相册浏览 + 大图
│   ├── settings/                # 水印文字设置
│   └── theme/                   # Material 3 主题
├── data/
│   ├── model/Models.kt          # 数据模型
│   └── repository/              # 位置 + 照片仓库
├── watermark/WatermarkManager.kt # 水印合成
├── permission/PermissionHelper.kt
└── di/AppModule.kt              # Hilt DI
```

## 权限

- `CAMERA` — 拍照（必需）
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` — GPS 水印（可选，拒绝后显示"位置未知"）
- `READ_MEDIA_IMAGES` (API 33+) / `READ_EXTERNAL_STORAGE` (API < 33) — 相册浏览



## 开发方法论：AI-DLC

本项目使用 **AI-DLC (AI-Driven Development Life Cycle)** 方法论完成，这是一种 AI 驱动的自适应软件开发工作流，通过结构化的阶段推进，在保证质量的同时让开发者始终掌控全局。

### 执行过程

整个项目经历了 AI-DLC 的两大阶段：

**🔵 INCEPTION 阶段（规划与设计）**

1. **工作区检测** — 识别为全新 Greenfield 项目
2. **需求分析** — 通过 8 个结构化问题明确核心功能、技术栈、水印内容、存储方式等需求
3. **工作流规划** — 评估项目复杂度，确定执行 4 个阶段、跳过 5 个不必要的阶段
4. **应用设计** — 定义 6 个核心组件、方法签名、服务层编排、依赖关系和 5 屏导航结构

**🟢 CONSTRUCTION 阶段（实现与测试）**

5. **功能设计** — 详细设计 5 个业务流程、7 条业务规则、4 个领域实体
6. **代码生成** — 按 7 步计划生成 22 个源文件，覆盖完整的 Android 项目
7. **构建和测试** — 生成构建指令、单元测试清单、4 个集成测试场景

### 自适应特性

AI-DLC 根据项目特征智能跳过了不必要的阶段：
- ~~用户故事~~ — 需求清晰，单用户类型
- ~~单元生成~~ — 单一应用，无需拆分
- ~~NFR 需求/设计~~ — 技术栈已在需求中确定
- ~~基础设施设计~~ — 纯客户端应用，无云基础设施

### 文档产物

完整的 AI-DLC 文档保存在 `aidlc-docs/` 目录下，包括需求文档、应用设计、功能设计、代码生成计划、构建测试指令和完整的审计日志。
