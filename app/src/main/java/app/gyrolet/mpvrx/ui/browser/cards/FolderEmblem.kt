// SPDX-License-Identifier: AGPL-3.0-or-later

package app.gyrolet.mpvrx.ui.browser.cards

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import app.gyrolet.mpvrx.presentation.components.rememberAssetLogoPainter
import app.gyrolet.mpvrx.ui.icons.AppIcon
import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons
import androidx.compose.runtime.getValue
import app.gyrolet.mpvrx.utils.media.ScopedHiddenFolderScanner
import java.util.Locale

/** A well-known folder and the SVG (assets/folder_icons) drawn faintly over its folder icon. */
internal enum class FolderEmblem(
  asset: String,
) {
  Download("download"),
  Camera("camera"),
  Pictures("image"),
  Movies("movie"),
  Videos("video_library"),
  Tv("live_tv"),
  Music("music_note"),
  Documents("description"),
  Screenshots("screenshot"),
  ScreenRecordings("screen_record"),
  Recordings("mic"),
  Podcasts("podcasts"),
  Notifications("notifications"),
  Alarms("alarm"),
  Ringtones("phone_in_talk"),
  Audiobooks("headphones"),
  Bluetooth("bluetooth"),
  Gifs("gif_box"),
  Wallpapers("wallpaper"),
  Subtitles("subtitles"),
  Share("share"),
  Compressor("compress"),
  Android("android"),
  WhatsApp("whatsapp"),
  Telegram("telegram"),
  Instagram("instagram"),
  Facebook("facebook"),
  Messenger("messenger"),
  Snapchat("snapchat"),
  TikTok("tiktok"),
  X("x"),
  YouTube("youtube"),
  Discord("discord"),
  Reddit("reddit"),
  Signal("signal"),
  Viber("viber"),
  Pinterest("pinterest"),
  Threads("threads"),
  Line("line"),
  WeChat("wechat"),
  Spotify("spotify"),
  Vlc("vlc"),
  NewPipe("newpipe"),
  ;

  val assetPath = "folder_icons/$asset.svg"
}

/**
 * The emblem for a folder's own name, or else for the app folder holding it, so that
 * "WhatsApp Video/Sent" and "Android/media/com.whatsapp/WhatsApp/Media" are marked as WhatsApp too.
 * [path] may be a filesystem path or a Play Store folder grant.
 */
internal fun folderEmblemFor(
  name: String,
  path: String,
): FolderEmblem? {
  val localPath =
    if (path.startsWith("content://")) {
      runCatching { ScopedHiddenFolderScanner.localPathOf(Uri.parse(path)) }.getOrNull()
    } else {
      path
    }
  // Granted folders are named "Parent / Child"; only the folder's own name identifies it.
  val ownName = localPath?.substringAfterLast('/')?.takeIf(String::isNotBlank) ?: name.substringAfterLast(" / ")
  emblemForName(ownName)?.let { return it }
  if (!ownName.equals(name, ignoreCase = true)) emblemForName(name)?.let { return it }
  return localPath
    ?.trimEnd('/')
    ?.split('/')
    ?.dropLast(1)
    ?.asReversed()
    ?.take(MAX_APP_FOLDER_DEPTH)
    ?.firstNotNullOfOrNull(::appEmblemFor)
}

private fun emblemForName(name: String): FolderEmblem? =
  NAMED_FOLDERS[normalizedFolderName(name)] ?: appEmblemFor(name)

private fun appEmblemFor(segment: String): FolderEmblem? {
  APP_PACKAGES[segment.trim().lowercase(Locale.ROOT)]?.let { return it }
  val normalized = normalizedFolderName(segment)
  if (normalized.isEmpty()) return null
  return APP_NAMES[normalized] ?: APP_NAME_PREFIXES.firstOrNull { (prefix, _) -> normalized.startsWith(prefix) }?.second
}

private fun normalizedFolderName(name: String): String = name.lowercase(Locale.ROOT).filter(Char::isLetterOrDigit)

// A subfolder this many levels inside an app folder still belongs to it (Media/WhatsApp Video/Sent).
private const val MAX_APP_FOLDER_DEPTH = 6

