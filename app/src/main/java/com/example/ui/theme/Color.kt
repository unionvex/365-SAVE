package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// 365 SAVE — Liquid Glass Black Design System
// Deep obsidian canvas, translucent frosted dark glass planes, crisp white ink,
// soft grey secondary copy, and restrained emerald/lime accent highlights.
val ObsidianBg = Color(0xFF070908)
val CharcoalBg = Color(0xFF0D1110)
val GlassSurface = Color(0xFF141A18)
val GlassSurfaceTranslucent = Color(0xCC141B19)      // ~80% frosted dark glass
val GlassSurfaceElevated = Color(0xFF1B2320)
val GlassNavBg = Color(0xE60B0F0E)                   // ~90% dark glass nav bar
val GlassBorder = Color(0x24FFFFFF)                  // Subtle white rim highlight
val GlassBorderStrong = Color(0x3DFFFFFF)
val GlassEmeraldRim = Color(0x5534D399)              // Subtle emerald edge on focused cards

val InkWhite = Color(0xFFF5F8F6)                     // High-contrast primary text
val InkSoftGrey = Color(0xFFA6B2AC)                  // Readable secondary text
val InkMuted = Color(0xFF7D8983)                     // Tertiary labels (accessible on #0D1110)

val EmeraldAccent = Color(0xFF34D399)                // Primary luminous emerald
val EmeraldSoftTint = Color(0x2234D399)              // Subtle emerald glass wash
val EmeraldDeep = Color(0xFF0F2921)                  // Deep emerald plate
val LimeAccent = Color(0xFFB8F255)                   // High-visibility CTA accent
val LimeSoftTint = Color(0x20B8F255)
val AquaHighlight = Color(0xFF9DEBD8)

val MissedGlassSurface = Color(0x28F07C6E)
val MissedGlassText = Color(0xFFFFA59A)
val FutureGlassSurface = Color(0xFF111614)
val FutureGlassText = Color(0xFF6B7670)
val DangerAccent = Color(0xFFF27D72)
val DangerSurface = Color(0x24F27D72)

val SoftLavender = Color(0xFFC5B6E2)

// Semantic design tokens mapped cleanly for existing components across the app
// so every screen consistently renders in the Liquid Glass Black theme.
val WarmIvory = ObsidianBg                           // Main page canvas (deep black)
val CreamSecondary = GlassSurfaceElevated            // Subtle control tracks & chips
val PureWhite = GlassSurface                         // Card surface (dark glass)
val DeepForest = InkWhite                            // Primary headings & high-contrast ink
val DarkTeal = EmeraldAccent                         // Interactive emerald accent
val FreshTeal = Color(0xFF28B485)                    // Harmonized mid emerald
val SoftAqua = AquaHighlight
val SoftAquaTint = EmeraldSoftTint
val FreshLime = LimeAccent                           // Highlight / primary CTA accent
val FreshLimeTint = LimeSoftTint
val MutedLavender = SoftLavender
val MutedLavenderTint = Color(0x20C5B6E2)
val SoftCoral = Color(0xFFF28B7E)
val SoftCoralTint = Color(0x24F28B7E)
val Charcoal = InkWhite                              // Primary body ink
val MutedGrey = InkSoftGrey                          // Secondary body ink
val MutedText = InkMuted                             // Tertiary label ink
val SoftBorder = GlassBorder                         // Translucent hairline rim

val MissedSurface = MissedGlassSurface
val MissedText = MissedGlassText
val FutureSurface = FutureGlassSurface
val FutureText = FutureGlassText
val SubtleDestructive = DangerAccent
val SubtleDestructiveSurface = DangerSurface

// Legacy aliases used in SettingsScreen
val CreamBg = ObsidianBg
val SageDark = EmeraldAccent
val SagePrimary = FreshTeal
val SageSoft = EmeraldSoftTint
val InkPrimary = InkWhite
val InkSecondary = InkSoftGrey
val LineBorder = GlassBorder
val MutedBg = GlassSurfaceElevated
