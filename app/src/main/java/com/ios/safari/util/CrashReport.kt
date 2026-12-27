package com.ios.safari.util

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import java.io.File

/** Keeps why the app closed, on this phone only, and offers it for copying on the next start. */
object CrashReport {
    private var installed = false

    fun install(activity: Activity) {
        val file = File(activity.filesDir, "crash.txt")
        if (file.exists()) {
            val text = runCatching { file.readText() }.getOrDefault("")
            file.delete()
            AlertDialog.Builder(activity)
                .setTitle("Vidrio se cerró")
                .setMessage(text)
                .setPositiveButton("Copiar") { _, _ ->
                    activity.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("Vidrio", text))
                }
                .setNegativeButton("Cerrar", null)
                .show()
        }
        if (installed) return
        installed = true
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { file.writeText(error.stackTraceToString().take(6000)) }
            previous?.uncaughtException(thread, error)
        }
    }
}
