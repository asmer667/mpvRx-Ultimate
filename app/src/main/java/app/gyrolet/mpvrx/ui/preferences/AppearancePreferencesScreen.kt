/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package app.gyrolet.mpvrx.ui.preferences

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.window.Dialog
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.domain.thumbnail.ThumbnailRepository
import app.gyrolet.mpvrx.preferences.AppearancePreferences
import app.gyrolet.mpvrx.ui.browser.cards.CardColorMode
import app.gyrolet.mpvrx.ui.browser.cards.FolderIconContainerStyle
import app.gyrolet.mpvrx.ui.browser.cards.MetadataCapsuleStyle
import app.gyrolet.mpvrx.ui.browser.components.BrowserBarStyle
import app.gyrolet.mpvrx.preferences.BrowserPreferences
import app.gyrolet.mpvrx.preferences.GesturePreferences
import app.gyrolet.mpvrx.preferences.MultiChoiceSegmentedButton
import app.gyrolet.mpvrx.preferences.PlayerPreferences
import app.gyrolet.mpvrx.preferences.ThumbnailGenerator
import app.gyrolet.mpvrx.preferences.ThumbnailMode
import app.gyrolet.mpvrx.preferences.TreeFlattenDepth
import app.gyrolet.mpvrx.preferences.preference.collectAsState
import app.gyrolet.mpvrx.presentation.components.ConfirmDialog
import app.gyrolet.mpvrx.ui.components.AppToastType
import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons
import app.gyrolet.mpvrx.ui.player.ControlsAnimationStyle
import app.gyrolet.mpvrx.ui.player.NavigationAnimStyle
import app.gyrolet.mpvrx.ui.player.VideoOpenAnimation
import app.gyrolet.mpvrx.ui.preferences.components.PreferenceAction
import app.gyrolet.mpvrx.ui.preferences.components.RestartRequiredDialog
import app.gyrolet.mpvrx.ui.preferences.components.SwitchPreference
import app.gyrolet.mpvrx.ui.preferences.components.ThemePicker
import app.gyrolet.mpvrx.ui.theme.CustomThemeDefinition
import app.gyrolet.mpvrx.ui.theme.DarkMode
import app.gyrolet.mpvrx.ui.theme.LocalThemeTransitionState
import app.gyrolet.mpvrx.ui.theme.WALLPAPER_DERIVED_THEME_NAME
import app.gyrolet.mpvrx.ui.utils.LocalBackStack
import app.gyrolet.mpvrx.ui.utils.navigateTo
import app.gyrolet.mpvrx.ui.utils.popSafely
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import kotlin.math.roundToInt
import app.gyrolet.mpvrx.ui.components.AppToast as Toast
import app.gyrolet.mpvrx.ui.preferences.components.AppListPreference as ListPreference
import app.gyrolet.mpvrx.ui.preferences.components.AppPreference as Preference
import app.gyrolet.mpvrx.ui.preferences.components.AppSliderPreference as SliderPreference

@Serializable
object AppearancePreferencesScreen : ScrollableSettingsScreen {
  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val context = LocalContext.current
    val preferences = koinInject<AppearancePreferences>()
    val browserPreferences = koinInject<BrowserPreferences>()
    val gesturePreferences = koinInject<GesturePreferences>()
    val playerPreferences = koinInject<PlayerPreferences>()
    val thumbnailRepository = koinInject<ThumbnailRepository>()
    val television =
      app.gyrolet.mpvrx.ui.tv
        .isTelevision()
    val backstack = LocalBackStack.current
    val scope = rememberCoroutineScope()
    val systemDarkTheme = isSystemInDarkTheme()
    val themeTransition = LocalThemeTransitionState.current

    val darkMode by preferences.darkMode.collectAsState()
    val appTheme by preferences.appTheme.collectAsState()
    val customTheme by preferences.customTheme.collectAsState()
    val selectedCustomThemeName by preferences.selectedCustomThemeName.collectAsState()
    val customWallpaperUri by preferences.customWallpaperUri.collectAsState()
    var changingThumbnailGenerator by remember { mutableStateOf(false) }
    var pendingThumbnailMode by remember { mutableStateOf<ThumbnailMode?>(null) }
    var pendingAppUiScale by remember { mutableStateOf<Float?>(null) }
    var isThemeSectionExpanded by rememberSaveable { mutableStateOf(true) }
    val searchTarget by SettingsSearchNavigation.target.collectAsState()
    LaunchedEffect(searchTarget) {
      if (searchTarget?.screen == AppearancePreferencesScreen) isThemeSectionExpanded = true
    }
    var isAppFontSheetOpen by rememberSaveable { mutableStateOf(false) }
    val backgroundType by preferences.backgroundType.collectAsState()
    val storedThumbnailMode by browserPreferences.thumbnailMode.collectAsState()
    val thumbnailGenerator by browserPreferences.thumbnailGenerator.collectAsState()
    val thumbnailFramePosition by browserPreferences.thumbnailFramePosition.collectAsState()
    val dualPaneForTablet by browserPreferences.dualPaneForTablet.collectAsState()
    val treeFlattenDepth by browserPreferences.treeFlattenDepth.collectAsState()
    val thumbnailCacheClearedMessage = stringResource(R.string.pref_thumbnail_cache_cleared)

    val thumbnailMode = storedThumbnailMode
    val customThemes = remember(customTheme) { CustomThemeDefinition.parseCollection(customTheme) }
    val selectedCustomTheme = customThemes.firstOrNull { it.name == selectedCustomThemeName }
    // The wallpaper-derived theme is managed from the wallpaper editor, so it's hidden from the picker.
    val pickerThemes = remember(customThemes) { customThemes.filterNot { it.name == WALLPAPER_DERIVED_THEME_NAME } }
    val selectedThemeLabel =
      if (selectedCustomTheme?.name == WALLPAPER_DERIVED_THEME_NAME) {
        stringResource(R.string.pref_appearance_custom_wallpaper_title)
      } else {
        selectedCustomTheme?.name ?: stringResource(appTheme.titleRes)
      }

    // Determine if we're in dark mode for theme preview
    val isDarkMode =
      when (darkMode) {
        DarkMode.Dark -> true
        DarkMode.Light -> false
        DarkMode.System -> systemDarkTheme
      }

