package com.rotarylauncher.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.HapticProfile

@Immutable
data class DialSkin(
    val id: DialSkinId,
    val displayName: String,
    val showFiligree: Boolean,
    val plateBase: Color,
    val plateRimOuter: Color,
    val plateRimInner: Color,
    val holeRecess: Color,
    val holeActiveTint: Color,
    val holeBorder: Color,
    val filigreeAccent: Color,
    val filigreeHighlight: Color,
    val numeralColor: Color,
    val numeralGlowColor: Color,
    val numeralGhostColor: Color,
    val centerCapBase: Color,
    val centerCapRing: Color,
    val magnifierColor: Color,
    val fingerStopBase: Color,
    val fingerStopHighlight: Color,
    val homeBackground: Color,
    val notepadSurface: Color,
    val notepadText: Color,
    val notepadHint: Color,
    val dividerColor: Color,
    val recommendedHapticProfile: HapticProfile
)

object DialSkins {
    val IronAndGold = DialSkin(
        id = DialSkinId.IronAndGold,
        displayName = "Iron & Gold",
        showFiligree = true,
        plateBase = Color(0xFF141414),
        plateRimOuter = Color(0xFF0D0D0D),
        plateRimInner = Color(0xFF1C1C1C),
        holeRecess = Color(0xFF09090B),
        holeActiveTint = Color(0xFF050506),
        holeBorder = Color(0xFFC8A145),
        filigreeAccent = Color(0xFFC8A145),
        filigreeHighlight = Color(0xFFF2D67B),
        numeralColor = Color(0xFFDAB456),
        numeralGlowColor = Color(0xFFFFE58F),
        numeralGhostColor = Color(0x55C8A145),
        centerCapBase = Color(0xFF0E0E10),
        centerCapRing = Color(0xFFD4AF37),
        magnifierColor = Color(0xFFE8C464),
        fingerStopBase = Color(0xFF9C7B2F),
        fingerStopHighlight = Color(0xFFF3D77D),
        homeBackground = RotaryColors.CastIronBlack,
        notepadSurface = RotaryColors.CastIronSurface,
        notepadText = RotaryColors.IvoryText,
        notepadHint = RotaryColors.AshText,
        dividerColor = RotaryColors.DividerLine,
        recommendedHapticProfile = HapticProfile.Authentic
    )

    val MinimalDark = DialSkin(
        id = DialSkinId.MinimalDark,
        displayName = "Minimal Dark",
        showFiligree = false,
        plateBase = Color(0xFF1A1D24),
        plateRimOuter = Color(0xFF111318),
        plateRimInner = Color(0xFF2B303B),
        holeRecess = Color(0xFF101217),
        holeActiveTint = Color(0xFF08090C),
        holeBorder = Color(0xFF3E4554),
        filigreeAccent = Color(0xFF4C5566),
        filigreeHighlight = Color(0xFF8C96AA),
        numeralColor = Color(0xFFE5E9F0),
        numeralGlowColor = Color(0xFFFFFFFF),
        numeralGhostColor = Color(0x4D9BA4B5),
        centerCapBase = Color(0xFF15181E),
        centerCapRing = Color(0xFF6B7487),
        magnifierColor = Color(0xFFD8DEE9),
        fingerStopBase = Color(0xFF4C5566),
        fingerStopHighlight = Color(0xFFB4BECE),
        homeBackground = Color(0xFF0E1015),
        notepadSurface = Color(0xFF161920),
        notepadText = Color(0xFFECEFF4),
        notepadHint = Color(0xFF8E96A4),
        dividerColor = Color(0xFF2D333F),
        recommendedHapticProfile = HapticProfile.Subtle
    )

    val MinimalLight = DialSkin(
        id = DialSkinId.MinimalLight,
        displayName = "Minimal Light",
        showFiligree = false,
        plateBase = Color(0xFFF0ECE2),
        plateRimOuter = Color(0xFFDCD5C7),
        plateRimInner = Color(0xFFFAF8F4),
        holeRecess = Color(0xFFE3DDD0),
        holeActiveTint = Color(0xFFCFC7B6),
        holeBorder = Color(0xFFB5AA95),
        filigreeAccent = Color(0xFFA79C86),
        filigreeHighlight = Color(0xFF7D6324),
        numeralColor = Color(0xFF24211C),
        numeralGlowColor = Color(0xFF8C6818),
        numeralGhostColor = Color(0x556D6659),
        centerCapBase = Color(0xFFF7F4EC),
        centerCapRing = Color(0xFF9C8D71),
        magnifierColor = Color(0xFF38332B),
        fingerStopBase = Color(0xFF8F7D56),
        fingerStopHighlight = Color(0xFFC4B084),
        homeBackground = Color(0xFFF8F6F1),
        notepadSurface = Color(0xFFFFFFFF),
        notepadText = Color(0xFF1B1A17),
        notepadHint = Color(0xFF6E685E),
        dividerColor = Color(0xFFD8D1C4),
        recommendedHapticProfile = HapticProfile.Subtle
    )

    fun forId(id: DialSkinId): DialSkin = when (id) {
        DialSkinId.IronAndGold -> IronAndGold
        DialSkinId.MinimalDark -> MinimalDark
        DialSkinId.MinimalLight -> MinimalLight
    }
}

val LocalDialSkin = staticCompositionLocalOf { DialSkins.IronAndGold }

object RotaryTheme {
    val skin: DialSkin
        @Composable
        @ReadOnlyComposable
        get() = LocalDialSkin.current
}
