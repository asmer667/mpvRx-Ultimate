
/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.preferences

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.ui.browser.cards.CardShapeStyle
import app.gyrolet.mpvrx.ui.browser.cards.rememberCardShape

/** Live Material preview uses the same shape resolver as the actual browser cards. */
@Composable
internal fun CardLibraryPreview(
  style: CardShapeStyle,
  folder: Boolean,
) {
  val shape = rememberCardShape(style, MaterialTheme.shapes.large)
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    shape = shape,
    color = if (folder) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor = if (folder) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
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
      app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.SIZE to "1.4 GB",
      app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.RESOLUTION to "2160p",
      app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.FRAMERATE to "60 FPS",
      app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.DATE to "Today",
      app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind.DURATION to "24:18",
    )
    roles.forEach { (kind, label) ->
      Surface(
        shape = app.gyrolet.mpvrx.ui.browser.cards.rememberMetadataCapsuleShape(kind, style),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
      ) {
        Text(label, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
      }
    }
  }
}

@Composable
internal fun FolderIconLibraryPreview(
  style: app.gyrolet.mpvrx.ui.browser.cards.FolderIconStyle,
  containerStyle: app.gyrolet.mpvrx.ui.browser.cards.FolderIconContainerStyle,
) {
  val shape = app.gyrolet.mpvrx.ui.browser.cards.rememberFolderIconContainerShape(containerStyle)
  Surface(
    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    shape = shape,
    color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
  ) {
    androidx.compose.foundation.layout.Box(
      modifier = Modifier.padding(12.dp),
      contentAlignment = Alignment.Center,
    ) {
      app.gyrolet.mpvrx.ui.icons.Icon(
        imageVector = app.gyrolet.mpvrx.ui.browser.cards.rememberFolderIconGlyph(style),
        contentDescription = null,
        modifier = Modifier.size(44.dp),
      )
    }
  }
}
