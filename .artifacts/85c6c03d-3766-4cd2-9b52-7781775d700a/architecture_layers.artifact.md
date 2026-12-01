# Clean Architecture & Modularization Blueprint

To enforce strict dependency boundaries, isolate domain logic, and prepare Sonixa for future scaling (cloud streaming, lyrics syndication, multi-device sync), the application adopts a strict **Clean Architecture Layered Structure** across logical module boundaries.

---

## 1. Architectural Layers & Module Breakdown

```
┌────────────────────────────────────────────────────────┐
│                        :app                            │
│           (UI Layer: Screens, ViewModels, Theme)        │
└──────────────────────────┬─────────────────────────────┘
                           │ depends on
                           ▼
┌────────────────────────────────────────────────────────┐
│                       :core:audio                      │
│     (Media3 Service, ExoPlayer, AudioFx, Visualizer)   │
└──────────────────────────┬─────────────────────────────┘
                           │ depends on
                           ▼
┌────────────────────────────────────────────────────────┐
│                       :core:data                       │
│    (Room DB, DAOs, Repositories, Scanner, Preferences) │
└──────────────────────────┬─────────────────────────────┘
                           │ depends on
                           ▼
┌────────────────────────────────────────────────────────┐
│                       :core:model                      │
│      (Pure Kotlin Domain Models, Entities, DTOs)       │
└────────────────────────────────────────────────────────┘
```

---

## 2. Package-Level Architectural Decoupling

| Layer | Package Namespace | Responsibilities | Dependencies |
| :--- | :--- | :--- | :--- |
| **Model Layer** (`:core:model`) | `com.pixelpushers.sonixa.core.model` | Pure Kotlin data classes (`SongEntity`, `PlaylistEntity`, `AppNotification`, `LyricsLine`), domain models, and serialization DTOs. | **None** (Zero Android SDK or Framework dependencies) |
| **Data Layer** (`:core:data`) | `com.pixelpushers.sonixa.core.data` | Room database (`SonixaDatabase`), DAOs (`SongDao`, `PlaylistDao`), Repositories (`SongRepository`, `PlaylistRepository`), MediaStore Scanner, and DataStore Preferences. | `:core:model`, Android Context, Room, Hilt |
| **Audio Layer** (`:core:audio`) | `com.pixelpushers.sonixa.core.audio` | `PlaybackService`, `MusicPlayerManager`, `AudioFxController`, `VisualizerController`, and audio effects pipeline. | `:core:model`, `:core:data`, Media3, Hilt |
| **Presentation / UI Layer** (`:app`) | `com.pixelpushers.sonixa.ui` | Jetpack Compose screens, ViewModels, Navigation, and Theme. | `:core:model`, `:core:data`, `:core:audio`, Compose, Material 3 |

---

## 3. Benefits of this Architecture
1. **Unidirectional Dependencies**: UI depends on Audio/Data; Data/Audio depend on Model. Model depends on nothing.
2. **Fast Incremental Builds**: Pure Kotlin model changes do not trigger Android compilation passes.
3. **Testability**: Domain models and data logic can be unit-tested in isolation without launching Android instrumented test runners.
