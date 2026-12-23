# Changelog

All notable changes to Sonixa will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v1.0.0/spec/v1.0.0).

---

## [2.9.0] - 2026-12-21

### Added
- **Pure MVI State Reducer Architecture & Multi-Module Gradle Architecture**:
  - Centralized deterministic `playerStateReducer` pattern for `NowPlayingViewModel` eliminating state race conditions.
  - Multi-module project topology splitting core data models (`:core:model`), database (`:core:database`), audio engine (`:core:audio`), and feature screens (`:feature:*`).
- **Audio Focus Governance & Transient Ducking**:
  - Full adherence to Android audio focus loss, transient ducking, phone call focus callbacks, and `ACTION_AUDIO_BECOMING_NOISY` headphone disconnect protection.
  - A/B comparison bypass edit preservation allowing custom equalizer curves to be adjusted without modifying live flat output.
- **Material 3 & Accessibility Polish**:
  - Material 3 conditional component enforcement and dynamic shape tokens across all screens when the M3 toggle is active.
  - High-visibility neon focus indicator rings for Android TV D-pad and desktop keyboard navigation.
  - Enhanced contrast ratios ($\ge 7.5:1$) and dynamic type text scaling across all compact UI views.
- **Automated Room Migration Tests & Jetpack Baseline Profiles**:
  - Automated Room schema migration test suite (`DatabaseMigrationTest`) validating v1 -> v2 -> v3 upgrades.
  - Bundled Jetpack Baseline Profiles (`baseline-prof.txt`) for instant app startup and smooth 120Hz library scrolling.

---

## [2.8.0] - 2026-12-07

### Added
- **Ambient Chromatic Bleed & Color Stop Editor**:
  - Dynamic album accent color cross-fades over 800ms to background radial backlights and card shadow spot colors, paired with an in-app Visual Color Stop Editor for bespoke Liquid Glass themes.
- **Power-Aware Rendering Engine & Library Purge**:
  - Automatically scales down 120Hz refresh rates during Android system Battery Saver mode, plus a standalone "Purge Library & Playlist" action.
- **Accessibility & Ergonomics Polish**:
  - Accessible High Contrast Text toggle ($\ge 7:1$), Universal Hand Orientation layout mirroring in Equalizer and Queue, and a redesigned Settings header with 1-tap reset-to-defaults confirmation.
- **Audiophile UX Enhancements**:
  - A/B Comparison toggle between Flat and Custom DSP profiles, Listening Statistics & Codec Breakdown card, "Recently Added" auto playlist, and global Glassmorphic OSD feedback pills.

---

## [2.7.0] - 2026-12-07

### Added
- **Android Auto Support**:
  - Full Android Auto support via Media3 `MediaLibraryService` and `MediaLibrarySession` with automotive media browse tree.
- **Paging 3 UI Performance**:
  - Room `PagingSource` (`getPagedSongs`) wired with `LazyPagingItems` (`SongsListPaging`) for constant $O(1)$ memory usage across massive libraries (50,000+ tracks).
- **Automatic Scheduled Backup**:
  - Background backup manager with configurable frequency (Daily, Weekly, Monthly) and selective content filters (Playlists, Settings, Pinned items).
- **Configurable Update Check Frequency & Notifications**:
  - Automatic background update checks with frequency settings (Daily, Weekly, Monthly, Manual Only) and notification support.
- **Visual Slider Style Previews & Revolving CD Thumbnail**:
  - Live Canvas previews for all slider styles in selection sheets and settings rows, and revolving CD / Vinyl record disk thumbnail in the Now Playing mini player pill.
- **Configurable Gapless Duration Slider & RTL Localization**:
  - Material 3 discrete slider (2 to 10 seconds) for gapless transition overlap, plus multi-language scaling and RTL mirroring support.

---

## [2.6.0] - 2026-12-07

### Added
- **Customizable Slider & Scrubber Styles**:
  - Choose between 4 distinct progress scrubber styles: *Waveform Bars*, *Modern Pulse Line*, *Neon Capsule Pill*, and *Classic Material Line*.
- **Local Log Issue Diagnostic Analyzer**:
  - In-app diagnostic tool that inspects debug logs (`Sonixa_Debug_Log.txt`), detects crashes or decoder issues, and recommends user actions or developer share reports.
- **Configurable Home Pill Label & Icon-Only Tooltips**:
  - Option to hide text labels on home section pills and bottom navigation tabs (`GlassNavigationBar`), featuring adaptive icon sizing and long-press tooltips with section toasts.
- **Vertical Volume Gesture Toggle**:
  - Option to enable or disable vertical swipe gestures on the Now Playing screen for adjusting system media volume.
- **Advanced Queue Isolation**:
  - Separated "Up Next" future tracks from "Previously Played" history, with item removal and queue clearing actions.
- **Dynamic Island & System Thumbnail Reflection**:
  - Passed custom and default thumbnails to system media controls and OnePlus/Oppo (ColorOS/OxygenOS) Dynamic Island via Media3 `MediaMetadata`.
