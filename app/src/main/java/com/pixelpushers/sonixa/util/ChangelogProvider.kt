package com.pixelpushers.sonixa.util

data class FeatureCategory(
    val title: String,
    val items: List<String>
)

data class VersionReleaseNotes(
    val versionCode: Int,
    val versionName: String,
    val releaseDate: String,
    val highlightBadges: List<String>,
    val categories: List<FeatureCategory>
)

object ChangelogProvider {

    val history: List<VersionReleaseNotes> = listOf(
        VersionReleaseNotes(
            versionCode = 9,
            versionName = "2.7.0",
            releaseDate = "2026-12-07",
            highlightBadges = listOf("Android Auto", "Paging 3", "Auto Backup", "Update Frequency", "Slider Previews", "Revolving CD"),
            categories = listOf(
                FeatureCategory(
                    title = "🚗 Android Auto & Performance",
                    items = listOf(
                        "Full Android Auto support via Media3 MediaLibraryService and MediaLibrarySession with automotive media browse tree.",
                        "Paging 3 UI integration (LazyPagingItems) for bounded memory usage on the paged song list across massive libraries (50,000+ tracks)."
                    )
                ),
                FeatureCategory(
                    title = "📦 Backup & Auto-Updates",
                    items = listOf(
                        "Automatic scheduled backup manager running on startup and periodically in the background, featuring configurable frequency (Daily, Weekly, Monthly) and content filters.",
                        "Configurable update check frequency (Daily, Weekly, Monthly, Manual Only) running on startup and periodically in the background with notification support."
                    )
                ),
                FeatureCategory(
                    title = "🎛️ Audiophile UI & DSP Polish",
                    items = listOf(
                        "Live Canvas visual previews for all slider styles in the selection sheet and settings row.",
                        "Revolving CD / Vinyl record disk thumbnail in the Now Playing mini player pill with center spindle hole.",
                        "Configurable gapless transition duration slider (2 to 10 seconds)."
                    )
                )
            )
        ),
        VersionReleaseNotes(
            versionCode = 8,
            versionName = "2.6.0",
            releaseDate = "2026-12-07",
            highlightBadges = listOf("Slider Styles", "Diagnostics", "Dynamic Island Art", "Queue Isolation"),
            categories = listOf(
                FeatureCategory(
                    title = "🎛️ Slider & Scrubber Customization",
                    items = listOf(
                        "Choose between 4 distinct progress scrubber styles: Waveform Bars, Modern Pulse Line, Neon Capsule Pill, and Classic Material Line.",
                        "Configurable vertical volume gestures toggle on the Now Playing screen."
                    )
                ),
                FeatureCategory(
                    title = "🛠️ Diagnostics & Playback Telemetry",
                    items = listOf(
                        "In-app Log Diagnostic Analyzer inspecting local debug logs for crashes, file health, and decoder issues.",
                        "Robust playback telemetry and 16-bit PCM AudioSink fallback ensuring silent MP3/M4A playback resolution."
                    )
                ),
                FeatureCategory(
                    title = "🎨 UI Polish & Ergonomics",
                    items = listOf(
                        "Configurable Home Pill label hiding toggle with adaptive icon sizing and long-press tooltips.",
                        "Queue isolation separating future 'Up Next' tracks from 'Previously Played' history with removal and clearing actions."
                    )
                )
            )
        ),
        VersionReleaseNotes(
            versionCode = 7,
            versionName = "2.5.0",
            releaseDate = "2026-12-06",
            highlightBadges = listOf("Feedback & Support", "Mini Player Gestures", "Bitmap Safety"),
            categories = listOf(
                FeatureCategory(
                    title = "💬 Feedback & Support",
                    items = listOf(
                        "Built-in support section with quick GitHub repo starring, Buy Me a Coffee link, and Send Feedback action.",
                        "Pre-filled device info, app version, and Android version diagnostics for bug reports."
                    )
                ),
                FeatureCategory(
                    title = "🎛️ Gestures & Controls",
                    items = listOf(
                        "Mini player horizontal swipe gestures for track skipping.",
                        "Skip-previous control button and animated favorite heart scaling with ripple effect."
                    )
                ),
                FeatureCategory(
                    title = "🛡️ Stability & Reliability",
                    items = listOf(
                        "Guaranteed bitmap recycling via try-finally blocks in thumbnail storage copy utilities.",
                        "Structured concurrency refactoring for Now Playing animations."
                    )
                )
            )
        ),
        VersionReleaseNotes(
            versionCode = 6,
            versionName = "2.4.0",
            releaseDate = "2026-04-02",
            highlightBadges = listOf("ReplayGain", "Dual-Line Lyrics", "Custom Thumbnails", "Paging 3"),
            categories = listOf(
                FeatureCategory(
                    title = "🎧 Audiophile Playback",
                    items = listOf(
                        "Automatic ReplayGain track and album loudness normalization.",
                        "Direct 24-bit / 96 kHz bit-depth reporting and direct output."
                    )
                ),
                FeatureCategory(
                    title = "📜 Lyrics & Visuals",
                    items = listOf(
                        "Dual-line synced lyrics supporting primary language + romanized/translated sub-lines.",
                        "Custom local image thumbnails for individual songs, albums, and artists."
                    )
                ),
                FeatureCategory(
                    title = "⚡ Performance & Reliability",
                    items = listOf(
                        "Room database Paging 3 (PagingSource) architecture for 10,000+ track libraries.",
                        "Coil memory-optimized downsampling preventing memory spikes."
                    )
                ),
                FeatureCategory(
                    title = "🎨 UI & Setup Wizard",
                    items = listOf(
                        "Streamlined first-run setup wizard with Material 3 progress indicators and zero UI shakiness.",
                        "Reordered library section pills (Songs → Artists → Albums → Folders) with smooth spring animations."
                    )
                )
            )
        ),
        VersionReleaseNotes(
            versionCode = 5,
            versionName = "2.3.0",
            releaseDate = "2026-04-01",
            highlightBadges = listOf("M3U Import", "Duplicate Scanner", "Auto Theme"),
            categories = listOf(
                FeatureCategory(
                    title = "📁 Library & Scanning",
                    items = listOf(
                        "M3U and M3U8 playlist file auto-import during library scans.",
                        "In-app duplicate files scanner and batch cleaner in Settings."
                    )
                ),
                FeatureCategory(
                    title = "🎨 Themes & Customization",
                    items = listOf(
                        "Time-based Day & Night Auto Theme switching.",
                        "Configurable Music Library tab visibility for Albums, Artists, and Folders."
                    )
                )
            )
        ),
        VersionReleaseNotes(
            versionCode = 4,
            versionName = "2.2.0",
            releaseDate = "2026-03-31",
            highlightBadges = listOf("Search History", "Ambidextrous Mode", "Included Folders"),
            categories = listOf(
                FeatureCategory(
                    title = "🔍 Search & Ergonomics",
                    items = listOf(
                        "Persistent recent search query history with category filters.",
                        "Ambidextrous left/right-handed control orientation."
                    )
                )
            )
        )
    )

    fun getLatest(): VersionReleaseNotes = history.first()

    fun getByVersionCode(code: Int): VersionReleaseNotes? = history.find { it.versionCode == code }
}
