/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.ui.browser.cards.CardShapeStyle
import app.gyrolet.mpvrx.ui.browser.cards.rememberCardShape

/** Live Material preview uses the same shape resolver as the actual browser cards. */
@Composable
internal fun CardLibraryPreview(
  style: CardShapeStyle,
  folder: Boolean,
  colorMode: app.gyrolet.mpvrx.ui.browser.cards.CardColorMode = app.gyrolet.mpvrx.ui.browser.cards.CardColorMode.MATERIAL_YOU,
  hue: Float = 265f,
  saturation: Float = 0.18f,
  brightness: Float = if (folder) 0.24f else 0.18f,
  opacity: Float = 1f,
) {
  val shape = rememberCardShape(style, MaterialTheme.shapes.large)
  val previewColor = app.gyrolet.mpvrx.ui.browser.cards.resolveCardContainerColor(colorMode, hue, saturation, brightness)
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    shape = shape,
    color = previewColor.copy(alpha = opacity.coerceIn(0f, 1f)),
    contentColor = if (previewColor.luminance() < 0.42f) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color.Black,
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.height(58.dp).padding(horizontal = 18.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(if (folder) "Movies" else "Sample video.mkv", style = MaterialTheme.typography.titleSmall)
        Text(if (folder) "12 videos · 3 new" else "4K HDR · 24 min remaining", style = MaterialTheme.typography.labelSmall)
      }
      Text(if (folder) "▰ 12" else "▶ 4K", style = MaterialTheme.typography.labelMedium)
    }
  }
}

@Composable
internal fun BrowserBarLibraryPreview(
  style: app.gyrolet.mpvrx.ui.browser.components.BrowserBarStyle,
  bottom: Boolean,
) {
  val shape = app.gyrolet.mpvrx.ui.browser.components.rememberBrowserBarShape(style, MaterialTheme.shapes.large)
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    shape = shape,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Row(
      modifier = Modifier.height(52.dp).padding(horizontal = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(if (bottom) "Home     Library     Settings" else "‹     mpvRx", style = MaterialTheme.typography.titleSmall)
      Text(if (bottom) "●  ○  ○" else "⌕   ⋮", style = MaterialTheme.typography.labelLarge)
    }
  }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun MetadataCapsuleLibraryPreview(style: app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleStyle) {
  androidx.compose.foundation.layout.FlowRow(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    val roles = listOf(
      Triple(app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.SIZE, "1.4 GB", MaterialTheme.colorScheme.tertiary),
      Triple(app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.RESOLUTION, "2160p", MaterialTheme.colorScheme.primary),
      Triple(app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.FRAMERATE, "60 FPS", MaterialTheme.colorScheme.secondary),
      Triple(app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.DATE, "Today", MaterialTheme.colorScheme.outline),
      Triple(app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.DURATION, "24:18", MaterialTheme.colorScheme.tertiary),
    )
    roles.forEach { (kind, label, accent) ->
      Surface(
        shape = app.gyrolet.mpvrx.ui.browser.cards.rememberMetadataCapsuleShape(kind, style),
        color = app.gyrolet.mpvrx.ui.browser.cards.metadataCapsuleColor(accent, 0.88f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
        shadowElevation = 2.dp,
      ) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
      }
    }
  }
}

@Composable
internal fun FolderIconLibraryPreview(
  style: app.gyrolet.mpvrx.ui.browser.cards.FolderIconStyle,
  containerStyle: app.gyrolet.mpvrx.ui.browser.cards.FolderIconContainerStyle,
  customColorEnabled: Boolean = false,
  hue: Float = 265f,
  saturation: Float = 0.42f,
  lightness: Float = 0.82f,
  iconOpacity: Float = 1f,
  containerOpacity: Float = 0.18f,
) {
  val shape = app.gyrolet.mpvrx.ui.browser.cards.rememberFolderIconContainerShape(containerStyle)
  val glyphColor = if (customColorEnabled) androidx.compose.ui.graphics.Color.hsv(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f), iconOpacity.coerceIn(0f, 1f)) else MaterialTheme.colorScheme.secondary
  Surface(
    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    shape = shape,
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = containerOpacity.coerceIn(0f, 1f)),
    contentColor = glyphColor,
  ) {
    androidx.compose.foundation.layout.Box(
      modifier = Modifier.padding(12.dp),
      contentAlignment = Alignment.Center,
    ) {
      app.gyrolet.mpvrx.ui.icons.Icon(
        imageVector = app.gyrolet.mpvrx.ui.icons.Icons.RoundedFilled.Folder,
        contentDescription = null,
        modifier = Modifier.size(44.dp),
        tint = glyphColor,
      )
    }
  }
}