private val NAMED_FOLDERS: Map<String, FolderEmblem> =
  buildMap {
    fun add(
      emblem: FolderEmblem,
      vararg names: String,
    ) = names.forEach { put(it, emblem) }
    add(
      FolderEmblem.Download,
      "download",
      "downloads",
      "downloaded",
      "mydownloads",
      "snaptube",
      "vidmate",
      "tubemate",
      "videoder",
      "ytdlnis",
      "seal",
      "adm",
      "idm",
      "1dm",
      "torrent",
      "torrents",
    )
    add(FolderEmblem.Camera, "dcim", "camera", "opencamera", "gcam", "cameraroll", "mpvsnaps", "snapshots")
    add(FolderEmblem.Pictures, "pictures", "picture", "photos", "photo", "images", "image", "gallery")
    add(FolderEmblem.Movies, "movies", "movie", "films", "film")
    add(FolderEmblem.Videos, "videos", "video", "myvideos", "clips", "videoclips")
    add(FolderEmblem.Tv, "tvshows", "tvseries", "series", "shows", "tv")
    add(FolderEmblem.Music, "music", "songs", "audio", "mp3", "mymusic")
    add(FolderEmblem.Documents, "documents", "document", "docs")
    add(FolderEmblem.Screenshots, "screenshots", "screenshot")
    add(
      FolderEmblem.ScreenRecordings,
      "screenrecordings",
      "screenrecording",
      "screenrecorder",
      "screenrecord",
      "screenrecords",
      "screencasts",
      "screencast",
    )
    add(
      FolderEmblem.Recordings,
      "recordings",
      "recording",
      "recorder",
      "soundrecordings",
      "soundrecorder",
      "voicerecorder",
      "voicerecordings",
      "callrecordings",
      "callrecording",
      "callrecorder",
      "voicenotes",
      "audiorecordings",
      "audiorecorder",
    )
    add(FolderEmblem.Podcasts, "podcasts", "podcast")
    add(FolderEmblem.Notifications, "notifications")
    add(FolderEmblem.Alarms, "alarms")
    add(FolderEmblem.Ringtones, "ringtones", "ringtone")
    add(FolderEmblem.Audiobooks, "audiobooks", "audiobook")
    add(FolderEmblem.Bluetooth, "bluetooth")
    add(FolderEmblem.Gifs, "gifs", "gif", "animatedgifs")
    add(FolderEmblem.Wallpapers, "wallpapers", "wallpaper")
    add(FolderEmblem.Subtitles, "subtitles", "subtitle", "subs")
    add(FolderEmblem.Share, "shareit", "xender", "quickshare", "nearbyshare")
    add(FolderEmblem.Compressor, "compressor")
    add(FolderEmblem.Android, "android")
  }

// Android/media and Android/data hold app folders under their package names.
private val APP_PACKAGES: Map<String, FolderEmblem> =
  mapOf(
    "com.whatsapp" to FolderEmblem.WhatsApp,
    "com.whatsapp.w4b" to FolderEmblem.WhatsApp,
    "org.telegram.messenger" to FolderEmblem.Telegram,
    "org.telegram.messenger.web" to FolderEmblem.Telegram,
    "org.telegram.plus" to FolderEmblem.Telegram,
    "org.thunderdog.challegram" to FolderEmblem.Telegram,
    "com.instagram.android" to FolderEmblem.Instagram,
    "com.facebook.katana" to FolderEmblem.Facebook,
    "com.facebook.lite" to FolderEmblem.Facebook,
    "com.facebook.orca" to FolderEmblem.Messenger,
    "com.facebook.mlite" to FolderEmblem.Messenger,
    "com.snapchat.android" to FolderEmblem.Snapchat,
    "com.zhiliaoapp.musically" to FolderEmblem.TikTok,
    "com.ss.android.ugc.trill" to FolderEmblem.TikTok,
    "com.twitter.android" to FolderEmblem.X,
    "com.google.android.youtube" to FolderEmblem.YouTube,
    "com.discord" to FolderEmblem.Discord,
    "com.reddit.frontpage" to FolderEmblem.Reddit,
    "org.thoughtcrime.securesms" to FolderEmblem.Signal,
    "com.viber.voip" to FolderEmblem.Viber,
    "com.pinterest" to FolderEmblem.Pinterest,
    "com.instagram.barcelona" to FolderEmblem.Threads,
    "jp.naver.line.android" to FolderEmblem.Line,
    "com.tencent.mm" to FolderEmblem.WeChat,
    "com.spotify.music" to FolderEmblem.Spotify,
    "org.videolan.vlc" to FolderEmblem.Vlc,
    "org.schabi.newpipe" to FolderEmblem.NewPipe,
  )

