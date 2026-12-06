package com.example.tunevie.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.tunevie.data.remote.LocalSong

@Composable
fun AlbumHeader(artworkPath: String?)
{
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        ArtworkImage(
            artworkPath = artworkPath,
            modifier =
                Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(16.dp))
        )
    }

    Spacer(
        Modifier.height(16.dp)
    )
}