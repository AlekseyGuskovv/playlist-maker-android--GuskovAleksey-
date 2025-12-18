package com.example.playlistmaker.ui.playlists

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.playlistmaker.R
import java.io.File
import androidx.core.net.toUri
import com.example.playlistmaker.ui.trackdetails.PlaylistTrackListItem

@Composable
fun PlaylistScreen(
    modifier: Modifier = Modifier,
    playlistViewModel: PlaylistViewModel,
    onTrackClick: (Long) -> Unit,
    onBackClick: () -> Unit
) {
    val playlist by playlistViewModel.playlist.collectAsState(initial = null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
        }

        if (playlist == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Плейлист не найден")
            }
            return
        }

        val p = playlist!!

        val totalMinutes = (p.tracks.sumOf { parseTimeToSeconds(it.trackTime) } / 60)
        val minutesText = minutesText(totalMinutes)
        val tracksText = tracksText(p.tracks.size)
        val infoLine = "$minutesText • $tracksText"

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(205.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val model: Any? = p.coverImageUri?.let { s ->
                        when {
                            s.startsWith("content://") || s.startsWith("file://") -> s.toUri()
                            else -> File(s)
                        }
                    }

                    if (model != null) {
                        AsyncImage(
                            model = model,
                            contentDescription = stringResource(R.string.playlist_cover),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.not_playlist),
                            contentDescription = stringResource(R.string.add_cover),
                            colorFilter = ColorFilter.tint(Color.Gray),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = p.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            if (p.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = p.description,
                    fontSize = 18.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = infoLine,
                fontSize = 18.sp,
                color = Color(0xFF9E9E9E)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Menu",
                modifier = Modifier.size(24.dp),
                tint = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
        ) {
            items(p.tracks) { track ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTrackClick(track.id) }
                        .padding(horizontal = 16.dp)
                ) {
                    PlaylistTrackListItem(track = track)
                }
                HorizontalDivider(thickness = 0.5.dp, color = DividerDefaults.color)
            }
        }
    }
}

private fun parseTimeToSeconds(time: String?): Int {
    val t = time ?: return 0
    val parts = t.split(":")
    if (parts.size != 2) return 0
    val m = parts[0].toIntOrNull() ?: return 0
    val s = parts[1].toIntOrNull() ?: return 0
    return m * 60 + s
}

private fun tracksText(count: Int): String {
    val mod10 = count % 10
    val mod100 = count % 100
    val word = when {
        mod100 in 11..14 -> "треков"
        mod10 == 1 -> "трек"
        mod10 in 2..4 -> "трека"
        else -> "треков"
    }
    return "$count $word"
}

private fun minutesText(minutes: Int): String {
    val mod10 = minutes % 10
    val mod100 = minutes % 100
    val word = when {
        mod100 in 11..14 -> "минут"
        mod10 == 1 -> "минута"
        mod10 in 2..4 -> "минуты"
        else -> "минут"
    }
    return "$minutes $word"
}
