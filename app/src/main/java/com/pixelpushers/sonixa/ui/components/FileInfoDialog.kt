package com.pixelpushers.sonixa.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelpushers.sonixa.data.local.entity.SongEntity
import com.pixelpushers.sonixa.ui.library.formatDuration
import java.io.File
import java.util.Locale

@Composable
fun FileInfoDialog(
    song: SongEntity,
    onDismiss: () -> Unit,
    materialDesignEnabled: Boolean = true
) {
    val file = File(song.path)
    val fileSizeMb = if (file.exists()) String.format(Locale.ROOT, "%.2f MB", file.length().toDouble() / (1024 * 1024)) else "Unknown"

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = if (materialDesignEnabled) RoundedCornerShape(28.dp) else RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "File Info",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                FileInfoRow("Title", song.title)
                FileInfoRow("Artist", song.artist)
                FileInfoRow("Album", song.album)
                FileInfoRow("Format", if (song.isFlac) "FLAC Lossless" else song.mimeType.substringAfter("/").uppercase())
                FileInfoRow("Sample Rate", "${song.sampleRate} Hz")
                FileInfoRow("Bit Depth", "${if (song.bitDepth > 0) song.bitDepth else 16}-bit")
                FileInfoRow("Bitrate", "${song.bitRate} kbps")
                FileInfoRow("Duration", formatDuration(song.duration))
                FileInfoRow("File Size", fileSizeMb)
                FileInfoRow("Path", song.path)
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
fun FileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
