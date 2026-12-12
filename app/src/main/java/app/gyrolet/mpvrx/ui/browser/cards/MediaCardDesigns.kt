// SPDX-License-Identifier: AGPL-3.0-or-later

package app.gyrolet.mpvrx.ui.browser.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.ui.theme.AppDesignMode
import app.gyrolet.mpvrx.ui.theme.LocalMpvRxDesignTokens
import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons
import androidx.compose.ui.unit.dp

/** Stable 150-entry library for actual folder and video card outlines and color treatments. */
internal object MediaCardDesigns {
  private val geometryNames =
    listOf("Rounded", "Cut-corner", "Slanted", "Notched", "Tabbed", "Folder", "Side-cut", "Capsule", "Shield", "Hexagon", "Ticket", "Folded", "Bracket", "Organic", "Layered")
  val all: List<MediaCardDesign> =
    List(AppearanceDesignLibrary.DESIGN_COUNT) { index ->
      val shapeIndex = if (index < 50) index % 10 else index
      val paletteIndex = if (index < 50) index / 10 else 10 + ((index - 50) % 140)
      MediaCardDesign(
        id = index,
        title = "${geometryNames[index % geometryNames.size]} ${index / geometryNames.size + 1} · ${AppearanceDesignLibrary.palette(paletteIndex).name}",
        shapeIndex = shapeIndex,
        paletteIndex = paletteIndex,
      )
    }
  val videoAll: List<MediaCardDesign> =
    List(AppearanceDesignLibrary.DESIGN_COUNT) { index ->
      val shapeIndex = if (index < 50) (index % 10 * 3 + 1) % 10 else index
      val paletteIndex = if (index < 50) 4 - index / 10 else 10 + ((index * 37) % 140)
      MediaCardDesign(
        id = index,
        title = "Cinema ${geometryNames[index % geometryNames.size]} ${index / geometryNames.size + 1} · ${AppearanceDesignLibrary.palette(paletteIndex).name}",
        shapeIndex = shapeIndex,
        paletteIndex = paletteIndex,
      )
    }

  fun get(id: Int): MediaCardDesign = all.getOrElse(id.coerceIn(0, AppearanceDesignLibrary.DESIGN_COUNT - 1)) { all.first() }

  fun getVideo(id: Int): MediaCardDesign = videoAll.getOrElse(id.coerceIn(0, AppearanceDesignLibrary.DESIGN_COUNT - 1)) { videoAll.first() }

  fun shape(shapeIndex: Int): Shape = AppearanceDesignLibrary.shape(shapeIndex)

  @Composable
  fun colors(design: MediaCardDesign): CardDesignColors {
    val scheme = MaterialTheme.colorScheme
    val designTokens = LocalMpvRxDesignTokens.current
    val generatedPalette = AppearanceDesignLibrary.palette(design.paletteIndex)
    val paletteAccent =
      when (design.paletteIndex) {
        0 -> scheme.primary
        1 -> scheme.secondary
        2 -> scheme.tertiary
        3 -> scheme.outline
        4 -> scheme.primary
        else -> generatedPalette.primary ?: scheme.primary
      }
    // Original is deliberately the exact legacy path: saved card palettes and theme colors win.
    val accent =
      if (designTokens.mode == AppDesignMode.Original) {
        paletteAccent
      } else {
        designTokens.accentStart ?: paletteAccent
      }
    val container =
      when (design.paletteIndex) {
        0 -> scheme.primaryContainer
        1 -> scheme.secondaryContainer
        2 -> scheme.tertiaryContainer
        3 -> scheme.surfaceContainerHigh
        4 -> scheme.surfaceVariant
        else -> generatedPalette.secondary ?: scheme.surfaceVariant
      }
    val alpha =
      when (design.shapeIndex) {
        2, 9 -> 0.42f
        4 -> 0.10f
        5 -> 0.68f
        else -> 0.24f
      }
    val surface =
      when {
        designTokens.glass -> container.copy(alpha = designTokens.glassSurfaceAlpha.coerceIn(0f, 1f))
        designTokens.mode != AppDesignMode.Original && designTokens.glow != null ->
          lerp(container, designTokens.glow, 0.08f).copy(alpha = alpha)
        else -> container.copy(alpha = alpha)
      }
    val outline =
      when {
        designTokens.glass ->
          lerp(
            designTokens.accentStart ?: accent,
            designTokens.accentEnd ?: accent,
            0.5f,
          ).copy(alpha = designTokens.glassBorderAlpha.coerceIn(0f, 1f))
        designTokens.mode != AppDesignMode.Original ->
          (designTokens.accentEnd ?: accent).copy(alpha = if (design.shapeIndex == 6 || design.shapeIndex == 7) 0.72f else 0.28f)
        else -> accent.copy(alpha = if (design.shapeIndex == 6 || design.shapeIndex == 7) 0.72f else 0.28f)
      }
    return CardDesignColors(
      surface = surface,
      accent = accent,
      outline = outline,
      outlineWidth = if (designTokens.glass) 0.8.dp else if (design.shapeIndex == 6 || design.shapeIndex == 7) 1.5.dp else 0.7.dp,
      mediaShape = shape(design.shapeIndex),
    )
  }
}