// Short or everyday words name an app only when they are the whole folder name.
private val APP_NAMES: Map<String, FolderEmblem> =
  mapOf(
    "signal" to FolderEmblem.Signal,
    "threads" to FolderEmblem.Threads,
    "line" to FolderEmblem.Line,
    "weixin" to FolderEmblem.WeChat,
    "spotify" to FolderEmblem.Spotify,
    "vlc" to FolderEmblem.Vlc,
  )

// "WhatsApp Video", "Telegram Documents", "Instagram Reels"...
private val APP_NAME_PREFIXES: List<Pair<String, FolderEmblem>> =
  listOf(
    "whatsapp" to FolderEmblem.WhatsApp,
    "gbwhatsapp" to FolderEmblem.WhatsApp,
    "telegram" to FolderEmblem.Telegram,
    "instagram" to FolderEmblem.Instagram,
    "facebook" to FolderEmblem.Facebook,
    "messenger" to FolderEmblem.Messenger,
    "snapchat" to FolderEmblem.Snapchat,
    "tiktok" to FolderEmblem.TikTok,
    "twitter" to FolderEmblem.X,
    "youtube" to FolderEmblem.YouTube,
    "discord" to FolderEmblem.Discord,
    "reddit" to FolderEmblem.Reddit,
    "viber" to FolderEmblem.Viber,
    "pinterest" to FolderEmblem.Pinterest,
    "wechat" to FolderEmblem.WeChat,
    "newpipe" to FolderEmblem.NewPipe,
  )


