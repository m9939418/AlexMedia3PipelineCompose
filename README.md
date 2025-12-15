# Media3PipelineCompose

## 專案簡介

**Media3PipelineCompose** 是一個以 **Android Media3 Transformer** 為核心的多媒體處理示範專案，展示如何在 Android 裝置端完成 **影片抽音、壓縮、裁切與浮水印** 等常見影音處理需求，並以 **Jetpack Compose + Clean Architecture** 打造可維運、可擴充的工程級範例。

涵蓋：

* Media3 Transformer Pipeline 設計
* Flow / callbackFlow 非同步進度回報
* Clean Architecture（Domain / Data / Presentation）
* Hilt DI
* Compose UI 狀態管理
* SAF / MediaStore I/O 邊界處理

---

## Demo

|                       |
|-----------------------|
| ![](docs/demo.png) |

---

## 功能特色

### 1. 抽取音訊（MP4 → M4A）

* 移除影片畫面，只保留 AAC 音軌
* 輸出 `.m4a`
* 完成後寫入 **Downloads**

### 2. 影片壓縮（720p / Bitrate）

* 解析度固定壓至 720p
* 可自訂 video bitrate
* 輸出 `.mp4`

### 3. 影片裁切（指定時間區段）

* 依 start / end（ms）裁切片段
* 支援任意區間裁切

### 4. 浮水印（Logo / 文字）

* Logo 浮水印：

    * 依影片寬度比例（預設 20%）等比縮放
    * 支援透明度（alpha）
* 文字浮水印：

    * 使用 `TextOverlay + AbsoluteSizeSpan`
    * 支援字體大小與透明度

---

## 技術棧

* **Kotlin**
* **Jetpack Compose (Material 3)**
* **Android Media3 (Transformer / Effect / Overlay)**
* **Kotlin Flow / callbackFlow**
* **Hilt (DI)**
* **Clean Architecture**
* **SAF / MediaStore**

---

## 專案架構

```
com.alex.yang.media3pipelinecompose
├── App.kt
├── MainActivity.kt
│
├── core/
│ └── utils/
│ ├── AndroidFileResolver.kt
│ ├── DownloadsExporter.kt
│ └── FileFactory.kt
│
├── data/
│ ├── engine/
│ │ ├── Media3Engine.kt
│ │ ├── Media3EngineImpl.kt
│ │ └── util/
│ │ ├── BitmapScaler.kt
│ │ ├── VideoMetadataReader.kt
│ │ └── WatermarkEffectsFactory.kt
│ ├── model/
│ │ └── Params.kt
│ └── repository/
│ └── MediaProcessingRepositoryImpl.kt
│
├── domain/
│ ├── model/
│ │ └── MediaProgress.kt
│ ├── repository/
│ │ └── MediaProcessingRepository.kt
│ └── usecase/
│ ├── CompressUseCase.kt
│ ├── ExtractAudioUseCase.kt
│ ├── TrimUseCase.kt
│ └── WatermarkUseCase.kt
│
└── presentation/
├── HomeScreen.kt
├── HomeViewModel.kt
├── component/
│ └── ActionCard.kt
└── di/
├── AppModule.kt
└── Media3Binds.kt
```

---

## 架構設計說明

### Clean Architecture 分層原則

* **Presentation**：

    * Compose UI + ViewModel
    * 僅關心 UI State 與使用者事件

* **Domain**：

    * 不依賴 Android
    * 定義 UseCase 與 Repository Contract
    * `MediaProgress` 作為跨層溝通模型

* **Data**：

    * Media3 Engine 實作
    * 實際執行影音轉換、效果套用

* **Core Utils**：

    * I/O 與 Android Framework 邊界
    * SAF、MediaStore、File 管理

---

## Media3 Pipeline 設計重點

### callbackFlow + Transformer Listener

* Media3 的 `Transformer.Listener` 屬於 callback-based API
* 使用 `callbackFlow` 將 callback 安全轉為 `Flow<MediaProgress>`
* 支援：

    * Preparing / Running / Done / Failed
    * 任務取消（cancel）

### Overlay / Effect 架構

* `WatermarkEffectsFactory` 專責組裝 OverlayEffect
* Logo 與 Text 各自獨立 builder
* 不在 Engine 內硬編碼 UI 邏輯

---

## UI / 狀態管理

* 單一 `UiState`（StateFlow）
* 所有任務共用同一進度顯示
* `Job` + Repository cancel 雙層保護
* 適合延伸為 Queue / Parallel Pipeline

---

## 適合延伸的方向

* 多任務 Queue（依序處理多個影片）
* FFmpeg 對照實作（與 Media3 比較）
* 匯出設定（解析度、Codec、FrameRate）
* 浮水印位置（Gravity / Padding）
* Debug 匯出 Pipeline Log

---

## Author

**Alex Yang**  
Android Engineer
🌐 [github.com/m9939418](https://github.com/m9939418)
