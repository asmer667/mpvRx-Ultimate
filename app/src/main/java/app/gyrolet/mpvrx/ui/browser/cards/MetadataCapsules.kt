/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.browser.cards

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Shape
import app.gyrolet.mpvrx.ui.theme.AppShapeScale

/** Semantic capsule roles remain independent; their geometry is derived from the selected library. */
enum class MetadataCapsuleKind {
  STATUS, DURATION, RESOLUTION, FRAMERATE, SIZE, DATE, FORMAT, SOURCE, SUBTITLE, PATH, FOLDER_TOTAL,
}

enum class MetadataCapsuleStyle {
  ORIGINAL, SOFT_ROUNDED, PILL_CORNER, CUT_CORNERS, TOP_CUT, SIDE_CUT, NOTCHED, TICKET, SLANTED,
  DOUBLE_STEP, HEXAGONAL, ARCH_TOP, ROUNDED_COMPACT, ROUNDED_WIDE, LOWER_CUT, UPPER_NOTCH,
  DOUBLE_CUT, INSET_FRAME, DIAGONAL_TAB, OFFSET_CORNER, CAPSULE_SIDES, SOFT_HEXAGON,
  CLIPPED_BOTTOM, PAPER_FOLD, ROUND_TOP, ROUND_BOTTOM, LEFT_RAIL, RIGHT_RAIL, DOUBLE_RAIL,
  TOP_RAIL, BOTTOM_RAIL, CORNER_BRACKETS, DIAMOND_CORNERS, OCTAGON, BEVELLED, WAVE_TOP,
  WAVE_BOTTOM, NOTCHED_LEFT, NOTCHED_RIGHT, INWARD_CORNERS, OUTWARD_CORNERS, ASYMMETRIC_SOFT,
  OFFSET_PILL, TAB_TOP_LEFT, TAB_TOP_RIGHT, TAB_BOTTOM_LEFT, TAB_BOTTOM_RIGHT, LAYERED_FRAME,
  SIDE_TAPER, RIBBON_EDGE, RANDOM, AUTO,
}

@Composable
internal fun rememberMetadataCapsuleShape(
  kind: MetadataCapsuleKind,
  selectedStyle: MetadataCapsuleStyle,
): Shape {
  val availableStyles = CardShapeStyle.entries.filterNot {
    it == CardShapeStyle.RANDOM || it == CardShapeStyle.AUTO
  }
  val sessionGeneration = CardShapeSession.generation.intValue
  val resolvedStyle = remember(selectedStyle, kind, sessionGeneration) {
    when (selectedStyle) {
      MetadataCapsuleStyle.RANDOM -> {
        val randomStyles = availableStyles.filterNot { it == CardShapeStyle.ORIGINAL }
        randomStyles[(sessionGeneration + kind.ordinal * 7) % randomStyles.size]
      }
      MetadataCapsuleStyle.ORIGINAL, MetadataCapsuleStyle.AUTO -> {
        // Original/default and Automatic now use a curated, stable geometry per role.
        // This replaces the old plain/random look while keeping the default elegant.
        val automaticName = when (kind) {
          MetadataCapsuleKind.STATUS -> "SOFT_ROUNDED"
          MetadataCapsuleKind.DURATION -> "PILL_CORNER"
          MetadataCapsuleKind.RESOLUTION, MetadataCapsuleKind.FRAMERATE -> "CUT_CORNERS"
          MetadataCapsuleKind.SIZE -> "SOFT_HEXAGON"
          MetadataCapsuleKind.DATE -> "PILL_CORNER"
          else -> "ROUNDED_COMPACT"
        }
        availableStyles.firstOrNull { it.name == automaticName } ?: CardShapeStyle.ORIGINAL
      }
      else -> CardShapeStyle.valueOf(selectedStyle.name)
    }
  }
  val selectedIndex = availableStyles.indexOf(resolvedStyle).coerceAtLeast(0)
  val cardStyleIndex = when (selectedStyle) {
    MetadataCapsuleStyle.ORIGINAL, MetadataCapsuleStyle.AUTO, MetadataCapsuleStyle.RANDOM -> selectedIndex
    else -> (selectedIndex + kind.ordinal * 3) % availableStyles.size
  }
  return rememberCardShape(availableStyles[cardStyleIndex], AppShapeScale.small)
}

/**
 * Capsule colors use a compact, stable accent palette. The active Material surface luminance
 * selects pale glass in light mode and deep glass in dark/AMOLED mode, while source colors keep
 * semantic roles distinct without per-card random color changes.
 */
@Composable
internal fun metadataCapsuleColor(color: Color, opacity: Float): Color {
  // Eight restrained accent families: blue, slate, teal, red, amber, violet,
  // sage and neutral gray. Values are deliberately softened for long browsing.
  val palette = listOf(
    Color(0xFF5279A8), Color(0xFF748293), Color(0xFF4C8C87), Color(0xFFAB6268),
    Color(0xFFB18C52), Color(0xFF8069A8), Color(0xFF668D70), Color(0xFF7C858E),
  )
  val index = color.hashCode().ushr(1).mod(palette.size)
  val accent = palette[index]
  val surfaceLuminance = MaterialTheme.colorScheme.surface.luminance()
  val lightSurface = surfaceLuminance > 0.52f
  // Light theme: pale translucent glass. Dark/AMOLED: deep translucent glass.
  val base = if (lightSurface) {
    Color.hsv(accent.hue(), 0.20f, 0.96f, alpha = 1f)
  } else {
    Color.hsv(accent.hue(), 0.34f, if (surfaceLuminance < 0.08f) 0.25f else 0.32f, alpha = 1f)
  }
  return base.copy(alpha = (opacity.coerceIn(0f, 1f) * if (lightSurface) 0.88f else 0.92f))
}

private fun Color.hue(): Float {
  val hsv = FloatArray(3)
  android.graphics.Color.colorToHSV(toArgb(), hsv)
  return hsv[0]
}
