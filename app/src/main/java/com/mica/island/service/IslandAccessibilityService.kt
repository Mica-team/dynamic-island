package com.mica.island.service

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.mica.island.state.IslandRepository
import com.mica.island.ui.DynamicIslandPill

class IslandAccessibilityService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var composeView: ComposeView? = null
    private val lifecycleOwner = OverlayLifecycleOwner()

    private val autoHidePackages = setOf(
        "com.google.android.youtube",
        "com.roblox.client"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        lifecycleOwner.onCreate()
        attachOverlay()
    }

    private fun attachOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }

        composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                val state by IslandRepository.state.collectAsState()
                if (!state.isHidden) {
                    DynamicIslandPill(
                        state = state,
                        onSwipeLeft = { performGlobalAction(GLOBAL_ACTION_BACK) },
                        onSwipeRight = { performGlobalAction(GLOBAL_ACTION_RECENTS) },
                        onLongPress = { performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT) },
                        onDismiss = { IslandRepository.clearAlert() }
                    )
                }
            }
        }

        windowManager.addView(composeView, params)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return
            IslandRepository.setHidden(pkg in autoHidePackages)
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        lifecycleOwner.onDestroy()
        composeView?.let { windowManager.removeView(it) }
    }
}
