/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package app.gyrolet.mpvrx.ui.browser.cards

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Shared foreground-session generation used by every independent visual library. */
internal object CardShapeSession {
  val generation = mutableIntStateOf(0)

  fun advance() {
    generation.intValue++
  }
}

/** Independently selectable geometry for video and folder cards. ORIGINAL preserves the app shape. */
enum class CardShapeStyle {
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

internal fun resolveCardShapeStyle(style: CardShapeStyle, sessionGeneration: Int): CardShapeStyle =
  when (style) {
    CardShapeStyle.RANDOM -> {
      val randomStyles = CardShapeStyle.entries.filterNot { it == CardShapeStyle.ORIGINAL || it == CardShapeStyle.RANDOM || it == CardShapeStyle.AUTO }
      randomStyles[sessionGeneration % randomStyles.size]
    }
    CardShapeStyle.AUTO -> CardShapeStyle.ORIGINAL
    else -> style
  }

@Composable
internal fun rememberCardShape(style: CardShapeStyle, original: Shape): Shape {
  val sessionGeneration = CardShapeSession.generation.intValue
  val resolvedStyle = remember(style, sessionGeneration) { resolveCardShapeStyle(style, sessionGeneration) }
  return remember(resolvedStyle, original) {
    when (resolvedStyle) {
    CardShapeStyle.ORIGINAL -> original
    CardShapeStyle.RANDOM, CardShapeStyle.AUTO -> original
    CardShapeStyle.SOFT_ROUNDED -> RoundedCornerShape(24.dp)
    CardShapeStyle.PILL_CORNER -> RoundedCornerShape(topStart = 28.dp, bottomEnd = 28.dp, topEnd = 10.dp, bottomStart = 10.dp)
    CardShapeStyle.CUT_CORNERS -> CutCornerShape(14.dp)
    CardShapeStyle.TOP_CUT -> polygonShape { w, h ->
      moveTo(16f, 0f); lineTo(w - 16f, 0f); lineTo(w, 16f); lineTo(w, h); lineTo(0f, h); lineTo(0f, 16f); close()
    }
    CardShapeStyle.SIDE_CUT -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w - 14f, 0f); lineTo(w, 14f); lineTo(w, h - 14f); lineTo(w - 14f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.NOTCHED -> polygonShape { w, h ->
      moveTo(14f, 0f); lineTo(w - 14f, 0f); lineTo(w, 14f); lineTo(w, h - 14f); lineTo(w - 14f, h); lineTo(14f, h); lineTo(0f, h - 14f); lineTo(0f, 14f); close()
    }
    CardShapeStyle.TICKET -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * .42f); quadraticTo(w - 18f, h * .5f, w, h * .58f); lineTo(w, h); lineTo(0f, h); lineTo(0f, h * .58f); quadraticTo(18f, h * .5f, 0f, h * .42f); close()
    }
    CardShapeStyle.SLANTED -> polygonShape { w, h ->
      moveTo(18f, 0f); lineTo(w, 0f); lineTo(w - 18f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.DOUBLE_STEP -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w - 22f, 0f); lineTo(w - 22f, 10f); lineTo(w, 10f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.HEXAGONAL -> polygonShape { w, h ->
      val x = w * .06f; val y = h * .12f
      moveTo(x, 0f); lineTo(w - x, 0f); lineTo(w, y); lineTo(w, h - y); lineTo(w - x, h); lineTo(x, h); lineTo(0f, h - y); lineTo(0f, y); close()
    }
    CardShapeStyle.ARCH_TOP -> polygonShape { w, h ->
      moveTo(0f, 24f); quadraticTo(w * .5f, -18f, w, 24f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.ROUNDED_COMPACT -> RoundedCornerShape(12.dp)
    CardShapeStyle.ROUNDED_WIDE -> RoundedCornerShape(30.dp)
    CardShapeStyle.LOWER_CUT -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h - 18f); lineTo(w - 18f, h); lineTo(18f, h); lineTo(0f, h - 18f); close()
    }
    CardShapeStyle.UPPER_NOTCH -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w * .42f, 0f); lineTo(w * .5f, 10f); lineTo(w * .58f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.DOUBLE_CUT -> polygonShape { w, h ->
      moveTo(14f, 0f); lineTo(w - 14f, 0f); lineTo(w, 14f); lineTo(w, h - 14f); lineTo(w - 14f, h); lineTo(14f, h); lineTo(0f, h - 14f); lineTo(0f, 14f); close()
    }
    CardShapeStyle.INSET_FRAME -> polygonShape { w, h ->
      moveTo(8f, 0f); lineTo(w - 8f, 0f); lineTo(w, 8f); lineTo(w, h - 8f); lineTo(w - 8f, h); lineTo(8f, h); lineTo(0f, h - 8f); lineTo(0f, 8f); close()
    }
    CardShapeStyle.DIAGONAL_TAB -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w - 30f, 0f); lineTo(w, 30f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.OFFSET_CORNER -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w - 20f, 0f); lineTo(w, 20f); lineTo(w, h); lineTo(20f, h); lineTo(0f, h - 20f); close()
    }
    CardShapeStyle.CAPSULE_SIDES -> RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp, topEnd = 6.dp, bottomEnd = 6.dp)
    CardShapeStyle.SOFT_HEXAGON -> polygonShape { w, h ->
      val x = w * .08f; val y = h * .16f
      moveTo(x, 0f); lineTo(w - x, 0f); lineTo(w, y); lineTo(w, h - y); lineTo(w - x, h); lineTo(x, h); lineTo(0f, h - y); lineTo(0f, y); close()
    }
    CardShapeStyle.CLIPPED_BOTTOM -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h - 16f); lineTo(w - 16f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.PAPER_FOLD -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w - 22f, 0f); lineTo(w, 22f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.ROUND_TOP -> polygonShape { w, h ->
      moveTo(0f, h); lineTo(0f, w * .12f); quadraticTo(0f, 0f, w * .12f, 0f); lineTo(w * .88f, 0f); quadraticTo(w, 0f, w, w * .12f); lineTo(w, h); close()
    }
    CardShapeStyle.ROUND_BOTTOM -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h - w * .12f); quadraticTo(w, h, w - w * .12f, h); lineTo(w * .12f, h); quadraticTo(0f, h, 0f, h - w * .12f); close()
    }
    CardShapeStyle.LEFT_RAIL -> polygonShape { w, h ->
      moveTo(w * .055f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(w * .055f, h); lineTo(0f, h * .94f); lineTo(0f, h * .06f); close()
    }
    CardShapeStyle.RIGHT_RAIL -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w * .945f, 0f); lineTo(w, h * .06f); lineTo(w, h * .94f); lineTo(w * .945f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.DOUBLE_RAIL -> polygonShape { w, h ->
      moveTo(w * .04f, 0f); lineTo(w * .96f, 0f); lineTo(w, h * .04f); lineTo(w, h * .96f); lineTo(w * .96f, h); lineTo(w * .04f, h); lineTo(0f, h * .96f); lineTo(0f, h * .04f); close()
    }
    CardShapeStyle.TOP_RAIL -> polygonShape { w, h ->
      moveTo(0f, h * .09f); lineTo(w * .08f, 0f); lineTo(w * .92f, 0f); lineTo(w, h * .09f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.BOTTOM_RAIL -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * .91f); lineTo(w * .92f, h); lineTo(w * .08f, h); lineTo(0f, h * .91f); close()
    }
    CardShapeStyle.CORNER_BRACKETS -> polygonShape { w, h ->
      moveTo(0f, h * .2f); lineTo(w * .2f, 0f); lineTo(w * .8f, 0f); lineTo(w, h * .2f); lineTo(w, h * .8f); lineTo(w * .8f, h); lineTo(w * .2f, h); lineTo(0f, h * .8f); close()
    }
    CardShapeStyle.DIAMOND_CORNERS -> polygonShape { w, h ->
      moveTo(w * .08f, 0f); lineTo(w * .92f, 0f); lineTo(w, h * .12f); lineTo(w, h * .88f); lineTo(w * .92f, h); lineTo(w * .08f, h); lineTo(0f, h * .88f); lineTo(0f, h * .12f); close()
    }
    CardShapeStyle.OCTAGON -> polygonShape { w, h ->
      val x = minOf(w, h) * .16f
      moveTo(x, 0f); lineTo(w - x, 0f); lineTo(w, x); lineTo(w, h - x); lineTo(w - x, h); lineTo(x, h); lineTo(0f, h - x); lineTo(0f, x); close()
    }
    CardShapeStyle.BEVELLED -> polygonShape { w, h ->
      val x = minOf(w, h) * .08f
      moveTo(x, 0f); lineTo(w - x, 0f); lineTo(w, x); lineTo(w, h - x); lineTo(w - x, h); lineTo(x, h); lineTo(0f, h - x); lineTo(0f, x); close()
    }
    CardShapeStyle.WAVE_TOP -> polygonShape { w, h ->
      moveTo(0f, h); lineTo(0f, h * .18f); cubicTo(w * .25f, -h * .08f, w * .72f, h * .34f, w, h * .12f); lineTo(w, h); close()
    }
    CardShapeStyle.WAVE_BOTTOM -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * .82f); cubicTo(w * .72f, h * 1.08f, w * .25f, h * .66f, 0f, h * .88f); close()
    }
    CardShapeStyle.NOTCHED_LEFT -> polygonShape { w, h ->
      moveTo(w * .08f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(w * .08f, h); lineTo(0f, h * .88f); lineTo(w * .05f, h * .5f); lineTo(0f, h * .12f); close()
    }
    CardShapeStyle.NOTCHED_RIGHT -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w * .92f, 0f); lineTo(w, h * .12f); lineTo(w * .95f, h * .5f); lineTo(w, h * .88f); lineTo(w * .92f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.INWARD_CORNERS -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w * .12f, h * .08f); lineTo(w * .88f, h * .08f); lineTo(w, 0f); lineTo(w, h); lineTo(w * .88f, h * .92f); lineTo(w * .12f, h * .92f); lineTo(0f, h); close()
    }
    CardShapeStyle.OUTWARD_CORNERS -> polygonShape { w, h ->
      moveTo(0f, h * .12f); lineTo(w * .12f, 0f); lineTo(w * .88f, 0f); lineTo(w, h * .12f); lineTo(w, h * .88f); lineTo(w * .88f, h); lineTo(w * .12f, h); lineTo(0f, h * .88f); close()
    }
    CardShapeStyle.ASYMMETRIC_SOFT -> RoundedCornerShape(topStart = 28.dp, topEnd = 8.dp, bottomEnd = 24.dp, bottomStart = 8.dp)
    CardShapeStyle.OFFSET_PILL -> RoundedCornerShape(topStart = 30.dp, topEnd = 8.dp, bottomEnd = 30.dp, bottomStart = 8.dp)
    CardShapeStyle.TAB_TOP_LEFT -> polygonShape { w, h ->
      moveTo(0f, h * .18f); quadraticTo(0f, 0f, w * .18f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.TAB_TOP_RIGHT -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w * .82f, 0f); quadraticTo(w, 0f, w, h * .18f); lineTo(w, h); lineTo(0f, h); close()
    }
    CardShapeStyle.TAB_BOTTOM_LEFT -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(w * .18f, h); quadraticTo(0f, h, 0f, h * .82f); close()
    }
    CardShapeStyle.TAB_BOTTOM_RIGHT -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * .82f); quadraticTo(w, h, w * .82f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.LAYERED_FRAME -> polygonShape { w, h ->
      moveTo(w * .06f, 0f); lineTo(w, 0f); lineTo(w, h * .94f); lineTo(w * .94f, h); lineTo(0f, h); lineTo(0f, h * .06f); close()
    }
    CardShapeStyle.SIDE_TAPER -> polygonShape { w, h ->
      moveTo(w * .08f, 0f); lineTo(w, 0f); lineTo(w * .92f, h); lineTo(0f, h); close()
    }
    CardShapeStyle.RIBBON_EDGE -> polygonShape { w, h ->
      moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h * .82f); lineTo(w * .5f, h); lineTo(0f, h * .82f); close()
    }
  }
}
}

