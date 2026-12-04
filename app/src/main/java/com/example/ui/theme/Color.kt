package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light Palette - Crisp Fintech-Commerce & Smart Deal Radar
val EmeraldPrimary = Color(0xFF0B6E4F)
val OnEmeraldPrimary = Color(0xFFFFFFFF)
val MintPrimaryContainer = Color(0xFFD5F5E3)
val OnMintPrimaryContainer = Color(0xFF063B29)

val ElectricMintSecondary = Color(0xFF10B981)
val OnElectricMintSecondary = Color(0xFFFFFFFF)
val MintSecondaryContainer = Color(0xFFE6F7F0)
val OnMintSecondaryContainer = Color(0xFF094A35)

val CoralTertiary = Color(0xFFE86A33)
val OnCoralTertiary = Color(0xFFFFFFFF)
val CoralTertiaryContainer = Color(0xFFFFE8DD)
val OnCoralTertiaryContainer = Color(0xFF6E2405)

val AlabasterBackground = Color(0xFFF7F8F5)
val CharcoalOnBackground = Color(0xFF121917)
val CrispSurface = Color(0xFFFFFFFF)
val CharcoalOnSurface = Color(0xFF121917)
val SageSurfaceVariant = Color(0xFFEDF1EC)
val SlateOnSurfaceVariant = Color(0xFF4D5954)
val MistOutline = Color(0xFFCBD4CE)
val HairlineOutlineVariant = Color(0xFFE1E7E2)

// Dark Palette - Obsidian Deal Radar
val MintPrimaryDark = Color(0xFF34D399)
val OnMintPrimaryDark = Color(0xFF042E20)
val ForestContainerDark = Color(0xFF0A4D38)
val OnForestContainerDark = Color(0xFFC7F9E5)

val EmeraldSecondaryDark = Color(0xFF10B981)
val OnEmeraldSecondaryDark = Color(0xFF03291C)
val DeepMintContainerDark = Color(0xFF11382B)
val OnDeepMintContainerDark = Color(0xFFA7F3D0)

val AmberTertiaryDark = Color(0xFFFB923C)
val OnAmberTertiaryDark = Color(0xFF431407)
val AmberContainerDark = Color(0xFF5C230B)
val OnAmberContainerDark = Color(0xFFFFEDD5)

val ObsidianBackgroundDark = Color(0xFF0C1210)
val AlabasterOnBackgroundDark = Color(0xFFEDF2EF)
val ElevatedCardDark = Color(0xFF141D1A)
val AlabasterOnSurfaceDark = Color(0xFFEDF2EF)
val SlateSurfaceVariantDark = Color(0xFF1E2A26)
val SageOnSurfaceVariantDark = Color(0xFF9CAEA6)
val PineOutlineDark = Color(0xFF2D3D37)
val DeepOutlineVariantDark = Color(0xFF22302B)

val BuySmartLightColorScheme: ColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = MintPrimaryContainer,
    onPrimaryContainer = OnMintPrimaryContainer,
    secondary = ElectricMintSecondary,
    onSecondary = OnElectricMintSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = OnMintSecondaryContainer,
    tertiary = CoralTertiary,
    onTertiary = OnCoralTertiary,
    tertiaryContainer = CoralTertiaryContainer,
    onTertiaryContainer = OnCoralTertiaryContainer,
    background = AlabasterBackground,
    onBackground = CharcoalOnBackground,
    surface = CrispSurface,
    onSurface = CharcoalOnSurface,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = SlateOnSurfaceVariant,
    outline = MistOutline,
    outlineVariant = HairlineOutlineVariant
)

val BuySmartDarkColorScheme: ColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = OnMintPrimaryDark,
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = OnForestContainerDark,
    secondary = EmeraldSecondaryDark,
    onSecondary = OnEmeraldSecondaryDark,
    secondaryContainer = DeepMintContainerDark,
    onSecondaryContainer = OnDeepMintContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = AlabasterOnBackgroundDark,
    surface = ElevatedCardDark,
    onSurface = AlabasterOnSurfaceDark,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = SageOnSurfaceVariantDark,
    outline = PineOutlineDark,
    outlineVariant = DeepOutlineVariantDark
)

@Composable
fun BuySmartTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BuySmartDarkColorScheme else BuySmartLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
