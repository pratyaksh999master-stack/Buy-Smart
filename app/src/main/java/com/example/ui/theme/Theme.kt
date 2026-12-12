package com.example.ui.theme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BuySmartDarkColors = darkColorScheme(
    primary = DealEmerald,
    onPrimary = CanvasBlack,
    primaryContainer = DealEmeraldSoft,
    onPrimaryContainer = DealEmerald,
    secondary = FairAmber,
    onSecondary = CanvasBlack,
    background = CanvasBlack,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline,
    error = InflatedCoral,
    onError = CanvasBlack
)

private val BuySmartShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun BuySmartTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BuySmartDarkColors,
        typography = BuySmartTypography,
        shapes = BuySmartShapes,
        content = content
    )
}
