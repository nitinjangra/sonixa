package com.pixelpushers.sonixa.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import com.pixelpushers.sonixa.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

enum class DefaultThumbnailStyle(val title: String, val colors: List<Color>) {
    MINT_GLOW("Mint Glow", listOf(Color(0xFF5BE0B3), Color(0xFF0B7A5A))),
    SUNSET_AMBER("Sunset Amber", listOf(Color(0xFFFFA751), Color(0xFFFFE259))),
    LAVENDER_PURPLE("Lavender Purple", listOf(Color(0xFF8A2387), Color(0xFFE94057))),
    MINT_TEAL("Mint Teal", listOf(Color(0xFF11998E), Color(0xFF38EF7D))),
    NEON_VIOLET("Neon Violet", listOf(Color(0xFF7F00FF), Color(0xFFE100FF))),
    OCEAN_BLUE("Ocean Blue", listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))),
    CORAL_ROSE("Coral Rose", listOf(Color(0xFFEC6F66), Color(0xFFF3A183))),
    CLASSIC_CD("Classic CD", listOf(Color(0xFFE0E0E0), Color(0xFF9E9E9E))),
    SONIXA_MONO("Sonixa Monotone CD", listOf(Color.Black, Color.DarkGray)),
    SONIXA_NEON("Sonixa Neon CD", listOf(Color(0xFF0F051D), Color(0xFF1E1035)))
}

enum class DefaultSongThumbnailStyle(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector?, val drawableRes: Int? = null) {
    NOTE("Musical Note", Icons.Default.MusicNote, null),
    VINYL("Vinyl Record", Icons.Default.Album, null),
    WAVE("Sound Wave", Icons.Default.GraphicEq, null),
    RADIO("Radio", Icons.Default.Radio, null),
    TABLA("Tabla Drums", null, R.drawable.song_sample_1),
    ELECTRIC_GUITAR("Electric Guitar", null, R.drawable.song_sample_2),
    ACOUSTIC_STRINGS("Acoustic Strings", null, R.drawable.song_sample_3),
    FRETBOARD("Guitar Fretboard", null, R.drawable.song_sample_4)
}

enum class DefaultArtistThumbnailStyle(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector?) {
    PERSON("Silhouette", Icons.Default.Person),
    MIC("Microphone", Icons.Default.Mic),
    STAR("Artist Star", Icons.Default.Star),
    CROWN("Iconic", Icons.Default.EmojiEvents),
    CONCERT("Concert Stage", null),
    VINTAGE_MIC("Vintage Vocalist", null)
}

@Composable
fun DefaultAlbumArtPlaceholder(
    styleIndex: Int,
    customUri: String? = null,
    modifier: Modifier = Modifier,
    initial: String? = null,
    iconSize: Dp = 32.dp
) {
    val style = DefaultThumbnailStyle.entries.getOrElse(styleIndex) { DefaultThumbnailStyle.MINT_TEAL }

    if (style == DefaultThumbnailStyle.CLASSIC_CD) {
        Box(
            modifier = modifier.background(Color(0xFF2D3238)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_default_cd),
                contentDescription = "Classic CD",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            )
            if (!customUri.isNullOrBlank()) {
                var isError by remember(customUri) { mutableStateOf(false) }
                if (!isError) {
                    AsyncImage(
                        model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(customUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        onError = { isError = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        return
    }

    if (style == DefaultThumbnailStyle.SONIXA_MONO || style == DefaultThumbnailStyle.SONIXA_NEON) {
        val isNeon = style == DefaultThumbnailStyle.SONIXA_NEON
        val bgColor = if (isNeon) Color(0xFF090410) else Color.Black
        val primaryColor = if (isNeon) Color(0xFF5BE0B3) else Color.White
        val accentColor = if (isNeon) Color(0xFFE94057) else Color.LightGray

        Box(
            modifier = modifier.background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 4f

                drawCircle(
                    color = if (isNeon) Color(0xFF3B82F6) else Color.LightGray,
                    radius = radius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )

                drawCircle(
                    color = if (isNeon) Color(0xFF1E1035) else Color.DarkGray,
                    radius = radius * 0.28f,
                    center = center
                )
                drawCircle(
                    color = Color.Black,
                    radius = radius * 0.16f,
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize().padding(12.dp)
            ) {
                Text(
                    text = "SONIXA",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = primaryColor
                )
                Text(
                    text = "MUSIC ALBUM",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.Default.Album,
                    contentDescription = null,
                    tint = primaryColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(24.dp)
                )
            }

            if (!customUri.isNullOrBlank()) {
                var isError by remember(customUri) { mutableStateOf(false) }
                if (!isError) {
                    AsyncImage(
                        model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(customUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        onError = { isError = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        return
    }

    val brush = Brush.linearGradient(colors = style.colors)

    Box(
        modifier = modifier.background(brush),
        contentAlignment = Alignment.Center
    ) {
        // Inner Glossy Sheen Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )

        if (!initial.isNullOrBlank()) {
            val char = initial.trim().first().uppercaseChar().toString()
            Box(
                modifier = Modifier
                    .size(iconSize * 1.5f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = char,
                    fontSize = (iconSize.value * 0.75f).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        } else {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = style.title,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(iconSize)
            )
        }

        if (!customUri.isNullOrBlank()) {
            var isError by remember(customUri) { mutableStateOf(false) }
            if (!isError) {
                AsyncImage(
                    model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(customUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onError = { isError = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun DefaultSongPlaceholder(
    styleIndex: Int,
    customUri: String? = null,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp
) {
    val style = DefaultSongThumbnailStyle.entries.getOrElse(styleIndex) { DefaultSongThumbnailStyle.NOTE }
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (style.drawableRes != null) {
            Image(
                painter = painterResource(id = style.drawableRes),
                contentDescription = style.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val ic = style.icon
            if (ic != null) {
                Icon(
                    imageVector = ic,
                    contentDescription = style.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(iconSize)
                )
            }
        }

        if (!customUri.isNullOrBlank()) {
            var isError by remember(customUri) { mutableStateOf(false) }
            if (!isError) {
                AsyncImage(
                    model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(customUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onError = { isError = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun DefaultArtistPlaceholder(
    styleIndex: Int,
    customUri: String? = null,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp
) {
    val style = DefaultArtistThumbnailStyle.entries.getOrElse(styleIndex) { DefaultArtistThumbnailStyle.PERSON }
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (style == DefaultArtistThumbnailStyle.CONCERT) {
            Image(
                painter = painterResource(id = R.drawable.artist_sample_1),
                contentDescription = "Concert Stage",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (style == DefaultArtistThumbnailStyle.VINTAGE_MIC) {
            Image(
                painter = painterResource(id = R.drawable.artist_sample_2),
                contentDescription = "Vintage Vocalist",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val ic = style.icon
            if (ic != null) {
                Icon(
                    imageVector = ic,
                    contentDescription = style.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(iconSize)
                )
            }
        }

        if (!customUri.isNullOrBlank()) {
            var isError by remember(customUri) { mutableStateOf(false) }
            if (!isError) {
                AsyncImage(
                    model = com.pixelpushers.sonixa.util.CoilOptimizer.rememberOptimizedModel(customUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    onError = { isError = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
