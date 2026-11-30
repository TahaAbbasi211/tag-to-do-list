package com.tag.routine.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ------------------------------------------------------------------ palette swatches

internal val Violet = Color(0xFF7C6CFF)
internal val VioletDeep = Color(0xFF5B4BE0)
internal val VioletSoft = Color(0xFFA99BFF)

internal val Mint = Color(0xFF3FC9CF)
internal val MintDeep = Color(0xFF0D7C87)

internal val Amber = Color(0xFFFFB65C)
internal val AmberDeep = Color(0xFFB45309)

internal val Coral = Color(0xFFFF7A6B)
internal val CoralDeep = Color(0xFFC2410C)

internal val Rose = Color(0xFFFF6B9D)
internal val RoseDeep = Color(0xFFBE123C)

internal val Sky = Color(0xFF4CC9F0)
internal val SkyDeep = Color(0xFF0369A1)

internal val RoyalPurple = Color(0xFF9C5BFF)
internal val RoyalPurpleDeep = Color(0xFF7A3BEF)

internal val Pink = Color(0xFFFF7AB3)
internal val PinkDeep = Color(0xFFBE185D)

// ------------------------------------------------------------------ v2.4 "Airy" neutrals
//
// The v2.4 redesign replaces the deep gradient hero with a calm, flat canvas:
// a lavender-tinted page, pure-white cards with soft shadows, and one saturated
// brand accent. These values are the literal tokens taken from the design sheet.

/** Page canvas: a barely-there lavender grey. */
internal val AiryBg = Color(0xFFF3F2F7)

/** Card and sheet surface. */
internal val AirySurface = Color(0xFFFFFFFF)

/** Recessed fills such as "Skip" buttons, chips and the selected nav pill. */
internal val AiryFill = Color(0xFFF3F2F7)

/** Raised sections inside a card, alerts and secondary rows. */
internal val AiryFillStrong = Color(0xFFEDECF3)

/** Hairline separators inside cards. */
internal val AiryLine = Color(0xFFE8E6EF)

/** Body text. */
internal val AiryInk = Color(0xFF17161C)

/** Secondary text: times, counts and captions. */
internal val AiryInkMuted = Color(0xFF6E6C79)

/** Brand teal used for primary actions, active nav and emphasis. */
internal val AiryTeal = Color(0xFF0D7C87)
internal val AiryTealBright = Color(0xFF2FC0C7)
internal val AiryTealTint = Color(0xFFE1F0F1)

/** Completion green, in-progress amber, and their soft fills. */
internal val AiryGreen = Color(0xFF2BB673)
internal val AiryGreenTint = Color(0xFFE3F6EC)
internal val AiryOrange = Color(0xFFE5821E)
internal val AiryOrangeTint = Color(0xFFFCEEDF)

// Dark theme counterparts: the same airy logic, inverted onto ink.
internal val NightBg = Color(0xFF0D0E12)
internal val NightSurface = Color(0xFF17181F)
internal val NightSurfaceLowest = Color(0xFF101116)
internal val NightSurfaceLow = Color(0xFF1B1C24)
internal val NightSurfaceContainer = Color(0xFF1F2029)
internal val NightSurfaceHigh = Color(0xFF262832)
internal val NightSurfaceHighest = Color(0xFF2E303C)
internal val NightOutline = Color(0xFF3A3C48)
internal val NightOutlineVariant = Color(0xFF2A2C36)
internal val NightOn = Color(0xFFF3F2F7)
internal val NightOnVariant = Color(0xFFA7A5B3)

// Light theme surfaces (kept in the Material container orders so elevation
// reads correctly everywhere in the app).
internal val DayBg = AiryBg
internal val DaySurface = AirySurface
internal val DaySurfaceLowest = Color(0xFFFFFFFF)
internal val DaySurfaceLow = Color(0xFFFBFAFD)
internal val DaySurfaceContainer = AiryFill
internal val DaySurfaceHigh = AiryFillStrong
internal val DaySurfaceHighest = Color(0xFFE5E3EC)
internal val DayOutline = Color(0xFFDCDAE4)
internal val DayOutlineVariant = AiryLine
internal val DayOn = AiryInk
internal val DayOnVariant = AiryInkMuted

/**
 * Brand colours that sit outside the standard Material colour roles:
 * progress arcs, streak counters, chart tracks and the soft tints used by
 * statusable cards. Everything here is derived from the active palette, so the
 * six palette choices and dynamic colour keep working on the new surface model.
 */
@Immutable
data class TagBrand(
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val ringStart: Color,
    val ringEnd: Color,
    val streak: Color,
    val success: Color,
    val warning: Color = streak,
    val priorityLow: Color,
    val priorityNormal: Color,
    val priorityHigh: Color,
    val chartTrack: Color,
    val gridEmpty: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val cardBorder: Color,
    val isDark: Boolean,
    val auroraColors: List<Color> = listOf(Violet, Mint, Amber),
    /** Soft tint behind a success icon or a completed row. */
    val successSoft: Color = Color(0x1A2BB673),
    /** Soft tint behind a warning badge. */
    val warningSoft: Color = Color(0x1AE5821E),
    /** Recessed neutral fill (secondary buttons, selected chips). */
    val neutralSoft: Color = Color(0xFFF3F2F7),
    /** Empty track of the day-adherence rings. */
    val ringTrack: Color = Color(0xFFE9E7EF),
)

val DarkBrand = TagBrand(
    heroStart = Color(0xFF0F3B40),
    heroMid = Color(0xFF12494F),
    heroEnd = Color(0xFF14303A),
    ringStart = Mint,
    ringEnd = Color(0xFF7BD9DE),
    streak = Amber,
    success = AiryGreen,
    warning = AiryOrange,
    priorityLow = Color(0xFF8A8F9C),
    priorityNormal = Sky,
    priorityHigh = Coral,
    chartTrack = NightOutlineVariant,
    gridEmpty = NightSurfaceContainer,
    onHero = Color(0xFFF8FAFC),
    onHeroMuted = Color(0xFFCBD5E1),
    cardBorder = Color(0x1FFFFFFF),
    isDark = true,
    successSoft = Color(0x262BB673),
    warningSoft = Color(0x26E5821E),
    neutralSoft = NightSurfaceContainer,
    ringTrack = NightSurfaceHigh,
)

val LightBrand = TagBrand(
    heroStart = AiryTeal,
    heroMid = Color(0xFF1499A0),
    heroEnd = Color(0xFF2FC0C7),
    ringStart = AiryTeal,
    ringEnd = AiryTealBright,
    streak = AiryOrange,
    success = AiryGreen,
    warning = AiryOrange,
    priorityLow = Color(0xFF9AA0AE),
    priorityNormal = AiryTeal,
    priorityHigh = Coral,
    chartTrack = Color(0xFFE7E5EE),
    gridEmpty = Color(0xFFF1F0F6),
    onHero = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFD9F1F2),
    cardBorder = Color(0x0D000000),
    isDark = false,
    successSoft = AiryGreenTint,
    warningSoft = AiryOrangeTint,
    neutralSoft = AiryFill,
    ringTrack = Color(0xFFE9E7EF),
)

val LocalTagBrand = staticCompositionLocalOf { DarkBrand }