internal fun folderIconGlyph(style: FolderIconStyle): AppIcon {
  return when (style) {
    FolderIconStyle.ORIGINAL -> Icons.RoundedFilled.Folder
    FolderIconStyle.CLASSIC -> Icons.RoundedFilled.DriveFileMove
    FolderIconStyle.OPEN -> Icons.RoundedFilled.FolderOpen
    FolderIconStyle.ZIP -> Icons.RoundedFilled.FolderZip
    FolderIconStyle.NEW_FOLDER -> Icons.RoundedFilled.CreateNewFolder
    FolderIconStyle.UPLOAD -> Icons.RoundedFilled.DriveFolderUpload
    FolderIconStyle.DISABLED -> Icons.RoundedFilled.FolderOff
    FolderIconStyle.HOME -> Icons.RoundedFilled.Home
    FolderIconStyle.MOVIE -> Icons.RoundedFilled.Movie
    FolderIconStyle.VIDEO_LIBRARY -> Icons.RoundedFilled.VideoLibrary
    FolderIconStyle.VIDEOCAM -> Icons.RoundedFilled.Videocam
    FolderIconStyle.IMAGE -> Icons.RoundedFilled.Image
    FolderIconStyle.CAMERA -> Icons.RoundedFilled.CameraAlt
    FolderIconStyle.MUSIC -> Icons.RoundedFilled.Audiotrack
    FolderIconStyle.PLAYLIST -> Icons.RoundedFilled.QueueMusic
    FolderIconStyle.BOOK -> Icons.RoundedFilled.MenuBook
    FolderIconStyle.ARTICLE -> Icons.RoundedFilled.Article
    FolderIconStyle.FILE -> Icons.RoundedFilled.InsertDriveFile
    FolderIconStyle.FILE_OPEN -> Icons.RoundedFilled.FileOpen
    FolderIconStyle.FILE_DOWNLOAD -> Icons.RoundedFilled.FileDownload
    FolderIconStyle.FILE_UPLOAD -> Icons.RoundedFilled.FileUpload
    FolderIconStyle.DOWNLOAD -> Icons.RoundedFilled.Download
    FolderIconStyle.CLOUD_DOWNLOAD -> Icons.RoundedFilled.CloudDownload
    FolderIconStyle.SD_CARD -> Icons.RoundedFilled.SdCard
    FolderIconStyle.USB -> Icons.RoundedFilled.Usb
    FolderIconStyle.MEMORY -> Icons.RoundedFilled.Memory
    FolderIconStyle.GRID -> Icons.RoundedFilled.GridView
    FolderIconStyle.LIST -> Icons.RoundedFilled.ViewList
    FolderIconStyle.MODULES -> Icons.RoundedFilled.ViewModule
    FolderIconStyle.QUILT -> Icons.RoundedFilled.ViewQuilt
    FolderIconStyle.SUBSCRIPTIONS -> Icons.RoundedFilled.Subscriptions
    FolderIconStyle.BOOKMARKS -> Icons.RoundedFilled.Bookmarks
    FolderIconStyle.BOOKMARK -> Icons.RoundedFilled.Bookmark
    FolderIconStyle.STAR -> Icons.RoundedFilled.Star
    FolderIconStyle.FAVORITE -> Icons.RoundedFilled.Favorite
    FolderIconStyle.HISTORY -> Icons.RoundedFilled.History
    FolderIconStyle.RECENT -> Icons.RoundedFilled.AccessTime
    FolderIconStyle.CALENDAR -> Icons.RoundedFilled.CalendarToday
    FolderIconStyle.NOTIFICATIONS -> Icons.RoundedFilled.Notifications
    FolderIconStyle.LOCKED -> Icons.RoundedFilled.Lock
    FolderIconStyle.UNLOCKED -> Icons.RoundedFilled.LockOpen
    FolderIconStyle.SECURITY -> Icons.RoundedFilled.Security
    FolderIconStyle.PALETTE -> Icons.RoundedFilled.Palette
    FolderIconStyle.PERSON -> Icons.RoundedFilled.Person
    FolderIconStyle.TREE -> Icons.RoundedFilled.AccountTree
    FolderIconStyle.SMART_DISPLAY -> Icons.RoundedFilled.SmartDisplay
    FolderIconStyle.TELEVISION -> Icons.RoundedFilled.Tv
    FolderIconStyle.JELLYFIN -> Icons.RoundedFilled.Jellyfin
    FolderIconStyle.SEERR -> Icons.RoundedFilled.Seerr
    FolderIconStyle.AUDIOBOOKSHELF -> Icons.RoundedFilled.Audiobookshelf
    FolderIconStyle.RANDOM, FolderIconStyle.AUTO -> Icons.RoundedFilled.Folder
  }
}

@Composable
internal fun rememberFolderIconGlyph(style: FolderIconStyle): AppIcon {
  val sessionGeneration = CardShapeSession.generation.intValue
  val resolvedStyle = remember(style, sessionGeneration) {
    if (style == FolderIconStyle.RANDOM) {
      val randomStyles = FolderIconStyle.entries.filterNot { it == FolderIconStyle.ORIGINAL || it == FolderIconStyle.RANDOM || it == FolderIconStyle.AUTO }
      randomStyles[(sessionGeneration + 17) % randomStyles.size]
    } else if (style == FolderIconStyle.AUTO) {
      FolderIconStyle.ORIGINAL
    } else {
      style
    }
  }
  return folderIconGlyph(resolvedStyle)
}

