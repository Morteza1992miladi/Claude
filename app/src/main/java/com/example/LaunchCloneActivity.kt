package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.data.CloneDatabase
import com.example.data.CloneType
import com.example.system.CloneShortcutHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LaunchCloneActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val cloneId = intent.getLongExtra(CloneShortcutHelper.EXTRA_CLONE_ID, -1L)
        val cloneUuid = intent.getStringExtra(CloneShortcutHelper.EXTRA_CLONE_UUID)

        CoroutineScope(Dispatchers.IO).launch {
            val dao = CloneDatabase.getInstance(applicationContext).cloneDao()
            val clone = when {
                !cloneUuid.isNullOrBlank() -> dao.getCloneByUuid(cloneUuid)
                cloneId > 0L -> dao.getCloneById(cloneId)
                else -> null
            }

            if (clone != null) {
                dao.recordLaunch(clone.id)
            }

            withContext(Dispatchers.Main) {
                if (clone == null) {
                    Toast.makeText(
                        this@LaunchCloneActivity,
                        "این کلون در برنامه پیدا نشد",
                        Toast.LENGTH_SHORT
                    ).show()
                    startActivity(Intent(this@LaunchCloneActivity, MainActivity::class.java))
                    finish()
                    return@withContext
                }

                when (clone.resolvedType()) {
                    CloneType.WEB_ISOLATED -> {
                        val webIntent = Intent(this@LaunchCloneActivity, CloneWebActivity::class.java).apply {
                            putExtra(CloneShortcutHelper.EXTRA_CLONE_ID, clone.id)
                            putExtra(CloneShortcutHelper.EXTRA_CLONE_UUID, clone.cloneUuid)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(webIntent)
                    }

                    CloneType.NATIVE_APP -> {
                        val launchIntent = packageManager.getLaunchIntentForPackage(clone.targetPackage)
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(launchIntent)
                        } else {
                            Toast.makeText(
                                this@LaunchCloneActivity,
                                getString(R.string.app_not_found),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                finish()
            }
        }
    }
}