- **Silent MP3/M4A Playback Resolution & Robust Telemetry**:
  - Added 16-bit PCM AudioSink fallback (`setEnableFloatOutput(false)`) and direct local file streaming to resolve silent MP3/M4A playback, paired with detailed `LocalLogger` playback telemetry.
- **Ergonomics & Safety Enhancements**:
  - Restored setup wizard "I'll do it later" button with top-anchored layout stability, and implemented a double-back-to-exit guard toast prompt.

---

## [2.5.0] - 2026-12-06

### Added
- **Feedback & Support Integration**:
  - Built-in support section with quick GitHub repo starring, Buy Me a Coffee support, and Send Feedback action pre-filling device info and app diagnostics.
- **Advanced Mini Player Controls & Gestures**:
  - Horizontal swipe gestures for track skipping, skip-previous track button, and animated favorite heart scaling with ripple effect.
- **Robust Resource Management & Concurrency**:
  - Guaranteed bitmap recycling via `try-finally` in thumbnail storage copy utilities, and structured concurrency refactoring for Now Playing animations.

---

## [2.4.0] - 2026-04-02

### Added
- **ReplayGain & Loudness Normalization**:
  - Automatic gain compensation parsing `REPLAYGAIN_TRACK_GAIN` and `REPLAYGAIN_ALBUM_GAIN` tags from FLAC/MP3 metadata to maintain consistent volume across shuffled playlists.
- **Dual-Line Synced Lyrics**:
  - Enhanced `.lrc` parser supporting primary lyrics alongside romanized or translated sub-lines.
- **Custom Image Thumbnails**:
  - Local custom image pickers with temporary file publishing and unique timestamped keying for song, album, and artist thumbnails.
- **Paging 3 Room Integration**:
  - Room database `PagingSource` (`getPagedSongs`) architecture prepared for high-performance lazy loading across massive 10,000+ track libraries.
- **Coil Image Memory Optimization**:
  - Optimized Coil image requests (`Precision.INEXACT`) with downsampling to prevent OOM memory spikes during rapid list scrolling.
- **Setup Wizard Enhancements**:
  - Streamlined first-run setup wizard with Material 3 linear progress indicators, fixed-height step containers, and removal of redundant skip actions.
- **View Transitions & Glass Pill Semantics**:
  - Refined transition easing (`FastOutSlowInEasing`), real-time touch-tracking scale on Now Playing swipe-down, `AnimatedContent` detail overlays, and selectable semantics (`Role.Tab`) in `GlassNavigationBar`.

---

## [2.3.0] - 2026-04-01

### Added
- **M3U / M3U8 Playlist Auto-Import**:
  - Automatic ingestion of `.m3u` and `.m3u8` playlist files during music library scans with recursive directory walking and path matching.
- **Duplicate Files Scanner**:
  - In-app duplicate track detector in Settings to review and clean up duplicate tracks across the library.
- **Music Library View Settings**:
  - Dedicated settings sub-screen to customize visibility for Albums, Artists, and Folders tabs in the main Music Library screen.
- **Day & Night Auto Theme**:
  - Time-based automatic theme switching (Light Theme during day, Dark Theme when night starts).
- **Volume Normalization**:
  - Loudness and ReplayGain normalization toggle in Audio & Quality settings.
- **Apple-Style Liquid Glass UI**:
  - Refined multi-stop translucency gradients, specular light reflections, and configurable glassmorphic levels (1 to 5).
- **Material 3 Component Delegation**:
  - Dynamic runtime delegation to native M3 `ElevatedCard`, `NavigationBar`, `Surface`, and `Checkbox` when Material Design is enabled.
- **Mini Player Gesture Controls & Progress Strip**:
  - Configurable swipe-to-skip gestures and a live playback progress bar strip on the mini player pill.

---

## [2.2.0] - 2026-03-31

### Added
- **Customizable Thumbnail Styles & Placeholders**:
  - User-selectable song, album, and artist thumbnail styles and fallback art placeholders backed by DataStore persistence.
- **Recent Search History & Filtering**:
  - Persistent recent search query history (up to 15 items) with quick re-query, individual dismissal, and category filter chips (`All`, `Songs`, `Artists`, `Albums`).
- **Ambidextrous Hand Orientation**:
  - Configurable left- or right-handed control placement mirroring floating action buttons (FABs), search triggers, and scan buttons.
- **Included Folders Management & Folder Picker Fixes**:
  - Included scan folders management sheet (`IncludedFoldersSheet`) allowing users to view, manage, and remove custom included scan directories.
  - Robust Storage Access Framework tree URI persistence and URL-encoded path normalization (`%3A`).
- **Fullscreen Glassmorphic Congratulation Banner & Theme Enhancements**:
  - Celebratory 2-second initial scan completion modal covering the full screen with dynamic glass blur adaptation (`glassmorphicLevel`).
  - Prioritized custom and random vector theme accent color application bypassing Material You dynamic color override constraints.
