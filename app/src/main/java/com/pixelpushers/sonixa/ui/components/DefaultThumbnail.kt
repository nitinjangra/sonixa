package com.pixelpushers.sonixa.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import com.pixelpushers.sonixa.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
    CLASSIC_CD("Classic CD", listOf(Color(0xFFE0E0E0), Color(0xFF9E9E9E)))
}

enum class DefaultSongThumbnailStyle(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    NOTE("Musical Note", Icons.Default.MusicNote),
    VINYL("Vinyl Record", Icons.Default.Album),
    WAVE("Sound Wave", Icons.Default.GraphicEq),
    RADIO("Radio", Icons.Default.Radio)
}

enum class DefaultArtistThumbnailStyle(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    PERSON("Silhouette", Icons.Default.Person),
    MIC("Microphone", Icons.Default.Mic),
    STAR("Artist Star", Icons.Default.Star),
    CROWN("Iconic", Icons.Default.EmojiEvents)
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
        Icon(
            imageVector = style.icon,
            contentDescription = style.title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(iconSize)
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
        Icon(
            imageVector = style.icon,
            contentDescription = style.title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(iconSize)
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
}