    if (pendingThumbnailMode != null) {
      ConfirmDialog(
        title = stringResource(R.string.pref_appearance_thumbnail_generation_change_title),
        subtitle = stringResource(R.string.pref_appearance_thumbnail_generation_change_summary),
        onConfirm = {
          val selectedMode = pendingThumbnailMode
          pendingThumbnailMode = null
          if (selectedMode != null) {
            browserPreferences.thumbnailMode.set(selectedMode)
            scope.launch {
              val result =
                withContext(Dispatchers.IO) {
                  runCatching { thumbnailRepository.clearThumbnailCache() }
                }
              result
                .onSuccess {
                  Toast
                    .makeText(
                      context,
                      thumbnailCacheClearedMessage,
                      Toast.LENGTH_SHORT,
                    ).show()
                }.onFailure { error ->
                  Toast
                    .makeText(
                      context,
                      context.resources.getString(
                        R.string.pref_thumbnail_cache_clear_failed,
                        error.message ?: "Unknown error",
                      ),
                      Toast.LENGTH_LONG,
                    ).show()
                }
            }
          }
        },
        onCancel = { pendingThumbnailMode = null },
      )
    }

    pendingAppUiScale?.let { scale ->
      RestartRequiredDialog(
        title = stringResource(R.string.pref_appearance_ui_scale_restart_title),
        message =
          stringResource(
            R.string.pref_appearance_ui_scale_restart_message,
            (scale * 100).roundToInt(),
          ),
        confirmLabel = stringResource(R.string.pref_appearance_ui_scale_restart_now),
        onDismiss = { pendingAppUiScale = null },
        onConfirm = {
          pendingAppUiScale = null
          preferences.appUiScale.set(scale)
          (context as? Activity)?.recreate()
        },
      )
    }

    if (isAppFontSheetOpen) {
      GoogleFontsSheet(
        preferences = preferences,
        onDismiss = { isAppFontSheetOpen = false },
      )
    }

    Scaffold(
      topBar = {
        SettingsTopAppBar(
          title = stringResource(R.string.pref_appearance_title),
          onBack = { backstack.popSafely() },
        )
      },
    ) { padding ->
      ProvideExpressivePreferenceLocals {
        val (settingsListState, settingsHighlight) =
          rememberSettingsSearchList(AppearancePreferencesScreen, MaterialTheme.colorScheme.primary)
        LazyColumn(
          state = settingsListState,
          contentPadding = settingsContentPadding(),
          modifier =
            Modifier
              .fillMaxSize()
              .padding(padding)
              .then(settingsHighlight),
        ) {
          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.First,
              title = stringResource(id = R.string.pref_appearance_category_theme),
              modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_title),
            )
          }

          item {
            // Leave previews off a painted panel; only the actual preference controls
            // belong to the per-item connected background group.
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .settingsSearchTarget(R.string.pref_appearance_category_theme)
                    .clickable { isThemeSectionExpanded = !isThemeSectionExpanded }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = stringResource(id = R.string.pref_appearance_category_theme),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "${stringResource(darkMode.titleRes)} · $selectedThemeLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                  )
                }
                Icon(
                  imageVector =
                    if (isThemeSectionExpanded) {
                      Icons.RoundedFilled.ExpandLess
                    } else {
                      Icons.RoundedFilled.ExpandMore
                    },
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              AnimatedVisibility(visible = isThemeSectionExpanded) {
                Column {
                  PreferenceDivider()

                  Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    MultiChoiceSegmentedButton(
                      choices =
                        DarkMode.entries
                          .map {
                            stringResource(
                              it.titleRes,
                            )
                          }.toImmutableList(),
                      selectedIndices = persistentListOf(DarkMode.entries.indexOf(darkMode)),
                      onClick = { index, position ->
                        if (themeTransition?.isAnimating != true) {
                          themeTransition?.startTransition(position)
                          scope.launch {
                            delay(50)
                            preferences.darkMode.set(DarkMode.entries[index])
                          }
                        }
                      },
                    )
                  }

                  PreferenceDivider()

                  val amoledMode by preferences.amoledMode.collectAsState()
                  ThemePicker(
                    currentTheme = appTheme,
                    customThemes = pickerThemes,
                    selectedCustomThemeName = selectedCustomThemeName,
                    isDarkMode = isDarkMode,
                    amoledMode = amoledMode,
                    onThemeSelected = { theme, position ->
                      if ((theme != appTheme || selectedCustomThemeName.isNotBlank()) &&
                        themeTransition?.isAnimating != true
                      ) {
                        themeTransition?.startTransition(position)
                        scope.launch {
                          delay(50)
                          preferences.appTheme.set(theme)
                          preferences.selectedCustomThemeName.set("")
                        }
                      }
                    },
                    onAddCustomTheme = { backstack.navigateTo(CustomThemeEditorScreen()) },
                    onCustomThemeSelected = { theme, position ->
                      if (theme.name != selectedCustomThemeName && themeTransition?.isAnimating != true) {
                        themeTransition?.startTransition(position)
                        scope.launch {
                          delay(50)
                          preferences.selectedCustomThemeName.set(theme.name)
                        }
                      }
                    },
                    onEditCustomTheme = { name -> backstack.navigateTo(CustomThemeEditorScreen(name)) },
                    onDeleteCustomTheme = { name ->
                      val remainingThemes = customThemes.filterNot { it.name == name }
                      preferences.customTheme.set(CustomThemeDefinition.serializeCollection(remainingThemes))
                      if (selectedCustomThemeName == name) preferences.selectedCustomThemeName.set("")
                    },
                    modifier = Modifier.padding(vertical = 8.dp),
                  )

                  PreferenceDivider()

                  WallpaperPreferenceCard(
                    modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_custom_wallpaper_title),
                    wallpaperUri = customWallpaperUri,
                    onClick = { backstack.navigateTo(WallpaperEditorScreen()) },
                  )

                  PreferenceCard {
                    DevicePreference(R.string.pref_app_icon_title) {
                      ExpressivePreferenceItem {
                        Preference(
                          modifier = Modifier.settingsSearchTarget(R.string.pref_app_icon_title),
                          title = { Text(stringResource(R.string.pref_app_icon_title)) },
                          summary = {
                            Text(
                              stringResource(R.string.pref_app_icon_summary),
                              color = MaterialTheme.colorScheme.outline,
                            )
                          },
                          onClick = { backstack.navigateTo(AppIconPreferencesScreen) },
                        )
                      }

                      PreferenceDivider()
                    }

                    ExpressivePreferenceItem {
                      Preference(
                        title = { Text(stringResource(R.string.bg_pref_title)) },
                        summary = {
                          Text(
                            stringResource(backgroundType.labelRes),
                            color = MaterialTheme.colorScheme.outline,
                          )
                        },
                        modifier = Modifier.settingsSearchTarget(R.string.bg_pref_title),
                        onClick = { backstack.navigateTo(BackgroundAnimationPreferencesScreen) },
                      )
                    }

                    PreferenceDivider()

                    SwitchPreference(
                      modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_amoled_mode_title),
                      value = amoledMode,
                      onValueChange = { newValue ->
                        if (themeTransition?.isAnimating != true) {
                          themeTransition?.startTransition(
                            androidx.compose.ui.geometry.Offset.Zero,
                          )
                          scope.launch {
                            delay(50)
                            preferences.amoledMode.set(newValue)
                          }
                        }
                      },
                      title = {
                        Text(
                          text = stringResource(id = R.string.pref_appearance_amoled_mode_title),
                        )
                      },
                      summary = {
                        Text(
                          text =
                            stringResource(
                              id = R.string.pref_appearance_amoled_mode_summary,
                            ),
                          color = MaterialTheme.colorScheme.outline,
                        )
                      },
                      enabled = darkMode != DarkMode.Light,
                    )

                    PreferenceDivider()

                    val useSystemFont by preferences.useSystemFont.collectAsState()
                    val googleFontFamily by preferences.googleFontFamily.collectAsState()
                    val activeFontName =
                      when {
                        useSystemFont -> stringResource(R.string.pref_appearance_system_font_title)
                        googleFontFamily.isNotBlank() -> googleFontFamily
                        else -> stringResource(R.string.app_font_google_sans_flex)
                      }
                    ExpressivePreferenceItem {
                      Preference(
                        modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_app_font_title),
                        title = { Text(stringResource(R.string.pref_appearance_app_font_title)) },
                        summary = {
                          Text(
                            text = stringResource(R.string.pref_appearance_app_font_summary, activeFontName),
                            color = MaterialTheme.colorScheme.outline,
                          )
                        },
                        onClick = { isAppFontSheetOpen = true },
                        action = PreferenceAction.Dialog,
                      )
                    }

