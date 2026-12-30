package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class DamaiThemeId(val key: String, val label: String, val description: String) {
    INDIGO("indigo", "Indigo", "Navy malam & ungu modern"),
    EMERALD("emerald", "Emerald", "Hijau sawit & emas Damai Group"),
    OCEAN("ocean", "Ocean", "Biru samudra & cyan tajam"),
    SLATE("slate", "Slate", "Abu profesional & biru baja"),
}

data class DamaiPalette(
    val id: DamaiThemeId,
    val bgVoid: Color,
    val bgDeep: Color,
    val bgGradientEnd: Color,
    val panel: Color,
    val panelElevated: Color,
    val border: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val positive: Color,
    val warning: Color,
    val negative: Color,
    val negativeContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
)

val IndigoPalette = DamaiPalette(
    id = DamaiThemeId.INDIGO,
    bgVoid = Color(0xFF090B24),
    bgDeep = Color(0xFF0B0E2E),
    bgGradientEnd = Color(0xFF151240),
    panel = Color(0xFF14183E),
    panelElevated = Color(0xFF1C2152),
    border = Color(0xFF2D336B),
    accentPrimary = Color(0xFF6366F1),
    accentSecondary = Color(0xFF8B5CF6),
    accentTertiary = Color(0xFFEAB308),
    positive = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    negative = Color(0xFFF43F5E),
    negativeContainer = Color(0xFF3B1222),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1),
    textMuted = Color(0xFF94A3B8),
)

val EmeraldPalette = DamaiPalette(
    id = DamaiThemeId.EMERALD,
    bgVoid = Color(0xFF04120D),
    bgDeep = Color(0xFF061812),
    bgGradientEnd = Color(0xFF0A291E),
    panel = Color(0xFF0A261C),
    panelElevated = Color(0xFF0E3426),
    border = Color(0xFF1F4E3B),
    accentPrimary = Color(0xFF10B981),
    accentSecondary = Color(0xFFEAB308),
    accentTertiary = Color(0xFF38BDF8),
    positive = Color(0xFF34D399),
    warning = Color(0xFFFACC15),
    negative = Color(0xFFFB7185),
    negativeContainer = Color(0xFF3B1222),
    textPrimary = Color(0xFFF0FDF4),
    textSecondary = Color(0xFFA7F3D0),
    textMuted = Color(0xFF6EE7B7),
)

val OceanPalette = DamaiPalette(
    id = DamaiThemeId.OCEAN,
    bgVoid = Color(0xFF03101D),
    bgDeep = Color(0xFF051627),
    bgGradientEnd = Color(0xFF082F49),
    panel = Color(0xFF0C2A44),
    panelElevated = Color(0xFF103859),
    border = Color(0xFF1E4F75),
    accentPrimary = Color(0xFF0EA5E9),
    accentSecondary = Color(0xFF3B82F6),
    accentTertiary = Color(0xFFF59E0B),
    positive = Color(0xFF10B981),
    warning = Color(0xFFFBBF24),
    negative = Color(0xFFF43F5E),
    negativeContainer = Color(0xFF3B1222),
    textPrimary = Color(0xFFF0F9FF),
    textSecondary = Color(0xFFBAE6FD),
    textMuted = Color(0xFF7DD3FC),
)

val SlatePalette = DamaiPalette(
    id = DamaiThemeId.SLATE,
    bgVoid = Color(0xFF0B1120),
    bgDeep = Color(0xFF0F172A),
    bgGradientEnd = Color(0xFF1E293B),
    panel = Color(0xFF182235),
    panelElevated = Color(0xFF243047),
    border = Color(0xFF334155),
    accentPrimary = Color(0xFF3B82F6),
    accentSecondary = Color(0xFF6366F1),
    accentTertiary = Color(0xFFEAB308),
    positive = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    negative = Color(0xFFF43F5E),
    negativeContainer = Color(0xFF3B1222),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1),
    textMuted = Color(0xFF94A3B8),
)

fun paletteFor(id: DamaiThemeId): DamaiPalette = when (id) {
    DamaiThemeId.INDIGO -> IndigoPalette
    DamaiThemeId.EMERALD -> EmeraldPalette
    DamaiThemeId.OCEAN -> OceanPalette
    DamaiThemeId.SLATE -> SlatePalette
}

fun themeIdFromKey(key: String?): DamaiThemeId =
    DamaiThemeId.entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DamaiThemeId.EMERALD

// Legacy aliases kept so existing components compile cleanly during transition
val IndigoVoid = IndigoPalette.bgVoid
val IndigoDeep = IndigoPalette.bgDeep
val IndigoPanel = IndigoPalette.panel
val IndigoPanelElevated = IndigoPalette.panelElevated
val IndigoBorder = IndigoPalette.border
val IndigoAccent = IndigoPalette.accentPrimary
val VioletAccent = IndigoPalette.accentSecondary
val EmeraldAccent = EmeraldPalette.accentPrimary
val EmeraldSoft = EmeraldPalette.positive
val GoldAccent = Color(0xFFEAB308)
val GoldSoft = Color(0xFFFDE047)
val RoseError = Color(0xFFF43F5E)
val RoseContainer = Color(0xFF3B1222)
val TextPrimary = IndigoPalette.textPrimary
val TextSecondary = IndigoPalette.textSecondary
val TextMuted = IndigoPalette.textMuted
val TextSubtle = Color(0xFF64748B)
