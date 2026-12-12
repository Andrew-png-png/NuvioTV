package com.nuvio.tv.core.player

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display

/** Detects once whether this box is too weak for 4K, so Easy Mode prefers 1080p. */
object WeakBoxDetector {
    @Volatile
    var preferHd1080: Boolean = false
        private set

    fun init(context: Context) {
        runCatching {
            val maxHeight = (context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager)
                .getDisplay(Display.DEFAULT_DISPLAY)?.supportedModes?.maxOfOrNull { it.physicalHeight }
            val mem = ActivityManager.MemoryInfo()
            (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mem)
            preferHd1080 = isWeak(maxHeight, Build.SUPPORTED_64_BIT_ABIS.isNotEmpty(), mem.totalMem)
        }
    }

    internal fun isWeak(maxDisplayHeight: Int?, has64Bit: Boolean, totalMemBytes: Long): Boolean =
        (maxDisplayHeight != null && maxDisplayHeight < 2160) ||
            !has64Bit ||
            totalMemBytes < 3L * 1024 * 1024 * 1024
}