/** Subtle geometric accents give the shape library a real decorative treatment, not only clipping. */
internal fun Modifier.cardShapeDecoration(style: CardShapeStyle, accent: Color): Modifier =
  drawWithContent {
    drawContent()
    val stroke = 1.25.dp.toPx()
    val inset = 7.dp.toPx()
    val color = accent.copy(alpha = 0.38f)
    val width = size.width
    val height = size.height
    when (style) {
      CardShapeStyle.LEFT_RAIL, CardShapeStyle.NOTCHED_LEFT ->
        drawLine(color, Offset(inset, inset), Offset(inset, height - inset), stroke)
      CardShapeStyle.RIGHT_RAIL, CardShapeStyle.NOTCHED_RIGHT ->
        drawLine(color, Offset(width - inset, inset), Offset(width - inset, height - inset), stroke)
      CardShapeStyle.DOUBLE_RAIL -> {
        drawLine(color, Offset(inset, inset), Offset(inset, height - inset), stroke)
        drawLine(color, Offset(width - inset, inset), Offset(width - inset, height - inset), stroke)
      }
      CardShapeStyle.TOP_RAIL, CardShapeStyle.WAVE_TOP ->
        drawLine(color, Offset(inset, inset), Offset(width - inset, inset), stroke)
      CardShapeStyle.BOTTOM_RAIL, CardShapeStyle.WAVE_BOTTOM ->
        drawLine(color, Offset(inset, height - inset), Offset(width - inset, height - inset), stroke)
      CardShapeStyle.CORNER_BRACKETS -> {
        val arm = 14.dp.toPx()
        drawLine(color, Offset(inset, inset), Offset(inset + arm, inset), stroke)
        drawLine(color, Offset(inset, inset), Offset(inset, inset + arm), stroke)
        drawLine(color, Offset(width - inset, inset), Offset(width - inset - arm, inset), stroke)
        drawLine(color, Offset(width - inset, inset), Offset(width - inset, inset + arm), stroke)
        drawLine(color, Offset(inset, height - inset), Offset(inset + arm, height - inset), stroke)
        drawLine(color, Offset(inset, height - inset), Offset(inset, height - inset - arm), stroke)
        drawLine(color, Offset(width - inset, height - inset), Offset(width - inset - arm, height - inset), stroke)
        drawLine(color, Offset(width - inset, height - inset), Offset(width - inset, height - inset - arm), stroke)
      }
      CardShapeStyle.LAYERED_FRAME, CardShapeStyle.INSET_FRAME, CardShapeStyle.DOUBLE_CUT ->
        drawRoundRect(color, topLeft = Offset(inset, inset), size = Size(width - inset * 2, height - inset * 2), cornerRadius = androidx.compose.ui.geometry.CornerRadius(inset), style = Stroke(stroke))
      CardShapeStyle.PAPER_FOLD, CardShapeStyle.DIAGONAL_TAB, CardShapeStyle.OFFSET_CORNER ->
        drawLine(color, Offset(width - inset * 3, inset), Offset(width - inset, inset * 3), stroke)
      CardShapeStyle.RIBBON_EDGE, CardShapeStyle.TICKET -> {
        drawLine(color, Offset(inset, height - inset * 2), Offset(width / 2f, height - inset), stroke)
        drawLine(color, Offset(width / 2f, height - inset), Offset(width - inset, height - inset * 2), stroke)
      }
      CardShapeStyle.ORIGINAL, CardShapeStyle.RANDOM, CardShapeStyle.AUTO -> Unit
      else -> drawLine(color, Offset(inset * 2, inset), Offset(width - inset * 2, inset), stroke)
    }
  }

