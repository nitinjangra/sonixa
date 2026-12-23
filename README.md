# Sonixa – Open Source Android Music Player | Offline Hi-Fi Audio 🎵

<p align="center">
  <img src="app/src/main/res/drawable/app_logo.png" width="120" height="120" alt="Sonixa Music Player Logo"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-v2.9.0-brightgreen.svg?style=flat-square" alt="Version"/>
  <img src="https://img.shields.io/badge/platform-Android-blue.svg?style=flat-square" alt="Platform"/>
  <img src="https://img.shields.io/badge/minSdk-26%20%28Android%208.0%2B%29-orange.svg?style=flat-square" alt="Min SDK"/>
  <img src="https://img.shields.io/badge/Compose-Material%203-purple.svg?style=flat-square" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square" alt="License"/>
</p>

<p align="center">
  <b>Sonixa</b> is a modern, <b>open-source Android music player</b> built with <b>Kotlin</b> and <b>Jetpack Compose</b>. Designed as a privacy-focused, offline music player for Android, Sonixa delivers high-resolution Hi-Fi audio playback for local FLAC, ALAC, MP3, WAV, and AAC audio files. Featuring a customizable 5-band equalizer, real-time DSP audio effects, synchronized LRC lyrics, playlists, and a beautiful Material 3 Liquid Glass UI.
</p>

<p align="center">
  <a href="https://github.com/nitinjangra/sonixa/releases"><b>📥 Download Latest Release</b></a> • 
  <a href="https://github.com/nitinjangra/sonixa"><b>⭐ GitHub Repository</b></a> • 
  <a href="#-getting-started"><b>🚀 Getting Started</b></a>
</p>

---

## 📑 Table of Contents

