package com.example.cinemabooking.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.cinemabooking.data.model.OnlineMovie

@Composable
fun OnlineMovieDetailsScreen(
    movie: OnlineMovie,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back to Discover")
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OnlineMoviePoster(
                title = movie.title,
                imageUrl = movie.image
            )

            Text(
                text = movie.title,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Release date: ${movie.releaseDate.ifBlank { "Unknown" }}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Running time: ${movie.runningTime.ifBlank { "Unknown" }}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = movie.description.ifBlank { "No description available." },
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun OnlineMoviePoster(
    title: String,
    imageUrl: String?
) {
    if (imageUrl.isNullOrBlank()) {
        PosterPlaceholder(title = title)
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = "$title poster",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp)),
            onError = {
                // AsyncImage will render the fallback composable below
                // only when the URL is absent. Network errors are covered
                // by the image component's error state in a later step.
            }
        )
    }
}

@Composable
private fun PosterPlaceholder(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$title\nPoster unavailable",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}