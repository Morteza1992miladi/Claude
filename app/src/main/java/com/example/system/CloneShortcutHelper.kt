package com.example.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.LaunchCloneActivity
import com.example.data.CloneEntity

object CloneShortcutHelper {

    const val ACTION_LAUNCH_CLONE = "com.example.action.LAUNCH_CLONE"
    const val EXTRA_CLONE_ID = "extra_clone_id"
    const val EXTRA_CLONE_UUID = "extra_clone_uuid"

    fun buildWebCloneIntent(context: Context, cloneId: Long, cloneUuid: String): Intent {
        return Intent(context, com.example.CloneWebActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("clonesaz://web/$cloneUuid")
            putExtra(EXTRA_CLONE_ID, cloneId)
            putExtra(EXTRA_CLONE_UUID, cloneUuid)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
        }
    }

    fun isPinSupported(context: Context): Boolean =
        ShortcutManagerCompat.isRequestPinShortcutSupported(context)

    fun pinCloneToHomeScreen(context: Context, clone: CloneEntity): Boolean {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            return false
        }
        val shortcutInfo = buildShortcutInfo(context, clone)
        return ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, null)
    }

    fun updatePinnedShortcutIfExists(context: Context, clone: CloneEntity) {
        try {
            val shortcutInfo = buildShortcutInfo(context, clone)
            ShortcutManagerCompat.updateShortcuts(context, listOf(shortcutInfo))
        } catch (_: Exception) {
            // Safe no-op if shortcut is not pinned yet
        }
    }

    fun removeShortcut(context: Context, cloneUuid: String) {
        try {
            ShortcutManagerCompat.removeDynamicShortcuts(context, listOf(cloneUuid))
            ShortcutManagerCompat.disableShortcuts(
                context,
                listOf(cloneUuid),
                "این کلون حذف شده است"
            )
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    private fun buildShortcutInfo(context: Context, clone: CloneEntity): ShortcutInfoCompat {
        val iconBitmap = CloneIconRenderer.renderForClone(context, clone, sizePx = 192)
        val label = clone.customName.ifBlank { clone.targetAppName }
        val launchIntent = Intent(context, LaunchCloneActivity::class.java).apply {
            action = ACTION_LAUNCH_CLONE
            data = Uri.parse("clonesaz://launch/${clone.cloneUuid}")
            putExtra(EXTRA_CLONE_ID, clone.id)
            putExtra(EXTRA_CLONE_UUID, clone.cloneUuid)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        return ShortcutInfoCompat.Builder(context, clone.cloneUuid)
            .setShortLabel(label)
            .setLongLabel(label)
            .setIcon(IconCompat.createWithBitmap(iconBitmap))
            .setIntent(launchIntent)
            .build()
    }
}