- [✨ Key Features](#-key-features-v280)
- [🎵 Supported Audio Formats](#-supported-audio-formats)
- [🎛️ Audio Quality & Equalizer Capabilities](#️-audio-quality--equalizer-capabilities)
- [📱 Screenshots & UI Previews](#-screenshots--ui-previews)
- [🏛️ Architecture & Tech Stack](#️-architecture--tech-stack)
- [📦 Project Structure](#-project-structure)
- [🏷️ GitHub Topics & Keywords](#️-github-topics--keywords)
- [🚀 Getting Started](#-getting-started)
- [🧪 Testing](#-testing)
- [🤝 Contributing](#-contributing)
- [☕ Support Me](#-support-me)
- [📄 License](#-license)

---

## ✨ Key Features (v2.9.0)

### 🎧 Hi-Fi & FLAC Music Player for Android
- **High-Resolution FLAC & Lossless Audio**: Flawless playback for local FLAC, ALAC `.m4a`, MP3, WAV, AAC, and high-bitrate audio files with 24-bit / 96 kHz sample rate reporting.
- **Android Music Player with 5-Band Equalizer & DSP**: Customizable 5-band frequency equalizer slider control with presets (*Flat*, *Rock*, *Pop*, *Jazz*, *Bass*), adjustable bass boost, and audio virtualizer.
- **ReplayGain & Loudness Normalization**: Automatic gain compensation parsing `REPLAYGAIN_TRACK_GAIN` and `REPLAYGAIN_ALBUM_GAIN` tags to maintain consistent listening volume across shuffled libraries.
- **5-Band Graphic Equalizer & DSP**: Custom 5-band gain slider controls with preset chips (*Flat*, *Rock*, *Pop*, *Jazz*, *Bass*), adjustable bass boost, and virtualizer (reading device-provided center frequency bands, with fallback examples such as 60 Hz, 230 Hz, 910 Hz, 3.6 kHz, and 14 kHz).
- **Real-Time Audio Visualizer**: Dynamic waveform spectrum visualizer (`WaveformIcon`) reflecting active audio playback.
- **Background Playback & Resume Protection**: Resilient foreground `MediaSessionService` with Bluetooth / audio device auto-resume conflict protection.

### 📜 Dual-Line Synced Lyrics & Cover Integration
- **Synced & Plain Lyrics**: Support for `.lrc` timestamped lyrics and plain text formats.
- **Dual-Line Sub-Lines**: Support for primary lyrics alongside romanized or translated sub-lines (e.g., Japanese/Korean/Spanish lyrics).
- **Cover Art / Lyrics Toggle**: Switch between album cover artwork and live scrolling synchronized lyrics directly in the Now Playing thumbnail area.
- **Tap-to-Seek & Editing**: Tap any lyric line to instantly jump playback to that timestamp, or use the built-in editor to add/paste lyrics.

### 🔒 Privacy-Focused Local Offline Music Player
- **100% Offline Local Playback**: Complete privacy with zero internet tracking, cloud telemetry, or external analytics.
- **Custom Thumbnails & Playlists**: Dedicated management for custom playlists, thumb-directional floating creation buttons, Favorites, Recently Played, and Most Played tracks.
- **Smart Local Library Scanner & M3U Import**: MediaStore audio scanner with hidden folder exclusion, duration filters, and automatic `.m3u` / `.m3u8` playlist file importing.
- **Duplicate Files Scanner & Diagnostics**: Built-in duplicate track finder and batch cleaner in Settings, plus tagged issue music file report export.

### 🎨 Jetpack Compose & Material 3 Liquid Glass UI
- **Jetpack Compose Music Player**: Native Android UI built with modern Jetpack Compose, Material 3, and smooth 120Hz high refresh rate display optimization.
- **Liquid Glassmorphism**: Configurable levels (1 to 5) featuring specular light refractions, multi-stop translucent gradients, and sharp text rendering.
- **OLED Pure Black Mode**: Pitch-black backgrounds (`#000000`) for OLED power savings and battery efficiency.

### 🛡️ Production Performance & Reliability
- **Paging 3 Ready**: Room database `PagingSource` (`getPagedSongs`) architecture prepared for high-performance lazy loading across massive 10,000+ track libraries.
- **Memory Optimized**: Coil image downsampling (`Precision.INEXACT`) preventing OOM memory spikes during rapid list scrolling.
- **Local Crash Logger**: Captures uncaught exceptions locally (`Sonexa_Debug_Log.txt`) with automatic restart recovery notifications.

---

## 🎵 Supported Audio Formats

| Format | Extension | Bitrate / Bit-Depth | Hardware Acceleration |
| :--- | :--- | :--- | :--- |
| **FLAC** | `.flac` | Up to 24-bit / 192 kHz | Native Lossless Decoding |
| **ALAC** | `.m4a` | Up to 24-bit / 96 kHz | Mp4Extractor Edit-List Workaround |
| **MP3** | `.mp3` | 32 kbps – 320 kbps (VBR/CBR) | Constant & Index Seeking |
| **WAV** | `.wav` | 16-bit / 24-bit PCM | Uncompressed PCM |
| **AAC / M4A** | `.m4a`, `.aac` | Up to 320 kbps | Native AAC-LC / HE-AAC |
| **OGG Vorbis** | `.ogg` | Up to 500 kbps | Native Ogg Decoding |

---

## 🎛️ Audio Quality & Equalizer Capabilities

- **5-Band Graphic Equalizer Gain Controls**: Per-band gain sliders (device-dependent center frequencies; typical fallback examples shown below):
  - `60 Hz` (Sub-bass)
  - `230 Hz` (Bass & warm fundamentals)
  - `910 Hz` (Midrange clarity)
  - `3.6 kHz` (Presence & vocals)
  - `14 kHz` (Treble & air)
- **A/B Comparison Toggle**: Instant non-destructive comparison between flat bypass and custom DSP profiles.
- **Acoustic Effects**: Adjustable Bass Boost (0–100%) and Spatial Audio Virtualizer (0–100%).
- **Loudness Normalization**: ReplayGain track and album gain metadata compensation with soft-knee anti-clipping limiter.

---

## 📱 Screenshots & UI Previews

*(Place screenshots of Library, Now Playing, Equalizer, and Lyrics screens here)*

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
└──────────────────────────┬─────────────────────────────┘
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

## 🏷️ GitHub Topics & Keywords

To maximize discoverability, add these topics in your GitHub repository settings (*About -> Topics*):

`android-music-player` • `music-player` • `offline-music-player` • `open-source` • `kotlin` • `jetpack-compose` • `material3` • `flac-player` • `hi-res-audio` • `android-audio-player`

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
