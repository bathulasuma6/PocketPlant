package uk.ac.tees.mad.s3633826.pocketplant.screens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import uk.ac.tees.mad.s3633826.pocketplant.R

// Shows the leaf logo while loading, or when the plant has no photo.
@Composable
fun PlantPhoto(url: String, modifier: Modifier = Modifier) {
    val logo = painterResource(R.drawable.ic_splash_logo)
    AsyncImage(
        model = url.ifBlank { null },
        contentDescription = stringResource(R.string.detail_photo_cd),
        placeholder = logo,
        error = logo,
        fallback = logo,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(12.dp)),
    )
}
