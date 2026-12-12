/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package app.gyrolet.mpvrx.ui.theme

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import app.gyrolet.mpvrx.R

/** App-wide visual presets. Original delegates to the user's existing theme preferences. */
enum class AppDesignMode(
  @StringRes val titleRes: Int,
  @StringRes val summaryRes: Int,
  val palette: AppTheme?,
  val forceDarkTheme: Boolean?,
  val forceAmoledSurfaces: Boolean = false,
) {
  Original(R.string.design_mode_original, R.string.design_mode_original_summary, null, null),
  Light(R.string.design_mode_light, R.string.design_mode_light_summary, AppTheme.Lavender, false),
  Dark(R.string.design_mode_dark, R.string.design_mode_dark_summary, AppTheme.Violet, true),
  Amoled(
    R.string.design_mode_amoled,
    R.string.design_mode_amoled_summary,
    AppTheme.Ocean,
    true,
    forceAmoledSurfaces = true,
  ),
  Fresh(R.string.design_mode_fresh, R.string.design_mode_fresh_summary, AppTheme.CottonCandy, false),
  Glass(R.string.design_mode_glass, R.string.design_mode_glass_summary, AppTheme.Midnight, true),
}

/** Immutable colors and switches used by shared UI surfaces; media artwork never consumes these. */
@Immutable
data class MpvRxDesignTokens(
  val mode: AppDesignMode,
  val accentStart: Color? = null,
  val accentEnd: Color? = null,
  val glow: Color? = null,
  val glassSurfaceAlpha: Float = 0f,
  val glassBorderAlpha: Float = 0f,
  val glass: Boolean = false,
) {
  companion object {
    fun forMode(mode: AppDesignMode): MpvRxDesignTokens =
      when (mode) {
        AppDesignMode.Original -> MpvRxDesignTokens(mode)
        AppDesignMode.Light ->
          MpvRxDesignTokens(
            mode = mode,
            accentStart = Color(0xFF7546D8),
            accentEnd = Color(0xFF4B92E8),
            glow = Color(0xFF8A63F2),
          )
        AppDesignMode.Dark ->
          MpvRxDesignTokens(
            mode = mode,
            accentStart = Color(0xFFA66CFF),
            accentEnd = Color(0xFFE05AFF),
            glow = Color(0xFF9B5CFF),
          )
        AppDesignMode.Amoled ->
          MpvRxDesignTokens(
            mode = mode,
            accentStart = Color(0xFF00E5C0),
            accentEnd = Color(0xFF82FF3F),
            glow = Color(0xFF00D9C2),
          )
        AppDesignMode.Fresh ->
          MpvRxDesignTokens(
            mode = mode,
            accentStart = Color(0xFFFF5BBE),
            accentEnd = Color(0xFF7E6BFF),
            glow = Color(0xFFDA6BFC),
          )
        AppDesignMode.Glass ->
          MpvRxDesignTokens(
            mode = mode,
            accentStart = Color(0xFF62D7FF),
            accentEnd = Color(0xFFB88BFF),
            glow = Color(0xFF75BFFF),
            glassSurfaceAlpha = 0.34f,
            glassBorderAlpha = 0.48f,
            glass = true,
          )
      }
  }
}

val LocalMpvRxDesignTokens =
  staticCompositionLocalOf {
    MpvRxDesignTokens.forMode(AppDesignMode.Original)
  }
