package uk.ac.tees.mad.s3633826.pocketplant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = PlantGreen,
    onPrimary = LeafCream,
    secondary = PlantGreenLight,
    onSecondary = NightSoil,
    background = LeafCream,
    onBackground = NightSoil,
    surface = LeafCream,
    onSurface = BarkBrown,
)

private val DarkColors = darkColorScheme(
    primary = NightLeaf,
    onPrimary = NightSoil,
    secondary = PlantGreenLight,
    onSecondary = NightSoil,
    background = NightSoil,
    onBackground = LeafCream,
    surface = NightSoil,
    onSurface = LeafCream,
)

@Composable
fun PocketPlantTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PocketPlantTypography,
        content = content,
    )
}
