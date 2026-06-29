package sh.atp.termuxlauncher

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast

/**
 * termux://run?cmd=<urlencoded shell line>  ->  Termux RUN_COMMAND (bash -lc <cmd>).
 * Start the service from onResume (the Activity is genuinely foreground there) so Android 12+'s
 * "can't start a foreground service from the background" restriction doesn't block it. Translucent
 * theme keeps it invisible while still counting as a real foreground Activity.
 */
class LauncherActivity : Activity() {
    private var handled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        if (handled) { finish(); return }
        handled = true

        val cmd = intent?.data?.getQueryParameter("cmd")?.trim()
        if (cmd.isNullOrEmpty()) { toast("thiếu ?cmd="); finish(); return }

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
            toast("Termux từ chối: ${e.message}")
        }
        finish()
    }

    private fun toast(m: String) = Toast.makeText(this, "termux-launcher: $m", Toast.LENGTH_LONG).show()
}
