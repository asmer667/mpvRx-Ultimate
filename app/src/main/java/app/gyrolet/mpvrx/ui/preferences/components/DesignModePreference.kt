/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package app.gyrolet.mpvrx.ui.preferences.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.ui.theme.AppDesignMode
import app.gyrolet.mpvrx.ui.theme.MpvRxDesignTokens

@Composable
fun DesignModePreference(
  currentMode: AppDesignMode,
  onModeSelected: (AppDesignMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDialog by rememberSaveable { mutableStateOf(false) }

  AppPreference(
    modifier = modifier,
    title = { Text(stringResource(R.string.pref_appearance_design_mode_title)) },
    summary = {
      Text(
        stringResource(
          R.string.pref_appearance_design_mode_summary,
          stringResource(currentMode.titleRes),
        ),
      )
    },
    onClick = { showDialog = true },
    action = PreferenceAction.Dialog,
  )

  if (showDialog) {
    AlertDialog(
      onDismissRequest = { showDialog = false },
      title = { Text(stringResource(R.string.pref_appearance_design_mode_title)) },
      text = {
        Column(
          modifier =
            Modifier
              .heightIn(max = 420.dp)
              .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.pref_appearance_design_mode_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
          )
          AppDesignMode.entries.forEach { mode ->
            val selected = currentMode == mode
            val tokens = remember(mode) { MpvRxDesignTokens.forMode(mode) }
            val start = tokens.accentStart ?: MaterialTheme.colorScheme.primary
            val end = tokens.accentEnd ?: MaterialTheme.colorScheme.secondary
            Surface(
              onClick = {
                onModeSelected(mode)
                showDialog = false
              },
              modifier = Modifier.fillMaxWidth(),
              shape = MaterialTheme.shapes.large,
              color =
                if (selected) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surfaceContainerLow
                },
              contentColor =
                if (selected) {
                  MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
              border =
                BorderStroke(
                  1.dp,
                  if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.68f)
                  } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                  },
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                RadioButton(selected = selected, onClick = null)
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = stringResource(mode.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = stringResource(mode.summaryRes),
                    style = MaterialTheme.typography.bodySmall,
                    color =
                      if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Box(
                  modifier =
                    Modifier
                      .size(width = 42.dp, height = 24.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(Brush.horizontalGradient(listOf(start, end))),
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showDialog = false }) {
          Text(stringResource(R.string.generic_ok))
        }
      },
    )
  }
}
