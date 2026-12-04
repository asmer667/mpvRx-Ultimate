/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.browser.cards

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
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
      MetadataCapsuleStyle.AUTO -> CardShapeStyle.ORIGINAL
      else -> CardShapeStyle.valueOf(selectedStyle.name)
    }
  }
  val selectedIndex = availableStyles.indexOf(resolvedStyle).coerceAtLeast(0)
  val cardStyleIndex =
    if (selectedStyle == MetadataCapsuleStyle.ORIGINAL || selectedStyle == MetadataCapsuleStyle.AUTO || selectedStyle == MetadataCapsuleStyle.RANDOM) {
      selectedIndex
    } else {
      (selectedIndex + kind.ordinal * 3) % availableStyles.size
    }
  return rememberCardShape(availableStyles[cardStyleIndex], AppShapeScale.small)
}

/**
 * Capsule colors use a compact independent palette instead of inheriting the app theme colors.
 * The foreground generation rotates the palette on each real app return; the source color hash
 * only separates semantic roles that already pass different container colors.
 */
internal fun metadataCapsuleColor(color: Color, opacity: Float): Color {
  val generation = CardShapeSession.generation.intValue
  val palette = floatArrayOf(218f, 264f, 188f, 34f, 326f, 146f, 12f, 48f)
  val paletteIndex = (color.hashCode().ushr(1) + generation * 3).mod(palette.size)
  val alpha = (color.alpha * opacity.coerceIn(0f, 1f)).coerceIn(0f, 1f)
  return Color.hsv(
    hue = palette[paletteIndex],
    saturation = 0.58f,
    value = 0.76f,
    alpha = alpha,
  )
}