- **UI Polish & Material Design Integration**:
  - Extended Material 3 expressively rounded card shapes across dialogs (`FileInfoDialog`) and sheets.

---

## [2.1.0] - 2026-03-31

### Added
- **Interactive UI Animations**:
  - Interactive Play/Pause button on Now Playing screen featuring spring-based press scaling, elevation glow, and smooth scale-fade icon morphing.
  - Animated SONIXA logo on the startup splash screen with breathing scale animation and system dark/light theme adaptation.
- **Folder Selection & File Picker (SAF)**:
  - Custom directory picking via Storage Access Framework (`Intent.ACTION_OPEN_DOCUMENT_TREE`) on first run and in Settings.
  - Human-readable folder name and path formatting (`formatFolderNameAndPath`) for the Folders tab.
- **Scanner & Rescan Optimizations**:
  - Silent scanner cancellation returning cleanly to the Music Library page without error popups.
  - Silent error recovery logging.
- **Small Screen & Touch UX Enhancements**:
  - Horizontal scrolling without scrollbars for folder labels and equalizer presets on small screen devices.
  - Clean unnumbered audiophile fun fact notification titles.
  - Official app renaming to **Sonixa** with package update to `com.pixelpushers.sonixa`.

## [2.0.0] - 2026-03-31

### Added
- **Real Audio Streaming Engine**:
  - Connected `NowPlayingViewModel` to Media3 ExoPlayer via `MusicPlayerManager` for real audiophile audio output.
- **Apple Music-Style UI & Transitions**:
  - Fluid Apple Music-style scale-fade and slide-fade transitions on the mini player pill (`MiniPlayerPill`).
  - Custom SONIXA launcher icon with dark mode and Android 13+ Material You monochrome themed icon support.
  - Enhanced glassmorphism design with multi-stop translucency gradients and specular reflection highlights (`GlassPill`).
- **Advanced Audio Effects & Visualizer**:
  - Real-time audio frequency spectrum visualizer canvas (`VisualizerSpectrumCanvas`) on the Equalizer screen.
  - Animated waveform icon (`WaveformIcon`) with active audio playback pulsing.
  - Advanced Repeat modes supporting **Off**, **Loop (Repeat All)**, and **Repeat 1** (`RepeatOne`) with dynamic icon states.
- **Gestures & Navigation UX**:
  - Swipe-down gesture minimization on the Now Playing screen.
  - Full support for hardware back buttons and gesture navigation across all overlays and sub-screens with `BackHandler`.
  - Edge-to-edge system gesture bar padding (`navigationBarsPadding()`).
- **Interactive Controls & Haptics**:
  - Configurable haptic feedback / vibration support on playback controls with a dedicated settings toggle.
- **Reactive Playlists & Smart Library**:
  - Real-time reactive custom playlist song count synchronization.
  - Optimized app startup scanning (scans automatically only on first launch/permission grant).
- **Architecture & Reliability**:
  - Repository pattern architectural refactoring using Dagger Hilt `@Binds` for Song, Playlist, and Lyrics repositories.
  - Local crash logging (`LocalLogger`) and automatic restart recovery notifications.
  - Exponentially increasing intervals ($1, 2, 4, 8, 16, 32 \dots$ hours) for audiophile fun facts based on lifetime app usage.

## [1.0.0] - 2026-03-31

### Added
- **Core Playback Engine**:
  - High-resolution offline local music playback (FLAC, MP3, WAV).
  - Resilient foreground `MediaSessionService` (`mediaPlayback` type) ensuring uninterrupted background playback and persistent lockscreen controls via Media3.
- **Modern Jetpack Compose UI & Material 3**:
  - Gorgeous dark theme design with mint green primary accent color.
  - Glassmorphic floating navigation bars and mini player pills (`GlassPill`).
  - Animated startup splash screen featuring expanding concentric rings and bouncing equalizer bars.
- **Synced Lyrics & Cover Art Integration**:
  - Live synchronized `.lrc` and plain text lyrics with automatic active line highlighting and smooth auto-scrolling.
  - Tap-to-seek support directly from lyric lines.
  - Option to replace the album art cover with live scrolling lyrics on the Now Playing screen.
- **Audio Effects & Equalizer**:
  - 5-band frequency equalizer with vertical sliders and preset pill chips (*Flat*, *Rock*, *Pop*, *Jazz*, *Bass*).
  - Adjustable Bass Boost and Virtualizer effects with live percentage indicators.
- **Production Reliability & Privacy**:
  - 100% offline-first privacy architecture with zero network tracking or cloud telemetry.
  - Local crash logging (`LocalLogger`) capturing unhandled exceptions and stacktraces to `[FilesDir]/Sonixa_Debug_Log.txt`.
  - Automatic crash-on-restart recovery notifications.
- **Testing & Tooling**:
  - Comprehensive unit test suite for LRC parsing and playlist flows covering both positive and negative test scenarios.
  - Production release configuration with R8 code shrinking, resource shrinking, and custom ProGuard keep rules.
