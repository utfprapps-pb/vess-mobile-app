package org.example.project.ui.components

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

@Composable
actual fun SharedAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier
) {
    val imageUri = imageUrl?.let { Uri.parse(it) }

    AsyncImage(
        model = imageUri,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Crop

    )
}