/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.browser.cards

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class CardColorMode { MATERIAL_YOU, CUSTOM, NEUTRAL }

@Composable
internal fun resolveCardContainerColor(
  mode: CardColorMode,
  hue: Float,
  saturation: Float,
  brightness: Float,
): Color = when (mode) {
  CardColorMode.MATERIAL_YOU -> MaterialTheme.colorScheme.surface
  CardColorMode.CUSTOM -> Color.hsv(
    hue = hue.coerceIn(0f, 360f),
    saturation = saturation.coerceIn(0f, 1f),
    value = brightness.coerceIn(0f, 1f),
  )
  CardColorMode.NEUTRAL -> MaterialTheme.colorScheme.surfaceContainerLow
}
