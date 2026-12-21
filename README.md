# Sonixa 🎵

<p align="center">
  <img src="app/src/main/res/drawable/app_logo.png" width="120" height="120" alt="Sonixa Logo"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-v2.8.0-brightgreen.svg?style=flat-square" alt="Version"/>
  <img src="https://img.shields.io/badge/platform-Android-blue.svg?style=flat-square" alt="Platform"/>
  <img src="https://img.shields.io/badge/minSdk-26%20%28Android%208.0%2B%29-orange.svg?style=flat-square" alt="Min SDK"/>
  <img src="https://img.shields.io/badge/Compose-Material%203-purple.svg?style=flat-square" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square" alt="License"/>
</p>

<p align="center">
  <b>Sonixa</b> is a high-resolution, offline-first Android music player built with <b>Jetpack Compose</b>, <b>Material 3</b>, and modern Android architecture. Designed with a gorgeous Apple-style Liquid Glass UI, Sonixa delivers audiophile-grade local playback with rich customization, real-time audio effects, ReplayGain loudness normalization, and total privacy.
</p>

---

## 📑 Table of Contents

- [✨ Key Features](#-key-features-v280)
- [🏛️ Architecture & Tech Stack](#️-architecture--tech-stack)
- [📦 Project Structure](#-project-structure)
- [🚀 Getting Started](#-getting-started)
- [🧪 Testing](#-testing)
- [🤝 Contributing](#-contributing)
- [☕ Support Me](#-support-me)
- [📄 License](#-license)

---

## ✨ Key Features (v2.8.0)

### 🎧 Audiophile Playback & ReplayGain
- **High-Resolution Support**: Flawless playback of FLAC, ALAC `.m4a`, MP3, WAV, AAC, and high-bitrate audio files with 24-bit / 96 kHz sample rate reporting.
- **ReplayGain & Loudness Normalization**: Automatic gain compensation parsing `REPLAYGAIN_TRACK_GAIN` and `REPLAYGAIN_ALBUM_GAIN` tags to maintain consistent listening volume across shuffled libraries.
- **5-Band Graphic Equalizer & DSP**: Custom 5-band gain slider controls with preset chips (*Flat*, *Rock*, *Pop*, *Jazz*, *Bass*), adjustable bass boost, and virtualizer (reading device-provided center frequency bands, with fallback examples such as 60 Hz, 230 Hz, 910 Hz, 3.6 kHz, and 14 kHz).
- **Real-Time Audio Visualizer**: Dynamic waveform spectrum visualizer (`WaveformIcon`) reflecting active audio playback.
- **Background Playback & Resume Protection**: Resilient foreground `MediaSessionService` with Bluetooth / audio device auto-resume conflict protection.

### 📜 Dual-Line Synced Lyrics & Cover Integration
- **Synced & Plain Lyrics**: Support for `.lrc` timestamped lyrics and plain text formats.
- **Dual-Line Sub-Lines**: Support for primary lyrics alongside romanized or translated sub-lines (e.g., Japanese/Korean/Spanish lyrics).
- **Cover Art / Lyrics Toggle**: Switch between album cover artwork and live scrolling synchronized lyrics directly in the Now Playing thumbnail area.
- **Tap-to-Seek & Editing**: Tap any lyric line to instantly jump playback to that timestamp, or use the built-in editor to add/paste lyrics.

### ⏱️ Smart Utilities & Organization
- **Custom Thumbnails**: Select and store custom local image thumbnails for individual songs, albums, and artists.
- **Sleep Timer**: Custom timer durations with a revolving animated hourglass indicator.
- **Playlists & Auto-Playlists**: Dedicated management for custom playlists with thumb-directional floating creation buttons, Favorites, Recently Played, and Most Played tracks.
- **Smart Library Scanner & M3U Import**: MediaStore audio scanner with hidden folder exclusion, duration filters, and automatic `.m3u` / `.m3u8` playlist file importing.
- **Duplicate Files Scanner**: Built-in duplicate track finder and batch cleaner in Settings.
- **Library Diagnostics**: Format health analysis and tagged issue music file report export (`Sonexa_tagged_music_file_date_with_time`).
- **Feedback & Support**: Dedicated support section with quick GitHub repo starring, Buy Me a Coffee link, and Send Feedback action pre-filling device info and app diagnostics.
- **Local Privacy First**: 100% offline playback. No cloud tracking or external telemetry.

### 🎛️ Gestures & Mini Player Controls
- **Swipe & Quick Controls**: Mini player supporting horizontal swipe gestures for track skipping, previous/next track buttons, and animated favorite heart scaling with ripple effect.

### 🎨 Apple-Style Liquid Glass UI & Material 3
- **Liquid Glassmorphism**: Configurable levels (1 to 5) featuring specular light refractions, multi-stop translucent gradients, and sharp text rendering.
- **OLED Pure Black & 120Hz Mode**: Pitch-black backgrounds (`#000000`) for OLED power savings, plus forced 120Hz high refresh rate display optimization.
- **Dynamic Material 3 System**: Toggleable Material 3 compliance supporting native Cards, Surfaces, NavigationBar, Switches, and Checkboxes.

### 🛡️ Production Performance & Reliability
- **Paging 3 Ready**: Room database `PagingSource` (`getPagedSongs`) architecture prepared for high-performance lazy loading across massive 10,000+ track libraries.
- **Memory Optimized**: Coil image downsampling (`Precision.INEXACT`) preventing OOM memory spikes during rapid list scrolling.
- **Local Crash Logger**: Captures uncaught exceptions locally (`Sonexa_Debug_Log.txt`) with automatic restart recovery notifications.

---

## 🏛️ Architecture & Tech Stack

Sonixa adopts a strict **Unidirectional Data Flow (UDF)** package structure (`com.pixelpushers.sonixa`):

```
┌────────────────────────────────────────────────────────┐
│                        ui/                             │
│         (Jetpack Compose Screens, ViewModels, Theme)   │
└──────────────────────────┬─────────────────────────────┘
                           │ controls / observes
                           ▼
┌────────────────────────────────────────────────────────┐
│                      service/                          │
│     (Media3 ExoPlayer, PlaybackService, AudioFx)       │
└──────────────────────────┬─────────────────────────────┘
                           │ reads / writes
                           ▼
┌────────────────────────────────────────────────────────┐
│                      data/ & util/                     │
│    (Room DB Paging, MediaStore Scanner, DataStore)     │
└────────────────────────────────────────────────────────┘
```

| Layer / Component | Technologies & Frameworks |
| :--- | :--- |
| **UI & Presentation** | Jetpack Compose, Material 3, Navigation 3, Compose Animations |
| **Media Playback** | AndroidX Media3 ExoPlayer, `MediaSessionService` |
| **Dependency Injection** | Dagger Hilt |
| **Concurrency** | Kotlin Coroutines & `StateFlow` |
| **Persistence** | Room Database (`PagingSource`), Jetpack DataStore Preferences |
| **Image Loading** | Coil (`AsyncImage` with memory-optimized downsampling) |

---

## 📦 Project Structure

```
app/src/main/java/com/pixelpushers/sonixa/
├── data/
│   ├── local/          # Room Database, DAOs (SongDao, PlaylistDao, LyricsDao), Entities
│   ├── preferences/    # Jetpack DataStore Preferences Repository
│   ├── repository/     # Notification & Repository managers
│   └── scanner/        # MediaStore Scanner & M3U Importer
├── service/            # PlaybackService, MusicPlayerManager, AudioFxController
├── ui/
│   ├── components/     # Liquid Glass Cards, Pills, Navigation Bar, Placeholders
│   ├── equalizer/      # 5-Band Equalizer & Visualizer Spectrum
│   ├── library/        # Music Library Screen, Views, and ViewModels
│   ├── lyrics/         # Synced LRC & Plain Lyrics parser and screen
│   ├── nowplaying/     # Now Playing Fullscreen Carousel & ViewModel
│   ├── permission/     # Setup Wizard & Permission screens
│   ├── playlists/      # Custom & Auto Playlists
│   ├── queue/          # Play Queue management
│   ├── search/         # Real-time search & recent queries
│   ├── settings/       # App Preferences, Diagnostics & Backup
│   ├── splash/         # Cinematic Boot Splash Screen
│   └── theme/          # Dynamic Material 3 & Liquid Glass ColorSchemes
└── util/               # ReplayGainCalculator, CacheManager, BackupManager, CoilOptimizer
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Ladybug / Jellyfish (or newer)
- **SDK**: Compile & Target SDK 37 (Min SDK 26)
- **JDK**: Java 11+

### Building the App
To build a debug APK:
```bash
./gradlew :app:assembleDebug
```

To build a production release App Bundle (`.aab`) with R8 minification:
```bash
./gradlew :app:bundleRelease
```

---

## 🧪 Testing

To execute unit tests (including test suites for parsers, scanners, cache management, and M3U import):
```bash
./gradlew testDebugUnitTest
```

---

## 🤝 Contributing

We welcome community contributions! To get started:
1. Fork the repository on GitHub.
2. Clone your fork locally and create a feature branch (`git checkout -b feat/your-feature`).
3. Follow our [Contributing Guidelines](CONTRIBUTING.md) and [Code of Conduct](CODE_OF_CONDUCT.md).
4. Run unit tests (`./gradlew testDebugUnitTest`) to ensure everything passes.
5. Push your branch and open a Pull Request targeting `main`.

---

## ☕ Support Me

If you enjoy using Sonixa and want to support its continued development, bug fixes, and high-resolution audiophile features, consider buying me a coffee:

[☕ Buy Me a Coffee](https://buymeacoffee.com/pixelpushers7)

---

## 📄 License

This project is licensed under the MIT License.