@Composable
internal fun rememberFolderIconContainerShape(style: FolderIconContainerStyle): Shape {
  val sessionGeneration = CardShapeSession.generation.intValue
  val resolvedStyle = remember(style, sessionGeneration) {
    if (style == FolderIconContainerStyle.RANDOM) {
      val randomStyles = FolderIconContainerStyle.entries.filterNot { it == FolderIconContainerStyle.NONE || it == FolderIconContainerStyle.RANDOM || it == FolderIconContainerStyle.AUTO }
      randomStyles[(sessionGeneration + 29) % randomStyles.size]
    } else if (style == FolderIconContainerStyle.AUTO) {
      FolderIconContainerStyle.ROUNDED
    } else {
      style
    }
  }
  return when (resolvedStyle) {
  FolderIconContainerStyle.NONE -> RoundedCornerShape(0.dp)
  FolderIconContainerStyle.ROUNDED -> RoundedCornerShape(18.dp)
  FolderIconContainerStyle.CIRCLE -> CircleShape
  FolderIconContainerStyle.SQUIRCLE -> RoundedCornerShape(28.dp)
  FolderIconContainerStyle.CUT -> CutCornerShape(10.dp)
  FolderIconContainerStyle.PILL -> RoundedCornerShape(50)
  FolderIconContainerStyle.HEXAGON -> GenericShape { size, _ ->
    moveTo(size.width * 0.22f, 0f)
    lineTo(size.width * 0.78f, 0f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(size.width * 0.78f, size.height)
    lineTo(size.width * 0.22f, size.height)
    lineTo(0f, size.height * 0.5f)
    close()
  }
  FolderIconContainerStyle.TICKET -> RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
  FolderIconContainerStyle.RANDOM, FolderIconContainerStyle.AUTO -> RoundedCornerShape(18.dp)
  else -> rememberCardShape(CardShapeStyle.valueOf(resolvedStyle.name), RoundedCornerShape(18.dp))
  }
}

/**
 * The folder glyph shown when a folder has no thumbnail. Unless [customIcon] replaces it, a folder
 * with a well-known name carries its emblem, centred on the folder body at low opacity.
 */
@Composable
internal fun FolderPlaceholderIcon(
  name: String,
  path: String,
  customIcon: AppIcon?,
  folderIconStyle: FolderIconStyle,
  containerStyle: FolderIconContainerStyle,
  containerOpacity: Float,
  iconOpacity: Float,
  customColorEnabled: Boolean,
  iconHue: Float,
  iconSaturation: Float,
  iconLightness: Float,
  contentDescription: String?,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  val emblem = remember(name, path, customIcon) { if (customIcon == null) folderEmblemFor(name, path) else null }
  val selectedFolderGlyph = rememberFolderIconGlyph(folderIconStyle)
  val painter = emblem?.let { rememberAssetLogoPainter(it.assetPath) }
  val emblemColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = EMBLEM_ALPHA)
  val emblemFilter = remember(emblemColor) { ColorFilter.tint(emblemColor) }
  val containerShape = rememberFolderIconContainerShape(containerStyle)
  val selectedGlyphTint =
    if (customColorEnabled && customIcon == null) {
      Color.hsv(
        hue = iconHue.coerceIn(0f, 360f),
        saturation = iconSaturation.coerceIn(0f, 1f),
        value = iconLightness.coerceIn(0f, 1f),
        alpha = iconOpacity.coerceIn(0f, 1f),
      )
    } else {
      tint.copy(alpha = (tint.alpha * iconOpacity.coerceIn(0f, 1f)).coerceIn(0f, 1f))
    }
  Box(
    modifier = modifier
      .clip(containerShape)
      .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (containerStyle == FolderIconContainerStyle.NONE) 0f else containerOpacity.coerceIn(0f, 1f))),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      customIcon ?: selectedFolderGlyph,
      contentDescription = contentDescription,
      modifier = Modifier.fillMaxSize().padding(8.dp).then(
        if (painter == null) Modifier else Modifier.drawWithContent {
          drawContent()
          drawFolderEmblem(painter, emblemFilter)
        },
      ),
      tint = if (customIcon == null) selectedGlyphTint else tint,
    )
  }
}

private fun DrawScope.drawFolderEmblem(
  painter: Painter,
  colorFilter: ColorFilter,
) {
  // The 24-unit folder glyph is fitted, centred, into this box.
  val side = minOf(size.width, size.height)
  val intrinsic = painter.intrinsicSize
  if (side <= 0f || intrinsic.width <= 0f || intrinsic.height <= 0f) return
  val limit = side * EMBLEM_SCALE
  val scale = minOf(limit / intrinsic.width, limit / intrinsic.height)
  val width = intrinsic.width * scale
  val height = intrinsic.height * scale
  translate(
    left = (size.width - width) / 2f,
    top = (size.height - height) / 2f + side * EMBLEM_BODY_OFFSET,
  ) {
    with(painter) { draw(Size(width, height), colorFilter = colorFilter) }
  }
}

private const val EMBLEM_SCALE = 0.34f
private const val EMBLEM_ALPHA = 0.38f

// The folder's tab takes the top of the glyph, so its body is centred one unit below the middle.
private const val EMBLEM_BODY_OFFSET = 1f / 24f
