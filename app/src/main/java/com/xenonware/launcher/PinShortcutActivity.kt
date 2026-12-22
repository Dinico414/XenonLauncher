package com.xenonware.launcher

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.xenonware.launcher.data.PinnedShortcutStore
import com.xenonware.launcher.viewmodel.LauncherViewModel

class PinShortcutActivity : ComponentActivity() {

    private var done = false

    private val plainDrawerIntent: Intent
        get() = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            finishAndOpenDrawer()
            return
        }

        val pinned = runCatching { PinnedShortcutStore.handlePinRequest(this, intent) }.getOrNull()
        if (pinned == null) {
            finishAndOpenDrawer()
            return
        }

        Toast.makeText(this, R.string.shortcut_added_to_app_list, Toast.LENGTH_SHORT).show()

        LauncherViewModel.requestAppReload()
        finishAndOpenDrawer()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
    }

    private fun finishAndOpenDrawer() {
        done = true
        runCatching { startActivity(plainDrawerIntent) }
        finish()
    }
}
