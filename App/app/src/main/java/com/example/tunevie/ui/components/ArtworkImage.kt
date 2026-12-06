package com.example.tunevie.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File

@Composable
fun ArtworkImage(
    artworkPath: String?,
    modifier: Modifier = Modifier)
{
    if (artworkPath != null) {
        AsyncImage(
            model = File(artworkPath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
    else {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Album,
                contentDescription = null
            )
        }
    }
}