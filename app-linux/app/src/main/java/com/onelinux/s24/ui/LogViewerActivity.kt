package com.onelinux.s24.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.onelinux.s24.R
import com.onelinux.s24.root.LinuxStageManager
import com.onelinux.s24.ui.expressive.ButtonGroups
import com.onelinux.s24.ui.expressive.Springs
import dev.oneuiproject.oneui.layout.ToolbarLayout
import java.util.concurrent.Executors

class LogViewerActivity : AppCompatActivity() {

    private lateinit var stageManager: LinuxStageManager
    private lateinit var logContent: TextView
    private val ioExecutor = Executors.newSingleThreadExecutor()
    private var activeKey: String = "takeover"

    private val logEntries = listOf(
        "takeover" to "takeover.log",
        "session-inner" to "session-inner",
        "kwin" to "kwin.log",
        "dex" to "DeX",
        "privd" to "privd",
        "gpu-choice" to "GPU",
        "fsck" to "fsck",
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_log_viewer)

        stageManager = LinuxStageManager(this)
        val toolbar = findViewById<ToolbarLayout>(R.id.log_toolbar_layout)
        val tabs = findViewById<LinearLayout>(R.id.log_tabs)
        logContent = findViewById(R.id.log_content)
        val copyBtn = findViewById<Button>(R.id.btn_copy_log)

        toolbar.setTitle(getString(R.string.logs_title))
        toolbar.setNavigationButtonAsBack()
        toolbar.setNavigationButtonOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Connected button group, one selectable segment per log
        ButtonGroups.addTextSegments(
            this,
            tabs,
            logEntries.map { it.second },
            logEntries.indexOfFirst { it.first == activeKey },
        ) { index -> loadLog(logEntries[index].first) }

        // Split button: main segment copies, the chevron segment opens Share / Reload
        val moreBtn = findViewById<ImageButton>(R.id.btn_copy_more)
        Springs.attachPress(copyBtn, 0.95f)
        Springs.attachPress(moreBtn, 0.9f)
        copyBtn.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("OneLinux S24 $activeKey", logContent.text))
            Toast.makeText(this, R.string.logs_copied, Toast.LENGTH_SHORT).show()
        }
        moreBtn.setOnClickListener { anchor ->
            val menu = PopupMenu(this, anchor)
            menu.menu.add(0, MENU_SHARE, 0, R.string.logs_share)
            menu.menu.add(0, MENU_RELOAD, 1, R.string.logs_reload)
            menu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    MENU_SHARE -> {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "OneLinux S24 $activeKey")
                            putExtra(Intent.EXTRA_TEXT, logContent.text.toString())
                        }
                        startActivity(Intent.createChooser(send, getString(R.string.logs_share)))
                        true
                    }
                    MENU_RELOAD -> { loadLog(activeKey); true }
                    else -> false
                }
            }
            menu.show()
        }

        loadLog(activeKey)
    }

    override fun onDestroy() {
        super.onDestroy()
        ioExecutor.shutdownNow()
    }

    companion object {
        private const val MENU_SHARE = 1
        private const val MENU_RELOAD = 2
    }

    private fun loadLog(key: String) {
        activeKey = key
        logContent.text = getString(R.string.logs_loading, key)
        ioExecutor.execute {
            val res = stageManager.readLog(key)
            val text = if (res.ok) {
                res.stdout.ifBlank { getString(R.string.logs_empty) }
            } else {
                getString(R.string.logs_error, key, res.stderr)
            }
            runOnUiThread { logContent.text = text }
        }
    }
}
