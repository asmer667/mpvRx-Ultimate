/* SPDX-License-Identifier: AGPL-3.0-or-later */
package app.gyrolet.mpvrx.ui.preferences

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.weight
import androidx.compose.ui.window.Dialog
import app.gyrolet.mpvrx.ui.browser.cards.CardShapeStyle
import app.gyrolet.mpvrx.ui.browser.cards.FolderIconStyle
import app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleKind
import app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleStyle
import app.gyrolet.mpvrx.ui.browser.cards.rememberMetadataCapsuleShape
import app.gyrolet.mpvrx.ui.browser.cards.rememberCardShape
import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons

/** A visual shape chooser: every entry is rendered using the same shape resolver as real cards. */
@Composable
internal fun CardShapeLibraryPicker(
  title: String,
  selected: CardShapeStyle,
  folder: Boolean,
  onSelected: (CardShapeStyle) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  val label = selected.name.toReadableStyleName()
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clickable { expanded = true },
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      ShapeSwatch(style = selected, folder = folder, modifier = Modifier.weight(1f).padding(start = 18.dp))
    }
  }
  if (expanded) {
    Dialog(onDismissRequest = { expanded = false }) {
      Surface(
        modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(title, style = MaterialTheme.typography.titleLarge)
          Text("اختر الشكل من المعاينات الحقيقية", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).heightIn(min = 220.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(CardShapeStyle.entries.toList(), key = { it.name }) { style ->
              val selectedNow = style == selected
              Column(
                modifier = Modifier
                  .clip(RoundedCornerShape(16.dp))
                  .background(if (selectedNow) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                  .border(1.dp, if (selectedNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                  .clickable {
                    onSelected(style)
                    expanded = false
                  }
                  .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                ShapeSwatch(style = style, folder = folder, modifier = Modifier.fillMaxWidth())
                Text(style.name.toReadableStyleName(), style = MaterialTheme.typography.labelSmall, maxLines = 1)
              }
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(onClick = { expanded = false }) { Text("إغلاق") }
          }
        }
      }
    }
  }
}

@Composable
private fun ShapeSwatch(style: CardShapeStyle, folder: Boolean, modifier: Modifier = Modifier) {
  val shape = rememberCardShape(style, RoundedCornerShape(16.dp))
  Surface(
    modifier = modifier.height(48.dp),
    shape = shape,
    color = if (folder) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
    contentColor = if (folder) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(if (folder) "▰  Folder" else "▶  Video", style = MaterialTheme.typography.labelMedium)
    }
  }
}

@Composable
internal fun FolderIconLibraryPicker(
  title: String,
  selected: FolderIconStyle,
  onSelected: (FolderIconStyle) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clickable { expanded = true },
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(if (selected.ordinal % 2 == 0) "مجلد مفتوح" else "مجلد مغلق", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      Icon(imageVector = Icons.RoundedFilled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.height(36.dp))
    }
  }
  if (expanded) {
    Dialog(onDismissRequest = { expanded = false }) {
      Surface(modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(title, style = MaterialTheme.typography.titleLarge)
          LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f).heightIn(min = 220.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(FolderIconStyle.entries.toList(), key = { it.name }) { style ->
              val selectedNow = style == selected
              Column(
                modifier = Modifier
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (selectedNow) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                  .border(1.dp, if (selectedNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                  .clickable { onSelected(style); expanded = false }
                  .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(imageVector = Icons.RoundedFilled.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.height(34.dp))
                Text(if (style.ordinal % 2 == 0) "مجلد مفتوح" else "مجلد مغلق", style = MaterialTheme.typography.labelSmall, maxLines = 2)
              }
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(onClick = { expanded = false }) { Text("إغلاق") }
          }
        }
      }
    }
  }
}

@Composable
internal fun MetadataCapsuleShapePicker(
  title: String,
  selected: MetadataCapsuleStyle,
  onSelected: (MetadataCapsuleStyle) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clickable { expanded = true },
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(selected.name.toReadableStyleName(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      Surface(
        shape = rememberMetadataCapsuleShape(MetadataCapsuleKind.STATUS, selected),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
      ) { Text("معاينة", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall) }
    }
  }
  if (expanded) {
    Dialog(onDismissRequest = { expanded = false }) {
      Surface(
        modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(title, style = MaterialTheme.typography.titleLarge)
          Text("15 شكلًا هندسيًا متناسقًا، مع وضع تلقائي", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).heightIn(min = 220.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(CAPSULE_SHAPE_OPTIONS, key = { it.name }) { style ->
              val selectedNow = style == selected
              Surface(
                modifier = Modifier.fillMaxWidth().clickable { onSelected(style) },
                shape = RoundedCornerShape(14.dp),
                color = if (selectedNow) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, if (selectedNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Surface(
                    shape = rememberMetadataCapsuleShape(MetadataCapsuleKind.SIZE, style),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                  ) { Text("1.4 GB", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall) }
                  Text(style.name.toReadableStyleName(), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
              }
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${CAPSULE_SHAPE_OPTIONS.size} / 15", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { expanded = false }) { Text("تم") }
          }
        }
      }
    }
  }
}

private val CAPSULE_SHAPE_OPTIONS = listOf(
  MetadataCapsuleStyle.AUTO,
  MetadataCapsuleStyle.SOFT_ROUNDED,
  MetadataCapsuleStyle.PILL_CORNER,
  MetadataCapsuleStyle.CUT_CORNERS,
  MetadataCapsuleStyle.TOP_CUT,
  MetadataCapsuleStyle.NOTCHED,
  MetadataCapsuleStyle.TICKET,
  MetadataCapsuleStyle.SLANTED,
  MetadataCapsuleStyle.ROUNDED_COMPACT,
  MetadataCapsuleStyle.OFFSET_PILL,
  MetadataCapsuleStyle.SOFT_HEXAGON,
  MetadataCapsuleStyle.OCTAGON,
  MetadataCapsuleStyle.BEVELLED,
  MetadataCapsuleStyle.CORNER_BRACKETS,
  MetadataCapsuleStyle.ASYMMETRIC_SOFT,
)

private fun String.toReadableStyleName(): String =
  lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
