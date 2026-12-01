# Sonixa v2.4.0 🎵

Sonixa is a high-resolution, offline-first Android music player built with **Jetpack Compose**, **Material 3**, and modern Android architecture. Designed with a gorgeous Apple-style Liquid Glass UI, Sonixa delivers audiophile-grade local playback with rich customization, real-time audio effects, ReplayGain loudness normalization, and total privacy.

---

## ✨ Key Features (v2.4.0)

### 🎧 Audiophile Playback & ReplayGain
- **High-Resolution Support**: Flawless playback of FLAC, ALAC `.m4a`, MP3, WAV, AAC, and high-bitrate audio files with 24-bit / 96 kHz sample rate reporting.
- **ReplayGain & Loudness Normalization**: Automatic gain compensation parsing `REPLAYGAIN_TRACK_GAIN` and `REPLAYGAIN_ALBUM_GAIN` tags to maintain consistent listening volume across shuffled libraries.
- **5-Band Equalizer & DSP**: Custom 5-band frequency slider control with preset chips (*Flat*, *Rock*, *Pop*, *Jazz*, *Bass*), adjustable bass boost, and virtualizer.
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
- **Local Privacy First**: 100% offline playback. No cloud tracking or external telemetry.

### 🎨 Apple-Style Liquid Glass UI & Material 3
- **Liquid Glassmorphism**: Configurable levels (1 to 5) featuring specular light refractions, multi-stop translucent gradients, and sharp text rendering.
- **OLED Pure Black & 120Hz Mode**: Pitch-black backgrounds (`#000000`) for OLED power savings, plus forced 120Hz high refresh rate display optimization.
- **Dynamic Material 3 System**: Toggleable Material 3 compliance supporting native Cards, Surfaces, NavigationBar, Switches, and Checkboxes.

### 🛡️ Production Performance & Reliability
- **Paging 3 Integration**: Room database `PagingSource` (`getPagedSongs`) for high-performance lazy loading across massive 10,000+ track libraries.
- **Memory Optimized**: Coil image downsampling (`Precision.INEXACT`) preventing OOM memory spikes during rapid list scrolling.
- **Local Crash Logger**: Captures uncaught exceptions locally (`Sonixa_Debug_Log.txt`) with automatic restart recovery notifications.

---

## 🏛️ Architecture & Tech Stack

- **UI**: Jetpack Compose, Material 3, Custom Canvas Art (`WaveformIcon`, `LyricsIcon`), Liquid Glassmorphism.
- **Architecture**: MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF).
- **Dependency Injection**: Dagger Hilt.
- **Concurrency**: Kotlin Coroutines & `StateFlow`.
- **Local Storage**: Room Database (`PagingSource`) & Jetpack DataStore preferences.
- **Media Engine**: AndroidX Media3 ExoPlayer & `MediaSessionService`.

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

## ☕ Support Me

If you enjoy using Sonixa and want to support its continued development, bug fixes, and high-resolution audiophile features, consider buying me a coffee:

[☕ Buy Me a Coffee](https://buymeacoffee.com/pixelpushers7)

---

## 📄 License

This project is licensed under the MIT License.
