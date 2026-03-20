# Android 水印相机 - 需求澄清问题

请回答以下问题，帮助我更好地理解你的需求。请在每个问题的 [Answer]: 标签后填写字母选项。

## Question 1
水印相机的核心功能范围是什么？

A) 仅拍照 + 水印叠加（基础版）
B) 拍照 + 水印叠加 + 图片预览/保存
C) 拍照 + 水印叠加 + 图片预览/保存 + 相册浏览
D) 拍照 + 录像 + 水印叠加 + 图片/视频预览
E) Other (please describe after [Answer]: tag below)

[Answer]: C

## Question 2
水印内容应该包含哪些信息？

A) 仅时间戳（日期和时间）
B) 时间戳 + GPS 地理位置
C) 时间戳 + GPS 地理位置 + 自定义文字
D) 时间戳 + GPS 地理位置 + 自定义文字 + 天气信息
E) Other (please describe after [Answer]: tag below)

[Answer]: C

## Question 3
水印的显示位置和样式是否需要可自定义？

A) 固定位置（如左下角），固定样式
B) 可选择位置（四个角），固定样式
C) 可选择位置 + 可调整字体大小和颜色
D) 完全自定义（位置、字体、颜色、透明度、模板）
E) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 4
目标 Android 版本范围是什么？

A) Android 8.0 (API 26) 及以上
B) Android 10.0 (API 29) 及以上
C) Android 12.0 (API 31) 及以上
D) Android 13.0 (API 33) 及以上
E) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 5
使用什么技术栈开发？

A) Kotlin + Jetpack Compose + CameraX
B) Kotlin + XML 布局 + CameraX
C) Java + XML 布局 + Camera2 API
D) Java + XML 布局 + CameraX
E) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 6
拍摄的照片存储方式？

A) 仅保存到应用私有目录
B) 保存到系统相册（MediaStore）
C) 同时保存原图和水印图到系统相册
D) 保存到系统相册 + 可选分享到其他应用
E) Other (please describe after [Answer]: tag below)

[Answer]: B

## Question 7
是否需要前后摄像头切换功能？

A) 仅后置摄像头
B) 支持前后摄像头切换
C) Other (please describe after [Answer]: tag below)

[Answer]: A

## Question 8
UI 设计风格偏好？

A) 极简风格（类似系统相机，最少 UI 元素）
B) Material Design 3 标准风格
C) 自定义主题风格（暗色/亮色模式切换）
D) Other (please describe after [Answer]: tag below)

[Answer]: B
