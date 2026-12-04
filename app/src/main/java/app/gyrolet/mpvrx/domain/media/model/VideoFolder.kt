/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package app.gyrolet.mpvrx.domain.media.model

import androidx.compose.runtime.Immutable

@Immutable
data class VideoFolder(
  val bucketId: String,
  val name: String,
  val path: String,
  val videoCount: Int,
  val totalSize: Long = 0L,
  val totalDuration: Long = 0L, // in milliseconds
  val lastModified: Long = 0L,
  /** Shown only by the hidden-folder scan: a .nomedia (or other marker) or dot folder MediaStore skips. */
  val isHidden: Boolean = false,
  
  // ✅ الحقول الجديدة لحالة المشاهدة
  val totalWatchedTime: Long = 0L, // إجمالي الوقت الذي شاهده المستخدم في هذا المجلد (بالميلي ثانية)
  val lastWatchedTimestamp: Long = 0L, // وقت آخر مشاهدة (بالميلي ثانية)
  val isFullyWatched: Boolean = false, // هل تمت مشاهدة كل الفيديوهات؟
  val hasUnfinishedVideo: Boolean = false, // هل هناك فيديو متوقف في المنتصف؟
)