internal data class MediaCardDesign(
  val id: Int,
  val title: String,
  val shapeIndex: Int,
  val paletteIndex: Int,
)

internal data class CardDesignColors(
  val surface: Color,
  val accent: Color,
  val outline: Color,
  val outlineWidth: androidx.compose.ui.unit.Dp,
  val mediaShape: Shape,
)

/** Real, scrollable preview library; choosing a tile is staged until Apply is pressed. */
@Composable
internal fun MediaCardDesignDialog(
  title: String,
  selectedId: Int,
  isVideo: Boolean,
  onDismiss: () -> Unit,
  onApply: (Int) -> Unit,
) {
  var pendingId by remember(selectedId) { mutableIntStateOf(selectedId.coerceIn(0, AppearanceDesignLibrary.DESIGN_COUNT - 1)) }
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
          "150 live previews · ${if (isVideo) MediaCardDesigns.getVideo(pendingId).title else MediaCardDesigns.get(pendingId).title}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyVerticalGrid(
          columns = GridCells.Fixed(2),
          modifier = Modifier.fillMaxWidth().height(440.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(if (isVideo) MediaCardDesigns.videoAll else MediaCardDesigns.all, key = MediaCardDesign::id) { design ->
            MediaCardDesignPreview(
              design = design,
              isVideo = isVideo,
              selected = pendingId == design.id,
              onClick = { pendingId = design.id },
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedButton(onClick = onDismiss) { Text(stringResource(R.string.generic_cancel)) }
          Spacer(Modifier.size(8.dp))
          Button(onClick = { onApply(pendingId) }) { Text(stringResource(R.string.pref_card_design_apply)) }
        }
      }
    }
  }
}

@Composable
private fun MediaCardDesignPreview(
  design: MediaCardDesign,
  isVideo: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val colors = MediaCardDesigns.colors(design)
  val shape = MediaCardDesigns.shape(design.shapeIndex)
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(colors.surface)
        .border(if (selected) 2.dp else colors.outlineWidth, if (selected) colors.accent else colors.outline, shape)
        .clickable(onClick = onClick)
        .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().height(62.dp).clip(colors.mediaShape).background(colors.accent.copy(alpha = 0.18f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (isVideo) Icons.RoundedFilled.PlayArrow else Icons.RoundedFilled.Folder,
        contentDescription = null,
        modifier = Modifier.size(28.dp),
        tint = colors.accent,
      )
    }
    Text(if (isVideo) "Sample video" else "Sample folder", style = MaterialTheme.typography.labelMedium, maxLines = 1)
    Text(design.title, style = MaterialTheme.typography.labelSmall, color = colors.accent, maxLines = 1)
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(if (design.shapeIndex == 2) 50.dp else 7.dp),
      color = colors.accent.copy(alpha = 0.16f),
      contentColor = colors.accent,
    ) {
      Text("12 items  ·  03:20", Modifier.padding(horizontal = 6.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall)
    }
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
      Text(if (selected) "Selected" else "Preview")
    }
  }
}
