package sh.atp.termuxlauncher

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast

/**
 * termux://run?cmd=<urlencoded shell line>  →  Termux RUN_COMMAND.
 * The shell line is run via `bash -lc` (login shell → full PATH/locale, needed for mosh).
 * Example href on a Tin card:
 *   termux://run?cmd=mosh%20tin%40agent.tail7f125e.ts.net%20--%20tmux%20attach%20-t%20ratran-x
 */
class LauncherActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cmd = intent?.data?.getQueryParameter("cmd")?.trim()
        if (cmd.isNullOrEmpty()) {
            Toast.makeText(this, "termux-launcher: thiếu ?cmd=", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        val svc = Intent().apply {
            setClassName("com.termux", "com.termux.app.RunCommandService")
            action = "com.termux.RUN_COMMAND"
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-lc", cmd))
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
            putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc)
            else startService(svc)
        } catch (e: Exception) {
            Toast.makeText(this, "Không gọi được Termux: ${e.message}", Toast.LENGTH_LONG).show()
        }
        finish()
    }
}
