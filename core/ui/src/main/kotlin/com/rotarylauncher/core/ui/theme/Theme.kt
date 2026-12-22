package com.rotarylauncher.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.rotarylauncher.core.model.DialSkinId

object RotaryColors {
    val CastIronBlack = Color(0xFF101012)
    val CastIronSurface = Color(0xFF1A1A1E)
    val CastIronElevated = Color(0xFF24242A)
    val BurnishedGold = Color(0xFFD4AF37)
    val PaleBrass = Color(0xFFE8CA6A)
    val MutedBronze = Color(0xFF8A7236)
    val IvoryText = Color(0xFFF2ECE1)
    val AshText = Color(0xFFA8A39A)
    val DividerLine = Color(0xFF33312B)
}

private val IronGoldDarkScheme = darkColorScheme(
    primary = RotaryColors.BurnishedGold,
    onPrimary = RotaryColors.CastIronBlack,
    secondary = RotaryColors.PaleBrass,
    onSecondary = RotaryColors.CastIronBlack,
    background = RotaryColors.CastIronBlack,
    onBackground = RotaryColors.IvoryText,
    surface = RotaryColors.CastIronSurface,
    onSurface = RotaryColors.IvoryText,
    surfaceVariant = RotaryColors.CastIronElevated,
    onSurfaceVariant = RotaryColors.AshText,
    outline = RotaryColors.MutedBronze
)

private val MinimalLightScheme = lightColorScheme(
    primary = Color(0xFF7A5E1A),
    onPrimary = Color.White,
    secondary = Color(0xFF5D5340),
    onSecondary = Color.White,
    background = Color(0xFFF8F6F1),
    onBackground = Color(0xFF1B1A17),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1A17),
    surfaceVariant = Color(0xFFEDEAE2),
    onSurfaceVariant = Color(0xFF565249),
    outline = Color(0xFFB5ADA0)
)

@Composable
fun RotaryLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    dialSkinId: DialSkinId = if (darkTheme) DialSkinId.IronAndGold else DialSkinId.MinimalLight,
    content: @Composable () -> Unit
) {
    val skin = DialSkins.forId(dialSkinId)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dialSkinId == DialSkinId.MinimalLight -> MinimalLightScheme
        else -> IronGoldDarkScheme
    }

    CompositionLocalProvider(LocalDialSkin provides skin) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
