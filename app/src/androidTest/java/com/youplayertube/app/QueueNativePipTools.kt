package com.youplayertube.app
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import android.app.ActivityManager
import org.junit.Assert.*

/** Test-only actual SystemUI expansion; no launcher shortcut or extra app task. */
object QueueNativePipTools {
    fun expand(instrument: android.app.Instrumentation, activity:MainActivity, waitFor:(String,()->Boolean)->Unit) {
        // Audit the actual system expand control, without a launcher intent or extra task.
        val context=instrument.targetContext
        val engine=(context.applicationContext as YouPlayerTubeApplication).container.playback
        val enteredTaskId=activity.taskId
        fun shell(command:String)=android.os.ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).bufferedReader().use { it.readText().trim() }
        fun onMain(check:()->Boolean):Boolean { var result=false;instrument.runOnMainSync{result=check()};return result }
        val automation=instrument.uiAutomation
        val info=automation.serviceInfo
        val previousFlags=info.flags
        info.flags=info.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
        automation.serviceInfo=info
        fun expandButton(): AccessibilityNodeInfo? {
            for (window in automation.windows) {
                val root=window.root ?: continue
                for (pkg in listOf("com.android.systemui","com.android.wm.shell")) {
                    root.findAccessibilityNodeInfosByViewId("$pkg:id/expand_button")
                        .firstOrNull { it.isVisibleToUser && it.isEnabled }?.let { return it }
                }
            }
            return null
        }
        try {
            var lastTap=0L
            waitFor("system PiP expand control unavailable") {
                if (expandButton()!=null) true
                else {
                    val now=android.os.SystemClock.elapsedRealtime()
                    // PiP bounds can still animate after mode entry, especially portrait video.
                    // Re-read current window bounds and retry opening the menu, never launch a task.
                    if (now-lastTap>1_500) {
                        automation.windows.firstOrNull { it.root?.packageName?.toString()==context.packageName }?.let { window ->
                            val rect=Rect();window.getBoundsInScreen(rect)
                            if (!rect.isEmpty) shell("input tap ${rect.centerX()} ${rect.centerY()}")
                        }
                        lastTap=now
                    }
                    false
                }
            }
            val expand=expandButton()!!
            // Modern SystemUI exposes a click action, robust to menu surface transforms.
            // Android9 uses an ImageView with parent touch handling instead.
            if (!expand.isClickable || !expand.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                val expandBounds=Rect();expand.getBoundsInScreen(expandBounds)
                assertFalse("system expand bounds empty",expandBounds.isEmpty)
                shell("input tap ${expandBounds.centerX()} ${expandBounds.centerY()}")
            }
            waitFor("system expand did not return the original Activity") { onMain { !activity.isInPictureInPictureMode && activity.hasWindowFocus() && activity.lifecycle.currentState==androidx.lifecycle.Lifecycle.State.RESUMED } }
            instrument.runOnMainSync {
                assertEquals("system expand changed the single-Activity task",enteredTaskId,activity.taskId)
                val ownTasks=context.getSystemService(ActivityManager::class.java).appTasks.mapNotNull { it.taskInfo }
                    .filter { it.baseActivity?.packageName==context.packageName }
                assertEquals("PiP/expand must not create duplicate app tasks",1,ownTasks.size)
                instrument.sendStatus(2,android.os.Bundle().apply {
                    putString("stream","SYSTEM_PIP_EXPAND: sameActivity=true taskBefore=$enteredTaskId taskAfter=${activity.taskId} ownTasks=${ownTasks.size} position=${engine.player.currentPosition} playWhenReady=${engine.player.playWhenReady}\n")
                })
            }
        } finally {
            info.flags=previousFlags;automation.serviceInfo=info
        }
    }
}
