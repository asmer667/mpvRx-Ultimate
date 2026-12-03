/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.browser.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import app.gyrolet.mpvrx.ui.browser.cards.CardShapeStyle
import app.gyrolet.mpvrx.ui.browser.cards.CardShapeSession
import app.gyrolet.mpvrx.ui.browser.cards.rememberCardShape

/** Independent style namespace for the browser's top and bottom bars. */
enum class BrowserBarStyle {
  ORIGINAL,
  SOFT_ROUNDED,
  PILL_CORNER,
  CUT_CORNERS,
  TOP_CUT,
  SIDE_CUT,
  NOTCHED,
  TICKET,
  SLANTED,
  DOUBLE_STEP,
  HEXAGONAL,
  ARCH_TOP,
  ROUNDED_COMPACT,
  ROUNDED_WIDE,
  LOWER_CUT,
  UPPER_NOTCH,
  DOUBLE_CUT,
  INSET_FRAME,
  DIAGONAL_TAB,
  OFFSET_CORNER,
  CAPSULE_SIDES,
  SOFT_HEXAGON,
  CLIPPED_BOTTOM,
  PAPER_FOLD,
  ROUND_TOP,
  ROUND_BOTTOM,
  LEFT_RAIL,
  RIGHT_RAIL,
  DOUBLE_RAIL,
  TOP_RAIL,
  BOTTOM_RAIL,
  CORNER_BRACKETS,
  DIAMOND_CORNERS,
  OCTAGON,
  BEVELLED,
  WAVE_TOP,
  WAVE_BOTTOM,
  NOTCHED_LEFT,
  NOTCHED_RIGHT,
  INWARD_CORNERS,
  OUTWARD_CORNERS,
  ASYMMETRIC_SOFT,
  OFFSET_PILL,
  TAB_TOP_LEFT,
  TAB_TOP_RIGHT,
  TAB_BOTTOM_LEFT,
  TAB_BOTTOM_RIGHT,
  LAYERED_FRAME,
  SIDE_TAPER,
  RIBBON_EDGE,
  RANDOM,
  AUTO,
}

@Composable
internal fun rememberBrowserBarShape(style: BrowserBarStyle, original: Shape): Shape {
  val sessionGeneration = CardShapeSession.generation.intValue
  val resolvedStyle = remember(style, sessionGeneration) {
    if (style == BrowserBarStyle.RANDOM) {
      val randomStyles = CardShapeStyle.entries.filterNot { it == CardShapeStyle.ORIGINAL || it == CardShapeStyle.RANDOM || it == CardShapeStyle.AUTO }
      randomStyles[(sessionGeneration + 11) % randomStyles.size]
    } else if (style == BrowserBarStyle.AUTO) {
      CardShapeStyle.ORIGINAL
    } else {
      CardShapeStyle.valueOf(style.name)
    }
  }
  return rememberCardShape(resolvedStyle, original)
}