private fun polygonShape(draw: Path.(Float, Float) -> Unit): Shape = object : Shape {
  override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
    val path = Path().apply { draw(size.width, size.height) }
    return Outline.Generic(path)
  }
}


/** Folder glyph library. ORIGINAL keeps the established folder icon and emblem behaviour. */
enum class FolderIconStyle {
  ORIGINAL,
  CLASSIC, OPEN, ZIP, NEW_FOLDER, UPLOAD, DISABLED,
  HOME, MOVIE, VIDEO_LIBRARY, VIDEOCAM, IMAGE, CAMERA, MUSIC, PLAYLIST, BOOK, ARTICLE,
  FILE, FILE_OPEN, FILE_DOWNLOAD, FILE_UPLOAD, DOWNLOAD, CLOUD_DOWNLOAD, SD_CARD, USB,
  MEMORY, GRID, LIST, MODULES, QUILT, SUBSCRIPTIONS, BOOKMARKS, BOOKMARK, STAR, FAVORITE,
  HISTORY, RECENT, CALENDAR, NOTIFICATIONS, LOCKED, UNLOCKED, SECURITY, PALETTE, PERSON,
  TREE, SMART_DISPLAY, TELEVISION, JELLYFIN, SEERR, AUDIOBOOKSHELF,
  RANDOM, AUTO,
}