                    PreferenceDivider()

                    val appUiScale by preferences.appUiScale.collectAsState()
                    ExpressivePreferenceItem {
                      SliderPreference(
                        modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_ui_scale_title),
                        value = pendingAppUiScale ?: appUiScale,
                        onValueChange = { pendingAppUiScale = it },
                        title = {
                          Text(stringResource(R.string.pref_appearance_ui_scale_title))
                        },
                        valueRange = 0.5f..1.5f,
                        valueSteps = 19,
                        summary = {
                          Text(
                            stringResource(
                              R.string.pref_appearance_ui_scale_summary,
                              ((pendingAppUiScale ?: appUiScale) * 100).roundToInt(),
                            ),
                            color = MaterialTheme.colorScheme.outline,
                          )
                        },
                        onSliderValueChange = { pendingAppUiScale = it },
                        sliderValue = pendingAppUiScale ?: appUiScale,
                      )
                    }
                  }
                }
              }
            }
          }

          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Middle,
              title = stringResource(id = R.string.pref_appearance_category_file_browser),
            )
          }

          item {
            ExpressivePreferenceGroup {
              // Scoped storage (the Play Store build) never deletes folders, so it has no folder-delete mode.
              val showDeleteFolderMode = !app.gyrolet.mpvrx.BuildConfig.SCOPED_STORAGE_ONLY
              val itemCount = if (showDeleteFolderMode) 6 else 5
              val showUnplayedOldVideoLabel by preferences.showUnplayedOldVideoLabel.collectAsState()
              SwitchPreference(
                modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_show_unplayed_old_video_label_title),
                value = showUnplayedOldVideoLabel,
                onValueChange = { preferences.showUnplayedOldVideoLabel.set(it) },
                title = {
                  Text(
                    text =
                      stringResource(
                        id = R.string.pref_appearance_show_unplayed_old_video_label_title,
                      ),
                  )
                },
                summary = {
                  Text(
                    text =
                      stringResource(
                        id = R.string.pref_appearance_show_unplayed_old_video_label_summary,
                      ),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
                groupIndex = 0,
                groupSize = itemCount,
              )

              val unplayedOldVideoDays by preferences.unplayedOldVideoDays.collectAsState()
              ExpressivePreferenceTile(index = 1, itemCount = itemCount) {
                SliderPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_unplayed_old_video_days_title),
                  value = unplayedOldVideoDays.toFloat(),
                  onValueChange = { preferences.unplayedOldVideoDays.set(it.roundToInt()) },
                  title = {
                    Text(
                      text = stringResource(id = R.string.pref_appearance_unplayed_old_video_days_title),
                    )
                  },
                  valueRange = 0f..30f,
                  valueSteps = 29,
                  summary = {
                    Text(
                      text =
                        if (unplayedOldVideoDays == 0) {
                          "Unlimited — NEW stays until the watched threshold is reached"
                        } else {
                          stringResource(
                            id = R.string.pref_appearance_unplayed_old_video_days_summary,
                            unplayedOldVideoDays,
                          )
                        },
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  onSliderValueChange = { preferences.unplayedOldVideoDays.set(it.roundToInt()) },
                  sliderValue = unplayedOldVideoDays.toFloat(),
                  enabled = showUnplayedOldVideoLabel,
                )
              }

              val autoScrollToLastPlayed by browserPreferences.autoScrollToLastPlayed.collectAsState()
              SwitchPreference(
                modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_auto_scroll_title),
                value = autoScrollToLastPlayed,
                onValueChange = { browserPreferences.autoScrollToLastPlayed.set(it) },
                title = {
                  Text(text = stringResource(R.string.pref_appearance_auto_scroll_title))
                },
                summary = {
                  Text(
                    text = stringResource(R.string.pref_appearance_auto_scroll_summary),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
                groupIndex = 2,
                groupSize = itemCount,
              )

              ExpressivePreferenceTile(index = 3, itemCount = itemCount) {
                ListPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_tree_flatten_depth_title),
                  value = treeFlattenDepth,
                  onValueChange = browserPreferences.treeFlattenDepth::set,
                  values = TreeFlattenDepth.entries,
                  valueToText = { AnnotatedString(it.displayName) },
                  title = { Text(stringResource(R.string.pref_tree_flatten_depth_title)) },
                  summary = {
                    Text(
                      stringResource(
                        R.string.pref_tree_flatten_depth_summary,
                        treeFlattenDepth.displayName,
                      ),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                )
              }

              SwitchPreference(
                modifier = Modifier.settingsSearchTarget(R.string.ui_dual_pane_view),
                value = dualPaneForTablet,
                onValueChange = { browserPreferences.dualPaneForTablet.set(it) },
                title = {
                  Text(
                    text =
                      androidx.compose.ui.res.stringResource(
                        app.gyrolet.mpvrx.R.string.ui_dual_pane_view,
                      ),
                  )
                },
                summary = {
                  Text(
                    text =
                      androidx.compose.ui.res.stringResource(
                        app.gyrolet.mpvrx.R.string.ui_enable_dual_pane_layout_on_tablets_in_folder_view,
                      ),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
                groupIndex = 4,
                groupSize = itemCount,
              )

              if (showDeleteFolderMode) {
                val deleteFolderAllContents by browserPreferences.deleteFolderAllContents.collectAsState()
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.ui_delete_folder_all_contents),
                  value = deleteFolderAllContents,
                  onValueChange = { browserPreferences.deleteFolderAllContents.set(it) },
                  title = {
                    Text(
                      androidx.compose.ui.res.stringResource(
                        app.gyrolet.mpvrx.R.string.ui_delete_folder_all_contents,
                      ),
                    )
                  },
                  summary = {
                    Text(
                      text =
                        if (deleteFolderAllContents) {
                          "Deletes entire folder (all files)"
                        } else {
                          "Only media files (audio/video) are deleted"
                        },
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 5,
                  groupSize = itemCount,
                )
              }
            }
          }

          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Middle,
              title = stringResource(R.string.pref_card_design_library),
            )
          }

          item {
            ExpressivePreferenceGroup {
              val videoShape by preferences.videoCardShapeStyle.collectAsState()
              CardShapeLibraryPicker(
                title = stringResource(R.string.pref_video_card_shape),
                selected = videoShape,
                folder = false,
                onSelected = preferences.videoCardShapeStyle::set,
              )
              val videoColorMode by preferences.videoCardColorMode.collectAsState()
              val videoHue by preferences.videoCardHue.collectAsState()
              val videoSaturation by preferences.videoCardSaturation.collectAsState()
              val videoBrightness by preferences.videoCardBrightness.collectAsState()
              val videoOpacity by preferences.videoCardSurfaceOpacity.collectAsState()
              CardLibraryPreview(style = videoShape, folder = false, colorMode = videoColorMode, hue = videoHue, saturation = videoSaturation, brightness = videoBrightness, opacity = videoOpacity)
              ListPreference(
                value = videoColorMode,
                onValueChange = preferences.videoCardColorMode::set,
                values = CardColorMode.entries,
                valueToText = { AnnotatedString(it.name.replace('_', ' ').lowercase().replaceFirstChar { c -> c.uppercase() }) },
                title = { Text(stringResource(R.string.pref_video_card_color_mode)) },
              )
              VisualSliderDialogLauncher(
                title = "ضبط بطاقة الفيديو",
                sliders = listOf(
                  VisualSliderItem("درجة اللون", videoHue, 0f..360f, 35, "${videoHue.roundToInt()}°", videoColorMode == CardColorMode.CUSTOM, preferences.videoCardHue::set),
                  VisualSliderItem("التشبع", videoSaturation, 0f..1f, 19, "${(videoSaturation * 100).roundToInt()}%", videoColorMode == CardColorMode.CUSTOM, preferences.videoCardSaturation::set),
                  VisualSliderItem("سطوع البطاقة", videoBrightness, 0f..1f, 19, "${(videoBrightness * 100).roundToInt()}%", videoColorMode == CardColorMode.CUSTOM, preferences.videoCardBrightness::set),
                  VisualSliderItem("شفافية البطاقة", videoOpacity, 0f..1f, 19, "${(videoOpacity * 100).roundToInt()}%", true, preferences.videoCardSurfaceOpacity::set),
                ),
              )
              val folderShape by preferences.folderCardShapeStyle.collectAsState()
              CardShapeLibraryPicker(
                title = stringResource(R.string.pref_folder_card_shape),
                selected = folderShape,
                folder = true,
                onSelected = preferences.folderCardShapeStyle::set,
              )
              val folderColorMode by preferences.folderCardColorMode.collectAsState()
              val folderHue by preferences.folderCardHue.collectAsState()
              val folderSaturation by preferences.folderCardSaturation.collectAsState()
              val folderBrightness by preferences.folderCardBrightness.collectAsState()
              val folderOpacity by preferences.folderCardSurfaceOpacity.collectAsState()
              CardLibraryPreview(style = folderShape, folder = true, colorMode = folderColorMode, hue = folderHue, saturation = folderSaturation, brightness = folderBrightness, opacity = folderOpacity)
              ListPreference(
                value = folderColorMode,
                onValueChange = preferences.folderCardColorMode::set,
                values = CardColorMode.entries,
                valueToText = { AnnotatedString(it.name.replace('_', ' ').lowercase().replaceFirstChar { c -> c.uppercase() }) },
                title = { Text(stringResource(R.string.pref_folder_card_color_mode)) },
              )
              VisualSliderDialogLauncher(
                title = "ضبط بطاقة المجلد",
                sliders = listOf(
                  VisualSliderItem("درجة اللون", folderHue, 0f..360f, 35, "${folderHue.roundToInt()}°", folderColorMode == CardColorMode.CUSTOM, preferences.folderCardHue::set),
                  VisualSliderItem("التشبع", folderSaturation, 0f..1f, 19, "${(folderSaturation * 100).roundToInt()}%", folderColorMode == CardColorMode.CUSTOM, preferences.folderCardSaturation::set),
                  VisualSliderItem("سطوع البطاقة", folderBrightness, 0f..1f, 19, "${(folderBrightness * 100).roundToInt()}%", folderColorMode == CardColorMode.CUSTOM, preferences.folderCardBrightness::set),
                  VisualSliderItem("شفافية البطاقة", folderOpacity, 0f..1f, 19, "${(folderOpacity * 100).roundToInt()}%", true, preferences.folderCardSurfaceOpacity::set),
                ),
              )
              val folderContainerStyle by preferences.folderIconContainerStyle.collectAsState()
              ListPreference(
                value = folderContainerStyle,
                onValueChange = preferences.folderIconContainerStyle::set,
                values = FolderIconContainerStyle.entries,
                valueToText = { AnnotatedString(it.name.replace('_', ' ').lowercase().replaceFirstChar { c -> c.uppercase() }) },
                title = { Text(stringResource(R.string.pref_folder_icon_container)) },
              )
              val folderContainerOpacity by preferences.folderIconContainerOpacity.collectAsState()
              val folderIconStyle by preferences.folderIconStyle.collectAsState()
              FolderIconLibraryPicker(
                title = stringResource(R.string.pref_folder_icon_library),
                selected = folderIconStyle,
                onSelected = preferences.folderIconStyle::set,
              )
              val customFolderIconColor by preferences.folderIconCustomColorEnabled.collectAsState()
              val folderIconHue by preferences.folderIconHue.collectAsState()
              val folderIconSaturation by preferences.folderIconSaturation.collectAsState()
              val folderIconLightness by preferences.folderIconLightness.collectAsState()
              val folderIconOpacity by preferences.folderIconOpacity.collectAsState()
              FolderIconLibraryPreview(style = folderIconStyle, containerStyle = folderContainerStyle, customColorEnabled = customFolderIconColor, hue = folderIconHue, saturation = folderIconSaturation, lightness = folderIconLightness, iconOpacity = folderIconOpacity, containerOpacity = folderContainerOpacity)
              SwitchPreference(
                value = customFolderIconColor,
                onValueChange = preferences.folderIconCustomColorEnabled::set,
                title = { Text(stringResource(R.string.pref_folder_icon_custom_color)) },
              )
              VisualSliderDialogLauncher(
                title = "ضبط أيقونة المجلد",
                sliders = listOf(
                  VisualSliderItem("درجة لون الأيقونة", folderIconHue, 0f..360f, 35, "${folderIconHue.roundToInt()}°", customFolderIconColor, preferences.folderIconHue::set),
                  VisualSliderItem("تشبع الأيقونة", folderIconSaturation, 0f..1f, 19, "${(folderIconSaturation * 100).roundToInt()}%", customFolderIconColor, preferences.folderIconSaturation::set),
                  VisualSliderItem("إضاءة الأيقونة", folderIconLightness, 0f..1f, 19, "${(folderIconLightness * 100).roundToInt()}%", customFolderIconColor, preferences.folderIconLightness::set),
                  VisualSliderItem("شفافية الأيقونة", folderIconOpacity, 0f..1f, 19, "${(folderIconOpacity * 100).roundToInt()}%", true, preferences.folderIconOpacity::set),
                  VisualSliderItem("شفافية الحاوية", folderContainerOpacity, 0f..1f, 19, "${(folderContainerOpacity * 100).roundToInt()}%", true, preferences.folderIconContainerOpacity::set),
                ),
              )
            }
          }

          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Middle,
              title = stringResource(R.string.pref_browser_bars_category),
            )
          }

          item {
            ExpressivePreferenceGroup {
              val topBarStyle by preferences.browserTopBarStyle.collectAsState()
              ListPreference(
                value = topBarStyle,
                onValueChange = preferences.browserTopBarStyle::set,
                values = BrowserBarStyle.entries,
                valueToText = { AnnotatedString(it.name.replace('_', ' ').lowercase().replaceFirstChar { c -> c.uppercase() }) },
                title = { Text(stringResource(R.string.pref_browser_top_bar_style)) },
              )
              BrowserBarLibraryPreview(style = topBarStyle, bottom = false)
              val bottomBarStyle by preferences.browserBottomBarStyle.collectAsState()
              ListPreference(
                value = bottomBarStyle,
                onValueChange = preferences.browserBottomBarStyle::set,
                values = BrowserBarStyle.entries,
                valueToText = { AnnotatedString(it.name.replace('_', ' ').lowercase().replaceFirstChar { c -> c.uppercase() }) },
                title = { Text(stringResource(R.string.pref_browser_bottom_bar_style)) },
              )
              BrowserBarLibraryPreview(style = bottomBarStyle, bottom = true)
            }
          }

          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Middle,
              title = stringResource(R.string.pref_metadata_capsules_category),
            )
          }

          item {
            ExpressivePreferenceGroup {
              val capsuleStyle by preferences.metadataCapsuleStyle.collectAsState()
              MetadataCapsuleShapePicker(
                title = stringResource(R.string.pref_metadata_capsule_library),
                selected = capsuleStyle,
                onSelected = preferences.metadataCapsuleStyle::set,
              )
              MetadataCapsuleLibraryPreview(style = capsuleStyle)
              val capsuleOpacity by preferences.metadataCapsuleOpacity.collectAsState()
              VisualSliderDialogLauncher(
                title = "ضبط كبسولات المعلومات",
                sliders = listOf(
                  VisualSliderItem("شفافية الكبسولات", capsuleOpacity, 0f..1f, 19, "${(capsuleOpacity * 100).roundToInt()}%", true, preferences.metadataCapsuleOpacity::set),
                ),
              )
            }
          }

          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Middle,
              title = stringResource(id = R.string.pref_appearance_category_thumbnails),
            )
          }

          item {
            ExpressivePreferenceGroup {
              val showFramePosition =
                thumbnailGenerator != ThumbnailGenerator.MediaStore && thumbnailMode == ThumbnailMode.FrameAtPosition
              val itemCount = if (showFramePosition) 6 else 5
              val showVideoThumbnails by browserPreferences.showVideoThumbnails.collectAsState()
              SwitchPreference(
                modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_show_video_thumbnails_title),
                value = showVideoThumbnails,
                onValueChange = { browserPreferences.showVideoThumbnails.set(it) },
                title = {
                  Text(
                    text = stringResource(id = R.string.pref_appearance_show_video_thumbnails_title),
                  )
                },
                summary = {
                  Text(
                    text =
                      stringResource(
                        id = R.string.pref_appearance_show_video_thumbnails_summary,
                      ),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
                groupIndex = 0,
                groupSize = itemCount,
              )

              ExpressivePreferenceTile(index = 1, itemCount = itemCount) {
                ListPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_thumbnail_generator_title),
                  value = thumbnailGenerator,
                  onValueChange = { selected ->
                    if (!changingThumbnailGenerator && selected != thumbnailGenerator) {
                      changingThumbnailGenerator = true
                      val progressToast =
                        Toast.loading(
                          context,
                          context.getString(R.string.toast_updating_thumbnail_generator),
                        )
                      scope.launch {
                        try {
                          thumbnailRepository.setThumbnailGenerator(selected)
                          app.gyrolet.mpvrx.ui.player.MediaPlayerWidget
                            .clearArtworkCache()
                          app.gyrolet.mpvrx.ui.player.MediaPlayerWidget
                            .requestUpdate(context)
                          progressToast.update(thumbnailCacheClearedMessage, AppToastType.Success)
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                          progressToast.cancel()
                          throw cancelled
                        } catch (error: Exception) {
                          progressToast.update(
                            context.getString(
                              R.string.pref_thumbnail_cache_clear_failed,
                              error.message ?: "Unknown error",
                            ),
                            AppToastType.Error,
                          )
                        } finally {
                          changingThumbnailGenerator = false
                        }
                      }
                    }
                  },
                  values = ThumbnailGenerator.entries,
                  valueToText = {
                    AnnotatedString(
                      context.getString(
                        when (it) {
                          ThumbnailGenerator.Auto -> R.string.pref_thumbnail_generator_auto
                          ThumbnailGenerator.Native -> R.string.pref_thumbnail_generator_native
                          ThumbnailGenerator.MediaStore -> R.string.pref_thumbnail_generator_mediastore
                        },
                      ),
                    )
                  },
                  title = { Text(stringResource(R.string.pref_appearance_thumbnail_generator_title)) },
                  summary = {
                    Text(
                      text =
                        stringResource(
                          when (thumbnailGenerator) {
                            ThumbnailGenerator.Auto -> R.string.pref_thumbnail_generator_auto_summary
                            ThumbnailGenerator.Native -> R.string.pref_thumbnail_generator_native_summary
                            ThumbnailGenerator.MediaStore -> R.string.pref_thumbnail_generator_mediastore_summary
                          },
                        ),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  enabled = !changingThumbnailGenerator,
                )
              }

              ExpressivePreferenceTile(index = 2, itemCount = itemCount) {
                ListPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_thumbnail_generation_title),
                  value = thumbnailMode,
                  onValueChange = { newMode ->
                    if (newMode != thumbnailMode) {
                      pendingThumbnailMode = newMode
                    }
                  },
                  values = ThumbnailMode.entries,
                  valueToText = { AnnotatedString(it.displayName) },
                  title = {
                    Text(
                      text = stringResource(id = R.string.pref_appearance_thumbnail_generation_title),
                    )
                  },
                  summary = {
                    Text(
                      text =
                        when (thumbnailMode) {
                          ThumbnailMode.FrameAtPosition ->
                            "${thumbnailMode.displayName} (${thumbnailFramePosition.roundToInt()}%)"
                          else -> thumbnailMode.displayName
                        },
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  enabled = showVideoThumbnails && thumbnailGenerator != ThumbnailGenerator.MediaStore,
                )
              }

              if (showFramePosition) {
                ExpressivePreferenceTile(index = 3, itemCount = itemCount) {
                  SliderPreference(
                    value = thumbnailFramePosition,
                    onValueChange = { browserPreferences.thumbnailFramePosition.set(it) },
                    sliderValue = thumbnailFramePosition,
                    onSliderValueChange = { browserPreferences.thumbnailFramePosition.set(it) },
                    title = {
                      Text(
                        text = stringResource(id = R.string.pref_appearance_thumbnail_position_title),
                      )
                    },
                    valueRange = 0f..100f,
                    valueSteps = 99,
                    summary = {
                      Text(
                        text =
                          stringResource(
                            id = R.string.pref_appearance_thumbnail_position_summary,
                            thumbnailFramePosition.roundToInt(),
                          ),
                        color = MaterialTheme.colorScheme.outline,
                      )
                    },
                    enabled = showVideoThumbnails,
                  )
                }
              }

              val tapThumbnailToSelect by gesturePreferences.tapThumbnailToSelect.collectAsState()
              SwitchPreference(
                modifier = Modifier.settingsSearchTarget(R.string.pref_gesture_tap_thumbnail_to_select_title),
                value = tapThumbnailToSelect,
                onValueChange = { gesturePreferences.tapThumbnailToSelect.set(it) },
                title = {
                  Text(
                    text = stringResource(id = R.string.pref_gesture_tap_thumbnail_to_select_title),
                  )
                },
                summary = {
                  Text(
                    text =
                      stringResource(
                        id = R.string.pref_gesture_tap_thumbnail_to_select_summary,
                      ),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
                enabled = showVideoThumbnails,
                groupIndex = if (showFramePosition) 4 else 3,
                groupSize = itemCount,
              )

              val showNetworkThumbnails by preferences.showNetworkThumbnails.collectAsState()
              SwitchPreference(
                modifier = Modifier.settingsSearchTarget(R.string.pref_appearance_show_network_thumbnails_title),
                value = showNetworkThumbnails,
                onValueChange = { preferences.showNetworkThumbnails.set(it) },
                title = {
                  Text(
                    text =
                      stringResource(
                        id = R.string.pref_appearance_show_network_thumbnails_title,
                      ),
                  )
                },
                summary = {
                  Text(
                    text =
                      stringResource(
                        id = R.string.pref_appearance_show_network_thumbnails_summary,
                      ),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
                enabled = showVideoThumbnails,
                groupIndex = itemCount - 1,
                groupSize = itemCount,
              )
            }
          }

          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Middle,
              title = stringResource(R.string.pref_appearance_category_navigation),
            )
          }

          item {
            val showMusicTab by preferences.showMusicTab.collectAsState()
            val showProfileTab by preferences.showProfileTab.collectAsState()
            val showNetworkTab by preferences.showNetworkTab.collectAsState()
            val showJellyfinTab by preferences.showJellyfinTab.collectAsState()
            val savedOrder by preferences.bottomNavigationOrder.collectAsState()
            val names = listOf("HOME", "MUSIC", "NETWORK", "JELLYFIN", "PROFILE")
            val ordered =
              listOf("HOME") +
                (savedOrder.filter { it in names } + names)
                  .distinct()
                  .filterNot { it == "HOME" }
            val tabItems =
              ordered.map { id ->
                when (id) {
                  "HOME" ->
                    ReorderableTabItem(
                      id,
                      stringResource(R.string.pref_nav_home_title),
                      stringResource(R.string.pref_nav_home_summary),
                      true,
                      required = true,
                    )
                  "MUSIC" ->
                    ReorderableTabItem(
                      id,
                      stringResource(R.string.pref_nav_music_title),
                      stringResource(R.string.pref_nav_music_summary),
                      showMusicTab,
                      titleRes = R.string.pref_nav_music_title,
                    )
                  "NETWORK" ->
                    ReorderableTabItem(
                      id,
                      stringResource(R.string.pref_nav_network_title),
                      stringResource(R.string.pref_nav_network_summary),
                      showNetworkTab,
                      titleRes = R.string.pref_nav_network_title,
                    )
                  "JELLYFIN" ->
                    ReorderableTabItem(
                      id,
                      stringResource(R.string.pref_nav_jellyfin_title),
                      stringResource(R.string.pref_nav_jellyfin_summary),
                      showJellyfinTab,
                      titleRes = R.string.pref_nav_jellyfin_title,
                    )
                  else ->
                    ReorderableTabItem(
                      id,
                      stringResource(R.string.pref_nav_profile_title),
                      stringResource(R.string.pref_nav_profile_summary),
                      showProfileTab,
                      titleRes = R.string.pref_nav_profile_title,
                    )
                }
              }
            Column(modifier = Modifier.fillMaxWidth()) {
              ExpressivePreferenceGroup {
                ReorderableTabPreferences(
                  tabs = tabItems,
                  onEnabledChange = { id, enabled ->
                    when (id) {
                      "MUSIC" -> preferences.showMusicTab.set(enabled)
                      "NETWORK" -> preferences.showNetworkTab.set(enabled)
                      "JELLYFIN" -> preferences.showJellyfinTab.set(enabled)
                      "PROFILE" -> preferences.showProfileTab.set(enabled)
                    }
                  },
                  onMove = { id, destination ->
                    if (id != "HOME") {
                      val current = ordered.toMutableList()
                      current.remove(id)
                      current.add(destination.coerceIn(1, current.size), id)
                      preferences.bottomNavigationOrder.set(current)
                    }
                  },
                )
              }
              ProfileLayoutPreferences(preferences)
            }
          }

          if (!television) {
            item {
              PreferenceSectionHeader(
                position = PreferenceSectionPosition.Middle,
                title = stringResource(R.string.pref_nav_actions_section),
              )
            }

            item {
              ExpressivePreferenceGroup {
                val showQuickPlayFab by preferences.showQuickPlayFab.collectAsState()
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_quick_play_fab_title),
                  value = showQuickPlayFab,
                  onValueChange = preferences.showQuickPlayFab::set,
                  title = { Text(text = stringResource(R.string.pref_quick_play_fab_title)) },
                  summary = {
                    Text(
                      text = stringResource(R.string.pref_quick_play_fab_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 0,
                  groupSize = 6,
                )
                val quickPlayFabDirect by preferences.quickPlayFabDirect.collectAsState()
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_quick_play_fab_direct_title),
                  value = quickPlayFabDirect,
                  onValueChange = preferences.quickPlayFabDirect::set,
                  enabled = showQuickPlayFab,
                  title = { Text(text = stringResource(R.string.pref_quick_play_fab_direct_title)) },
                  summary = {
                    Text(
                      text = stringResource(R.string.pref_quick_play_fab_direct_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 1,
                  groupSize = 6,
                )
                val navigationBarGlow by preferences.navigationBarGlow.collectAsState()
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.navbar_glow_title),
                  value = navigationBarGlow,
                  onValueChange = preferences.navigationBarGlow::set,
                  title = { Text(stringResource(R.string.navbar_glow_title)) },
                  summary = {
                    Text(
                      stringResource(R.string.navbar_glow_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 2,
                  groupSize = 6,
                )
                val legacyNavigationBar by preferences.legacyNavigationBar.collectAsState()
                val progressiveNavigationBlur by preferences.progressiveNavigationBlur.collectAsState()
                LaunchedEffect(legacyNavigationBar, progressiveNavigationBlur) {
                  if (legacyNavigationBar && progressiveNavigationBlur) {
                    preferences.progressiveNavigationBlur.set(false)
                  }
                }
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.legacy_navigation_bar_title),
                  value = legacyNavigationBar,
                  onValueChange = { enabled ->
                    preferences.legacyNavigationBar.set(enabled)
                    if (enabled) preferences.progressiveNavigationBlur.set(false)
                  },
                  title = { Text(stringResource(R.string.legacy_navigation_bar_title)) },
                  summary = {
                    Text(
                      stringResource(R.string.legacy_navigation_bar_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 3,
                  groupSize = 6,
                )
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.progressive_navigation_blur_title),
                  value = progressiveNavigationBlur && !legacyNavigationBar,
                  onValueChange = preferences.progressiveNavigationBlur::set,
                  enabled = !legacyNavigationBar,
                  title = { Text(stringResource(R.string.progressive_navigation_blur_title)) },
                  summary = {
                    Text(
                      stringResource(R.string.progressive_navigation_blur_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 4,
                  groupSize = 6,
                )
                val connectedMiniPlayerNavigation by preferences.connectedMiniPlayerNavigation.collectAsState()
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.connected_mini_player_navigation_title),
                  value = connectedMiniPlayerNavigation && !legacyNavigationBar,
                  onValueChange = preferences.connectedMiniPlayerNavigation::set,
                  enabled = !legacyNavigationBar,
                  title = { Text(stringResource(R.string.connected_mini_player_navigation_title)) },
                  summary = {
                    Text(
                      stringResource(R.string.connected_mini_player_navigation_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 5,
                  groupSize = 6,
                )
              }
            }
          } else {
            // Same item count as the phone block above, so later search anchors still line up.
            item {
              PreferenceSectionHeader(
                position = PreferenceSectionPosition.Middle,
                title = stringResource(R.string.pref_nav_actions_section),
              )
            }

            item {
              ExpressivePreferenceGroup {
                val confirmBackToExit by gesturePreferences.confirmBackToExit.collectAsState()
                SwitchPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_tv_double_back_exit_title),
                  value = confirmBackToExit,
                  onValueChange = gesturePreferences.confirmBackToExit::set,
                  title = { Text(stringResource(R.string.pref_tv_double_back_exit_title)) },
                  summary = {
                    Text(
                      stringResource(R.string.pref_tv_double_back_exit_summary),
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                  groupIndex = 0,
                  groupSize = 1,
                )
              }
            }
          }

          // ── Animations ────────────────────────────────────────
          item {
            PreferenceSectionHeader(
              position = PreferenceSectionPosition.Last,
              title = stringResource(R.string.pref_section_animations),
            )
          }

          item {
            ExpressivePreferenceGroup {
              val controlsAnimStyle by playerPreferences.controlsAnimStyle.collectAsState()
              ExpressivePreferenceTile(index = 0, itemCount = 4) {
                ListPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_anim_controls_style_title),
                  value = controlsAnimStyle,
                  onValueChange = playerPreferences.controlsAnimStyle::set,
                  values = ControlsAnimationStyle.entries,
                  valueToText = { AnnotatedString(it.displayName) },
                  title = { Text(stringResource(R.string.pref_anim_controls_style_title)) },
                  summary = {
                    Text(
                      controlsAnimStyle.displayName,
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                )
              }

              val videoOpenAnim by playerPreferences.videoOpenAnimation.collectAsState()
              ExpressivePreferenceTile(index = 1, itemCount = 4) {
                ListPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_anim_video_open_title),
                  value = videoOpenAnim,
                  onValueChange = playerPreferences.videoOpenAnimation::set,
                  values = VideoOpenAnimation.entries,
                  valueToText = { AnnotatedString(it.displayName) },
                  title = { Text(stringResource(R.string.pref_anim_video_open_title)) },
                  summary = {
                    Text(
                      videoOpenAnim.displayName,
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                )
              }

              val appNavStyle by playerPreferences.appNavStyle.collectAsState()
              ExpressivePreferenceTile(index = 2, itemCount = 4) {
                ListPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_anim_screen_nav_style_title),
                  value = appNavStyle,
                  onValueChange = playerPreferences.appNavStyle::set,
                  values = NavigationAnimStyle.entries,
                  valueToText = { AnnotatedString(it.displayName) },
                  title = { Text(stringResource(R.string.pref_anim_screen_nav_style_title)) },
                  summary = {
                    Text(
                      appNavStyle.displayName,
                      color = MaterialTheme.colorScheme.outline,
                    )
                  },
                )
              }

              val animSpeed by playerPreferences.animationSpeed.collectAsState()
              ExpressivePreferenceTile(index = 3, itemCount = 4) {
                SliderPreference(
                  modifier = Modifier.settingsSearchTarget(R.string.pref_anim_speed_title),
                  value = animSpeed,
                  onValueChange = { playerPreferences.animationSpeed.set(it) },
                  title = { Text(stringResource(R.string.pref_anim_speed_title)) },
                  valueRange = 0.25f..2.5f,
                  summary = {
                    val label =
                      when {
                        animSpeed < 0.6f ->
                          stringResource(
                            R.string.pref_anim_speed_very_fast,
                            animSpeed,
                          )
                        animSpeed < 0.9f -> stringResource(R.string.pref_anim_speed_fast, animSpeed)
                        animSpeed < 1.1f -> stringResource(R.string.pref_anim_speed_normal, animSpeed)
                        animSpeed < 1.6f -> stringResource(R.string.pref_anim_speed_slow, animSpeed)
                        else -> stringResource(R.string.pref_anim_speed_very_slow, animSpeed)
                      }
                    Text(label, color = MaterialTheme.colorScheme.outline)
                  },
                  onSliderValueChange = { playerPreferences.animationSpeed.set(it) },
                  sliderValue = animSpeed,
                )
              }
            }
          }
        }
      }
    }
  }
}

/** A single compact entry opens a grouped, scrollable slider sheet with a pinned action footer. */
private data class VisualSliderItem(
  val title: String,
  val value: Float,
  val range: ClosedFloatingPointRange<Float>,
  val steps: Int,
  val valueLabel: String,
  val enabled: Boolean = true,
  val onChange: (Float) -> Unit,
)

@Composable
private fun VisualSliderDialogLauncher(
  title: String,
  sliders: List<VisualSliderItem>,
) {
  var expanded by remember { mutableStateOf(false) }
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp).clickable { expanded = true },
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text("تحكم مجمّع · ${sliders.size} إعدادات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Text("ضبط  ›", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
  }
  if (expanded) {
    Dialog(onDismissRequest = { expanded = false }) {
      Surface(
        modifier = Modifier.fillMaxWidth().heightIn(max = 650.dp),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(title, style = MaterialTheme.typography.titleLarge)
          Text("حرّك المؤشرات داخل هذه النافذة؛ شريط الإغلاق ثابت في الأسفل.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            sliders.forEach { item ->
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(item.title, style = MaterialTheme.typography.titleSmall, color = if (item.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(item.valueLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                  value = item.value.coerceIn(item.range.start, item.range.endInclusive),
                  onValueChange = item.onChange,
                  valueRange = item.range,
                  steps = item.steps,
                  enabled = item.enabled,
                )
              }
            }
          }
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(18.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("تُحفظ التغييرات مباشرة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Button(onClick = { expanded = false }) { Text("تم") }
            }
          }
        }
      }
    }
  }
}
