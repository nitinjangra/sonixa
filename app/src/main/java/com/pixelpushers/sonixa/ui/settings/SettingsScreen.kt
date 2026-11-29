package com.pixelpushers.sonixa.ui.settings

import com.pixelpushers.sonixa.ui.components.formatFolderNameAndPath
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.pixelpushers.sonixa.ui.components.DefaultSongPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultAlbumArtPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultArtistPlaceholder
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.AlertDialog
import com.pixelpushers.sonixa.ui.components.materialPressScale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpushers.sonixa.data.preferences.AppTheme
import com.pixelpushers.sonixa.data.preferences.SongClickBehavior
import com.pixelpushers.sonixa.data.preferences.UserSettings
import com.pixelpushers.sonixa.ui.components.DefaultAlbumArtPlaceholder
import com.pixelpushers.sonixa.ui.components.DefaultThumbnailStyle

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSetTheme: (AppTheme) -> Unit,
    onSetMatchAlbumColors: (Boolean) -> Unit,
    onSetGaplessPlayback: (Boolean) -> Unit,
    onSetHighResOutput: (Boolean) -> Unit,
    onSetShowFormatBadges: (Boolean) -> Unit,
    onSetExcludeHiddenFolders: (Boolean) -> Unit,
    onSetSongClickBehavior: (SongClickBehavior) -> Unit,
    onSetDefaultThumbnailIndex: (Int) -> Unit,
    onSetResumePlaybackOnStart: (Boolean) -> Unit,
    onSetPauseOnAudioDisconnect: (Boolean) -> Unit,
    onGenerateRandomTheme: () -> Unit,
    onAddSkippedFolder: (String) -> Unit,
    onRemoveSkippedFolder: (String) -> Unit,
    onRemoveIncludedFolder: (String) -> Unit = {},
    onOpenEqualizer: () -> Unit,
    onRescanMusic: () -> Unit,
    onSetFilterShortTracks: (Boolean) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onSetPauseOnZeroVolume: (Boolean) -> Unit = {},
    onChooseScanFolder: () -> Unit,
    onChooseSkippedFolder: () -> Unit = {},
    onSetMaterialDesignEnabled: (Boolean) -> Unit,
    onSetMaterialYouEnabled: (Boolean) -> Unit,
    onExportBackup: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    onSetGlassmorphicLevel: (Int) -> Unit = {},
    onSetIgnoreTracksSmallerThan1Mb: (Boolean) -> Unit = {},
    onSetDefaultSleepTimerMinutes: (Int) -> Unit = {},
    onSetStartDefaultTimerOnPlayback: (Boolean) -> Unit = {},
    onSetCustomSongThumbnailUri: (String?) -> Unit = {},
    onSetCustomAlbumThumbnailUri: (String?) -> Unit = {},
    onSetCustomArtistThumbnailUri: (String?) -> Unit = {},
    songs: List<SongEntity> = emptyList(),
    modifier: Modifier = Modifier
) {
    var showThemeSheet by remember { mutableStateOf(false) }
    var showSongClickSheet by remember { mutableStateOf(false) }
    var showSkippedFoldersSheet by remember { mutableStateOf(false) }
    var showThumbnailSheet by remember { mutableStateOf(false) }
    var showGlassmorphicSheet by remember { mutableStateOf(false) }
    var showMusicScanPage by remember { mutableStateOf(false) }
    var showThumbnailSettingsPage by remember { mutableStateOf(false) }
    var showDefaultSleepTimerSheet by remember { mutableStateOf(false) }
    var showDiagnosticsDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (showThumbnailSettingsPage) {
            ThumbnailSettingsPage(
                settings = settings,
                onSetCustomSongThumbnailUri = onSetCustomSongThumbnailUri,
                onSetCustomAlbumThumbnailUri = onSetCustomAlbumThumbnailUri,
                onSetCustomArtistThumbnailUri = onSetCustomArtistThumbnailUri,
                onBack = { showThumbnailSettingsPage = false }
            )
            return@Box
        }
        if (showMusicScanPage) {
            MusicScanSettingsPage(
                settings = settings,
                onSetFilterShortTracks = onSetFilterShortTracks,
                onSetExcludeHiddenFolders = onSetExcludeHiddenFolders,
                onSetIgnoreTracksSmallerThan1Mb = onSetIgnoreTracksSmallerThan1Mb,
                onChooseScanFolder = onChooseScanFolder,
                onRemoveIncludedFolder = onRemoveIncludedFolder,
                onChooseSkippedFolder = onChooseSkippedFolder,
                onRemoveSkippedFolder = onRemoveSkippedFolder,
                onOpenDiagnostics = { showDiagnosticsDialog = true },
                onScanNow = {
                    onRescanMusic()
                    showMusicScanPage = false
                },
                onBack = { showMusicScanPage = false }
            )
            if (showDiagnosticsDialog) {
                MusicLibraryDiagnosticsDialog(
                    songs = songs,
                    onDismiss = { showDiagnosticsDialog = false }
                )
            }
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Settings",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Appearance Section
                item {
                    SettingsSectionHeader("APPEARANCE")
                }
                item {
                    SettingsCard {
                        SettingsRowClickable(
                            title = "Theme",
                            subtitle = settings.theme.name.lowercase().replaceFirstChar { it.uppercase() },
                            onClick = { showThemeSheet = true }
                        )
                        SettingsRowClickable(
                            title = "Generate random vector theme",
                            subtitle = "Create and save a unique random accent color",
                            onClick = onGenerateRandomTheme
                        )
                        SettingsRowClickable(
                            title = "Thumbnail section",
                            subtitle = "Select custom song, album, and artist thumbnails",
                            onClick = { showThumbnailSettingsPage = true }
                        )
                        SettingsRowSwitch(
                            title = "Match album artwork colors",
                            subtitle = "Adapt accent color to current playing track",
                            checked = settings.matchAlbumColors,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetMatchAlbumColors
                        )
                        SettingsRowSwitch(
                            title = "Material Design system",
                            subtitle = "Enable Material 3 components across the app",
                            checked = settings.materialDesignEnabled,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetMaterialDesignEnabled
                        )
                        SettingsRowSwitch(
                            title = "Material You dynamic color",
                            subtitle = "Use wallpaper-based dynamic theming (M3 sub-toggle)",
                            checked = settings.materialYouEnabled && settings.materialDesignEnabled,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = {
                                if (settings.materialDesignEnabled) {
                                    onSetMaterialYouEnabled(it)
                                }
                            }
                        )
                        SettingsRowClickable(
                            title = "Glassmorphic effect level",
                            subtitle = when (settings.glassmorphicLevel) {
                                0 -> "Off (Solid Surfaces)"
                                1 -> "Level 1 (Subtle)"
                                2 -> "Level 2 (Light)"
                                3 -> "Level 3 (Balanced)"
                                4 -> "Level 4 (Heavy)"
                                else -> "Level 5 (Ultra-Dense)"
                            },
                            onClick = { showGlassmorphicSheet = true }
                        )
                    }
                }

                // Playback Section
                item {
                    SettingsSectionHeader("PLAYBACK")
                }
                item {
                    SettingsCard {
                        SettingsRowClickable(
                            title = "Equalizer",
                            subtitle = "Adjust frequency bands and bass boost",
                            onClick = onOpenEqualizer
                        )
                        SettingsRowClickable(
                            title = "On song click behavior",
                            subtitle = if (settings.songClickBehavior == SongClickBehavior.OPEN_NOW_PLAYING) "Open Now Playing" else "Play in background",
                            onClick = { showSongClickSheet = true }
                        )
                        SettingsRowSwitch(
                            title = "Resume playback on app opening",
                            subtitle = "Automatically resume last played song on startup",
                            checked = settings.resumePlaybackOnStart,
                            onCheckedChange = onSetResumePlaybackOnStart
                        )
                        SettingsRowSwitch(
                            title = "Pause on headset/Bluetooth disconnect",
                            subtitle = "Pause playback when headphones or Bluetooth disconnect",
                            checked = settings.pauseOnAudioDisconnect,
                            onCheckedChange = onSetPauseOnAudioDisconnect
                        )
                        SettingsRowSwitch(
                            title = "Pause when media volume is zero",
                            subtitle = "Automatically pause playback when device volume is muted",
                            checked = settings.pauseOnZeroVolume,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetPauseOnZeroVolume
                        )
                        SettingsRowSwitch(
                            title = "Gapless playback",
                            subtitle = "Seamless transition between tracks",
                            checked = settings.gaplessPlayback,
                            onCheckedChange = onSetGaplessPlayback
                        )
                        SettingsRowSwitch(
                            title = "Haptic feedback on playback controls",
                            subtitle = "Vibrate on play, pause, previous, and next taps",
                            checked = settings.vibrationEnabled,
                            onCheckedChange = onSetVibrationEnabled
                        )
                        SettingsRowClickable(
                            title = "Default sleep timer duration",
                            subtitle = if (settings.defaultSleepTimerMinutes == -1) "End of Track" else "${settings.defaultSleepTimerMinutes} minutes",
                            onClick = { showDefaultSleepTimerSheet = true }
                        )
                        SettingsRowSwitch(
                            title = "Start default timer on playback",
                            subtitle = "Automatically start default sleep timer when music starts playing",
                            checked = settings.startDefaultTimerOnPlayback,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetStartDefaultTimerOnPlayback
                        )
                    }
                }

                // Audio Section
                item {
                    SettingsSectionHeader("AUDIO & QUALITY")
                }
                item {
                    SettingsCard {
                        SettingsRowSwitch(
                            title = "High-res output",
                            subtitle = "Enable 24-bit / 96 kHz direct output when available",
                            checked = settings.highResOutput,
                            onCheckedChange = onSetHighResOutput
                        )
                        SettingsRowSwitch(
                            title = "Show format badges",
                            subtitle = "Display FLAC badge on lossless tracks",
                            checked = settings.showFormatBadges,
                            onCheckedChange = onSetShowFormatBadges
                        )
                    }
                }

                // Library Section
                item {
                    SettingsSectionHeader("LIBRARY")
                }
                item {
                    SettingsCard {
                        SettingsRowClickable(
                            title = "Music scan",
                            subtitle = "Configure scan folders, filters, and scan library",
                            onClick = { showMusicScanPage = true }
                        )
                    }
                }

                // Backup & Restore Section
                item {
                    SettingsSectionHeader("BACKUP & RESTORE")
                }
                item {
                    SettingsCard {
                        SettingsRowClickable(
                            title = "Export Backup",
                            subtitle = "Save playlists, settings, and pinned items to a JSON file",
                            onClick = onExportBackup
                        )
                        SettingsRowClickable(
                            title = "Import / Restore Backup",
                            subtitle = "Restore playlists, settings, and pinned items from a backup file",
                            onClick = onRestoreBackup
                        )
                    }
                }

                item {
                    SettingsSectionHeader("ABOUT")
                }
                item {
                    SettingsCard {
                        SettingsRowClickable(
                            title = "Sonixa",
                            subtitle = "Version 2.1.0 (High-Res Audio Player)",
                            onClick = { }
                        )
                        SettingsRowClickable(
                            title = "Audio Engine",
                            subtitle = "Media3 ExoPlayer with direct high-res bit-depth decoding",
                            onClick = { }
                        )
                        SettingsRowClickable(
                            title = "Privacy & Storage",
                            subtitle = "100% offline — Your music never leaves your device",
                            onClick = { }
                        )
                        SettingsRowClickable(
                            title = "Made with ❤️ in Bharat for Audiophiles",
                            subtitle = "Crafted for high-resolution offline music enjoyment",
                            onClick = { }
                        )
                    }
                }
            }
        }

        if (showThemeSheet) {
            ThemeSelectionSheet(
                currentTheme = settings.theme,
                onSelectTheme = {
                    onSetTheme(it)
                    showThemeSheet = false
                },
                onDismiss = { showThemeSheet = false }
            )
        }

        if (showSongClickSheet) {
            SongClickBehaviorSelectionSheet(
                currentBehavior = settings.songClickBehavior,
                onSelectBehavior = {
                    onSetSongClickBehavior(it)
                    showSongClickSheet = false
                },
                onDismiss = { showSongClickSheet = false }
            )
        }

        if (showSkippedFoldersSheet) {
            SkippedFoldersSheet(
                skippedFolders = settings.skippedFolderPaths,
                onChooseFolderToSkip = {
                    showSkippedFoldersSheet = false
                    onChooseSkippedFolder()
                },
                onRemoveFolder = onRemoveSkippedFolder,
                onDismiss = { showSkippedFoldersSheet = false }
            )
        }

        if (showThumbnailSheet) {
            DefaultThumbnailSelectionSheet(
                currentIndex = settings.defaultThumbnailIndex,
                onSelectIndex = {
                    onSetDefaultThumbnailIndex(it)
                    showThumbnailSheet = false
                },
                onDismiss = { showThumbnailSheet = false }
            )
        }

        if (showGlassmorphicSheet) {
            GlassmorphicLevelSelectionSheet(
                currentLevel = settings.glassmorphicLevel,
                onSelectLevel = {
                    onSetGlassmorphicLevel(it)
                    showGlassmorphicSheet = false
                },
                onDismiss = { showGlassmorphicSheet = false }
            )
        }

        if (showDefaultSleepTimerSheet) {
            DefaultSleepTimerSelectionSheet(
                currentMinutes = settings.defaultSleepTimerMinutes,
                onSelectMinutes = {
                    onSetDefaultSleepTimerMinutes(it)
                    showDefaultSleepTimerSheet = false
                },
                onDismiss = { showDefaultSleepTimerSheet = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultSleepTimerSelectionSheet(
    currentMinutes: Int,
    onSelectMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Default Sleep Timer Duration",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            val options = listOf(
                15 to "15 minutes",
                30 to "30 minutes",
                45 to "45 minutes",
                60 to "60 minutes",
                -1 to "End of Track"
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(options) { (min, label) ->
                    val isSelected = currentMinutes == min
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { onSelectMinutes(min) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassmorphicLevelSelectionSheet(
    currentLevel: Int,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Glassmorphic Effect Level",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            val levels = listOf(
                0 to "Off (Solid Surfaces)",
                1 to "Level 1 (Subtle Glass)",
                2 to "Level 2 (Light Frosted)",
                3 to "Level 3 (Balanced Crystal - Default)",
                4 to "Level 4 (Heavy Frost)",
                5 to "Level 5 (Ultra-Dense Opaque Glass)"
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(levels) { (level, label) ->
                    val isSelected = currentLevel == level
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { onSelectLevel(level) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
    )
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    com.pixelpushers.sonixa.ui.components.GlassCard(
        cornerRadius = 24.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
fun SettingsRowClickable(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsRowSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    vibrationEnabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(!checked)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = {
                if (vibrationEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionSheet(
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Choose Theme",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            AppTheme.entries.forEach { theme ->
                val isSelected = currentTheme == theme
                val label = when (theme) {
                    AppTheme.SYSTEM -> "System Default"
                    AppTheme.LIGHT -> "Light Theme"
                    AppTheme.DARK -> "Dark Theme"
                    AppTheme.BLACK -> "OLED Pure Black"
                }

                val swatchColor = when (theme) {
                    AppTheme.SYSTEM -> Color.Gray
                    AppTheme.LIGHT -> Color(0xFFF4F6F8)
                    AppTheme.DARK -> Color(0xFF0F1115)
                    AppTheme.BLACK -> Color(0xFF000000)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTheme(theme) }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongClickBehaviorSelectionSheet(
    currentBehavior: SongClickBehavior,
    onSelectBehavior: (SongClickBehavior) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "On Song Click Behavior",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            SongClickBehavior.entries.forEach { behavior ->
                val isSelected = currentBehavior == behavior
                val label = if (behavior == SongClickBehavior.OPEN_NOW_PLAYING) "Open Now Playing" else "Play in background"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectBehavior(behavior) }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultThumbnailSelectionSheet(
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Default Album Thumbnail",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                items(DefaultThumbnailStyle.entries.size) { index ->
                    val isSelected = currentIndex == index

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectIndex(index) }
                    ) {
                        DefaultAlbumArtPlaceholder(
                            styleIndex = index,
                            modifier = Modifier.fillMaxSize(),
                            iconSize = 28.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MusicScanSettingsPage(
    settings: UserSettings,
    onSetFilterShortTracks: (Boolean) -> Unit,
    onSetExcludeHiddenFolders: (Boolean) -> Unit,
    onSetIgnoreTracksSmallerThan1Mb: (Boolean) -> Unit,
    onChooseScanFolder: () -> Unit,
    onRemoveIncludedFolder: (String) -> Unit = {},
    onChooseSkippedFolder: () -> Unit = {},
    onRemoveSkippedFolder: (String) -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onScanNow: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showIncludedFoldersSheet by remember { mutableStateOf(false) }
    var showSkippedFoldersSheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Music Scan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    SettingsCard {
                        SettingsRowSwitch(
                            title = "Filter tracks under 30 seconds",
                            subtitle = "Exclude ringtones and audio clips shorter than 30 seconds",
                            checked = settings.filterShortTracks,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetFilterShortTracks
                        )
                        SettingsRowSwitch(
                            title = "Exclude hidden folders",
                            subtitle = "Ignore audio files in hidden folders (starting with .)",
                            checked = settings.excludeHiddenFolders,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetExcludeHiddenFolders
                        )
                        SettingsRowSwitch(
                            title = "Ignore tracks smaller than 1MB",
                            subtitle = "Exclude audio files with file size under 1 megabyte",
                            checked = settings.ignoreTracksSmallerThan1Mb,
                            vibrationEnabled = settings.vibrationEnabled,
                            onCheckedChange = onSetIgnoreTracksSmallerThan1Mb
                        )
                        SettingsRowClickable(
                            title = "Choose folders to scan",
                            subtitle = if (settings.includedFolderPaths.isEmpty()) "All storage (Default)" else "${settings.includedFolderPaths.size} custom folders selected",
                            onClick = { showIncludedFoldersSheet = true }
                        )
                        SettingsRowClickable(
                            title = "Manage skipped folders",
                            subtitle = "${settings.skippedFolderPaths.size} folders explicitly skipped",
                            onClick = { showSkippedFoldersSheet = true }
                        )
                        SettingsRowClickable(
                            title = "Music library format diagnostics",
                            subtitle = "Analyze audio formats and check for file health",
                            onClick = onOpenDiagnostics
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val scanInteractionSource = remember { MutableInteractionSource() }
            Button(
                onClick = onScanNow,
                interactionSource = scanInteractionSource,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .materialPressScale(scanInteractionSource)
            ) {
                Text(
                    text = "Scan Now",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        if (showIncludedFoldersSheet) {
            IncludedFoldersSheet(
                includedFolders = settings.includedFolderPaths,
                onChooseFolderToAdd = {
                    showIncludedFoldersSheet = false
                    onChooseScanFolder()
                },
                onRemoveFolder = onRemoveIncludedFolder,
                onDismiss = { showIncludedFoldersSheet = false }
            )
        }

        if (showSkippedFoldersSheet) {
            SkippedFoldersSheet(
                skippedFolders = settings.skippedFolderPaths,
                onChooseFolderToSkip = {
                    showSkippedFoldersSheet = false
                    onChooseSkippedFolder()
                },
                onRemoveFolder = onRemoveSkippedFolder,
                onDismiss = { showSkippedFoldersSheet = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkippedFoldersSheet(
    skippedFolders: Set<String>,
    onChooseFolderToSkip: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Skipped Folders",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onChooseFolderToSkip,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Select Folder to Skip",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (skippedFolders.isEmpty()) {
                Text(
                    text = "No folders explicitly skipped.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    items(skippedFolders.toList()) { path ->
                        val (name, displayPath) = formatFolderNameAndPath(path)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = displayPath,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onRemoveFolder(path) }) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncludedFoldersSheet(
    includedFolders: Set<String>,
    onChooseFolderToAdd: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Included Scan Folders",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onChooseFolderToAdd,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Add Folder to Scan",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (includedFolders.isEmpty()) {
                Text(
                    text = "No custom folders selected. Scanning entire device storage.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    items(includedFolders.toList()) { path ->
                        val (name, displayPath) = formatFolderNameAndPath(path)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = displayPath,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onRemoveFolder(path) }) {
                                Text("Remove", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MusicLibraryDiagnosticsDialog(
    songs: List<SongEntity>,
    onDismiss: () -> Unit
) {
    val totalSongs = songs.size
    val formatGroups = songs.groupBy { 
        if (it.isFlac) "FLAC Lossless" else it.mimeType.substringAfter("/").uppercase() 
    }
    val missingFiles = songs.filter { it.path.isNotEmpty() && !java.io.File(it.path).exists() }
    val lowBitrateSongs = songs.filter { !it.isFlac && it.bitRate < 192 && it.bitRate > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Library Format Diagnostics",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Total Track Count: $totalSongs",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Audio Formats Breakdown:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                formatGroups.forEach { (format, list) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "• $format", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "${list.size} tracks", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Format Health & Issues Analysis:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                if (missingFiles.isEmpty()) {
                    Text(
                        text = "✓ All track file paths exist and are accessible on storage.",
                        fontSize = 13.sp,
                        color = Color(0xFF10B981)
                    )
                } else {
                    Text(
                        text = "⚠ Found ${missingFiles.size} missing/inaccessible file paths.",
                        fontSize = 13.sp,
                        color = Color(0xFFEF4444)
                    )
                }

                if (lowBitrateSongs.isNotEmpty()) {
                    Text(
                        text = "ℹ ${lowBitrateSongs.size} lossy tracks detected under 192 kbps.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "✓ Excellent audio quality profile across library tracks.",
                        fontSize = 13.sp,
                        color = Color(0xFF10B981)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ThumbnailSettingsPage(
    settings: UserSettings,
    onSetCustomSongThumbnailUri: (String?) -> Unit,
    onSetCustomAlbumThumbnailUri: (String?) -> Unit,
    onSetCustomArtistThumbnailUri: (String?) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val songImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.toString()?.let { onSetCustomSongThumbnailUri(it) }
    }
    val albumImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.toString()?.let { onSetCustomAlbumThumbnailUri(it) }
    }
    val artistImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.toString()?.let { onSetCustomArtistThumbnailUri(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Thumbnail Section",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    SettingsCard {
                        // Song Thumbnail
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Song Thumbnail Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    DefaultSongPlaceholder(
                                        styleIndex = settings.defaultSongThumbnailIndex,
                                        customUri = settings.customSongThumbnailUri,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(
                                        onClick = { songImagePicker.launch("image/*") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text("Select Image")
                                    }
                                    if (settings.customSongThumbnailUri != null) {
                                        TextButton(onClick = { onSetCustomSongThumbnailUri(null) }) {
                                            Text("Reset to Default", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }

                        // Album Thumbnail
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Album Thumbnail Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    DefaultAlbumArtPlaceholder(
                                        styleIndex = settings.defaultAlbumThumbnailIndex,
                                        customUri = settings.customAlbumThumbnailUri,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(
                                        onClick = { albumImagePicker.launch("image/*") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text("Select Image")
                                    }
                                    if (settings.customAlbumThumbnailUri != null) {
                                        TextButton(onClick = { onSetCustomAlbumThumbnailUri(null) }) {
                                            Text("Reset to Default", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }

                        // Artist Thumbnail
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Artist Thumbnail Image", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    DefaultArtistPlaceholder(
                                        styleIndex = settings.defaultArtistThumbnailIndex,
                                        customUri = settings.customArtistThumbnailUri,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Button(
                                        onClick = { artistImagePicker.launch("image/*") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text("Select Image")
                                    }
                                    if (settings.customArtistThumbnailUri != null) {
                                        TextButton(onClick = { onSetCustomArtistThumbnailUri(null) }) {
                                            Text("Reset to Default", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
