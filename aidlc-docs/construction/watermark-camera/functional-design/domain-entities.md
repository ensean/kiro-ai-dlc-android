# 领域实体

## 实体关系图

```
WatermarkConfig ──────► WatermarkManager ──────► 合成照片 Bitmap
                              ▲
                              │
PhotoCaptureState ◄──── CameraViewModel ────► PhotoRepository
                              │                      │
                              ▼                      ▼
                       LocationState            PhotoItem
```

## 核心实体

### 1. WatermarkConfig (水印配置)
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| timestamp | String | 是 | 格式 "yyyy-MM-dd HH:mm:ss" |
| location | String? | 否 | 地址文本或经纬度，无权限时为 null |
| customText | String? | 否 | 用户自定义文字，未设置时为 null |
| textColor | Int | 是 | 默认 Color.WHITE |
| textSize | Float | 是 | 动态计算，基于照片宽度 |
| backgroundColor | Int | 是 | 默认半透明黑色 |

### 2. PhotoItem (照片项)
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| uri | Uri | 是 | MediaStore 内容 URI |
| displayName | String | 是 | 文件名 "WM_yyyyMMdd_HHmmss.jpg" |
| dateTaken | Long | 是 | 拍摄时间戳 (毫秒) |
| size | Long | 是 | 文件大小 (字节) |

### 3. PhotoCaptureState (拍照状态)
| 状态 | 说明 |
|------|------|
| Idle | 空闲，等待拍照 |
| Capturing | 正在拍照中 |
| Success(uri) | 拍照成功，携带临时文件 URI |
| Error(message) | 拍照失败，携带错误信息 |

### 4. LocationState (位置状态)
| 状态 | 说明 |
|------|------|
| Loading | 正在获取位置 |
| Success(lat, lng, address) | 获取成功，携带经纬度和地址 |
| Error(message) | 获取失败，携带错误信息 |
| Unavailable | 无位置权限 |

## 值对象

### WatermarkPosition (水印位置 - 枚举)
- BOTTOM_LEFT (固定值，当前版本仅支持左下角)

### ImageFormat (图片格式 - 枚举)
- JPEG (固定值，当前版本仅支持 JPEG)
