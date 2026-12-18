package com.zei3d.app

import android.app.Application
import android.os.Build
import android.os.Process
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

class Zei3DApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val trace = StringWriter().also { writer ->
                    error.printStackTrace(PrintWriter(writer))
                }.toString()
                val report = buildString {
                    appendLine("Zei3D crash report")
                    appendLine("TimeMillis: ${System.currentTimeMillis()}")
                    appendLine("AppVersion: 0.2.9")
                    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                    appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                    appendLine("Thread: ${thread.name}")
                    appendLine()
                    append(trace)
                }
                File(filesDir, "zei3d-crash.txt").writeText(report)
                getExternalFilesDir(null)?.let { directory ->
                    File(directory, "zei3d-crash.txt").writeText(report)
                }
                Log.e("Zei3DDiagnostics", report, error)
            }
            if (previous != null) {
                previous.uncaughtException(thread, error)
            } else {
                Process.killProcess(Process.myPid())
                exitProcess(10)
            }
        }
    }
}