enum class FolderIconContainerStyle {
  NONE, ROUNDED, CIRCLE, SQUIRCLE, CUT, PILL, HEXAGON, TICKET,
  SOFT_ROUNDED, PILL_CORNER, CUT_CORNERS, TOP_CUT, SIDE_CUT, NOTCHED, SLANTED,
  DOUBLE_STEP, HEXAGONAL, ARCH_TOP, ROUNDED_COMPACT, ROUNDED_WIDE, LOWER_CUT, UPPER_NOTCH,
  DOUBLE_CUT, INSET_FRAME, DIAGONAL_TAB, OFFSET_CORNER, CAPSULE_SIDES, SOFT_HEXAGON,
  CLIPPED_BOTTOM, PAPER_FOLD, ROUND_TOP, ROUND_BOTTOM, LEFT_RAIL, RIGHT_RAIL, DOUBLE_RAIL,
  TOP_RAIL, BOTTOM_RAIL, CORNER_BRACKETS, DIAMOND_CORNERS, OCTAGON, BEVELLED, WAVE_TOP,
  WAVE_BOTTOM, NOTCHED_LEFT, NOTCHED_RIGHT, INWARD_CORNERS, OUTWARD_CORNERS, ASYMMETRIC_SOFT,
  OFFSET_PILL, RIBBON_EDGE,
  RANDOM, AUTO,
}
