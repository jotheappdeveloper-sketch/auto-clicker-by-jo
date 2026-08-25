package com.jo.autoclicker.ui.overlay

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.graphics.Point
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.jo.autoclicker.domain.model.ClickTarget
import com.jo.autoclicker.domain.model.SwipeTarget
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OverlayManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val profileRepository: ProfileRepository,
    private val preferencesRepository: PreferencesRepository
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var lifecycleOwner: OverlayLifecycleOwner? = null

    private var fabView: FloatingFabView? = null
    private var panelView: SettingsPanelView? = null
    private var captureOverlay: CaptureOverlayView? = null

    private val clickMarkerList = mutableListOf<ClickMarkerView>()
    private val swipeStartMarkerList = mutableListOf<SwipeStartMarkerView>()
    private val swipeEndMarkerList = mutableListOf<SwipeEndMarkerView>()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting

    private val _isServiceRunning = MutableStateFlow(false)
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning

    private val _markersVisible = MutableStateFlow(true)
    val markersVisible: StateFlow<Boolean> = _markersVisible

    private var activeProfileJob: Job? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                "com.jo.autoclicker.ACTION_AUTOMATION_STARTED" -> {
                    _isExecuting.value = true
                    setTargetMarkersTouchable(false)
                }
                "com.jo.autoclicker.ACTION_AUTOMATION_STOPPED" -> {
                    _isExecuting.value = false
                    setTargetMarkersTouchable(true)
                }
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction("com.jo.autoclicker.ACTION_AUTOMATION_STARTED")
            addAction("com.jo.autoclicker.ACTION_AUTOMATION_STOPPED")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

        scope.launch {
            preferencesRepository.markersVisible.collect {
                _markersVisible.value = it
                updateMarkersVisibility()
            }
        }
    }

    fun showOverlay() {
        if (!Settings.canDrawOverlays(context)) {
            _isServiceRunning.value = false
            Toast.makeText(context, "Overlay permission required", Toast.LENGTH_SHORT).show()
            return
        }

        _isServiceRunning.value = true
        if (lifecycleOwner == null) {
            lifecycleOwner = OverlayLifecycleOwner()
        }
        
        scope.launch {
            val initialX = preferencesRepository.fabPositionX.first().let { if (it == -1) 100 else it }
            val initialY = preferencesRepository.fabPositionY.first().let { if (it == -1) 300 else it }

            if (fabView == null) {
                fabView = FloatingFabView(context, this@OverlayManager)
                fabView?.setupTreeOwners()
                try {
                    windowManager.addView(fabView, buildLayoutParams(initialX, initialY, 168, 168))
                } catch (e: Exception) {
                    e.printStackTrace()
                    _isServiceRunning.value = false
                }
            }

            observeActiveProfileTargets()
        }
    }

    fun hideOverlay() {
        _isServiceRunning.value = false
        activeProfileJob?.cancel()
        activeProfileJob = null

        fabView?.let {
            try { windowManager.removeView(it) } catch (e: Exception) {}
        }
        fabView = null

        panelView?.let {
            try { windowManager.removeView(panelView) } catch (e: Exception) {}
        }
        panelView = null

        captureOverlay?.let {
            try { windowManager.removeView(it) } catch (e: Exception) {}
        }
        captureOverlay = null

        clearAllMarkers()

        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    fun toggleAutomation() {
        if (_isExecuting.value) {
            context.sendBroadcast(Intent("com.jo.autoclicker.ACTION_STOP_AUTOMATION").setPackage(context.packageName))
        } else {
            context.sendBroadcast(Intent("com.jo.autoclicker.ACTION_START_AUTOMATION").setPackage(context.packageName))
        }
    }

    fun togglePanel() {
        if (!Settings.canDrawOverlays(context)) return

        if (panelView == null) {
            val fabParams = fabView?.layoutParams as? WindowManager.LayoutParams ?: return
            panelView = SettingsPanelView(context, this)
            panelView?.setupTreeOwners()
            
            val screenWidth = getScreenWidth()
            val screenHeight = getScreenHeight()
            val density = getDensity()
            
            val marginPx = (12 * density).toInt()
            val estPanelHeight = (110 * density).toInt()
            val maxPanelWidth = screenWidth - (2 * marginPx)

            // Vertical position: below by default
            var panelY = fabParams.y + fabView!!.height + (8 * density).toInt()
            if (panelY + estPanelHeight > screenHeight) {
                // If it doesn't fit below, place above
                panelY = fabParams.y - estPanelHeight - (8 * density).toInt()
            }

            // Keep the full panel within the screen width
            var panelX = fabParams.x
            if (panelX + maxPanelWidth > screenWidth) {
                panelX = screenWidth - maxPanelWidth - marginPx
            }
            
            panelX = panelX.coerceIn(0, (screenWidth - maxPanelWidth).coerceAtLeast(0))
            panelY = panelY.coerceAtLeast(0)

            val params = buildLayoutParams(
                panelX, 
                panelY, 
                WindowManager.LayoutParams.WRAP_CONTENT, 
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            
            try {
                windowManager.addView(panelView, params)
            } catch (e: Exception) {
                panelView = null
            }
        } else {
            try { windowManager.removeView(panelView) } catch (e: Exception) {}
            panelView = null
        }
    }

    fun toggleMarkersVisibility() {
        scope.launch {
            val current = _markersVisible.value
            preferencesRepository.setMarkersVisible(!current)
        }
    }

    fun startClickCapture() {
        if (captureOverlay != null) return
        if (!Settings.canDrawOverlays(context)) return

        captureOverlay = CaptureOverlayView(context, CaptureType.CLICK) { points ->
            val p = points.first()
            addNewClickMarker(p.first, p.second)
            stopCapture()
        }
        captureOverlay?.setupTreeOwners()
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        try {
            windowManager.addView(captureOverlay, params)
        } catch (e: Exception) {
            captureOverlay = null
        }
    }

    fun startSwipeCapture() {
        if (captureOverlay != null) return
        if (!Settings.canDrawOverlays(context)) return

        captureOverlay = CaptureOverlayView(context, CaptureType.SWIPE) { points ->
            val start = points[0]
            val end = points[1]
            addNewSwipeMarker(start.first, start.second, end.first, end.second)
            stopCapture()
        }
        captureOverlay?.setupTreeOwners()
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        try {
            windowManager.addView(captureOverlay, params)
        } catch (e: Exception) {
            captureOverlay = null
        }
    }

    private fun stopCapture() {
        captureOverlay?.let {
            try { windowManager.removeView(it) } catch (e: Exception) {}
        }
        captureOverlay = null
    }

    fun addNewClickMarker(x: Float, y: Float) {
        scope.launch {
            val active = profileRepository.getActiveProfile() ?: return@launch
            val order = (profileRepository.getClickTargetsForProfile(active.id).size) +
                    (profileRepository.getSwipeTargetsForProfile(active.id).size)
            
            profileRepository.insertClickTarget(
                ClickTarget(
                    profileId = active.id,
                    x = x,
                    y = y,
                    delayMs = 0L,
                    label = "Tap ${order + 1}",
                    order = order
                )
            )
        }
    }

    fun addNewSwipeMarker(startX: Float, startY: Float, endX: Float, endY: Float) {
        scope.launch {
            val active = profileRepository.getActiveProfile() ?: return@launch
            val order = (profileRepository.getClickTargetsForProfile(active.id).size) +
                    (profileRepository.getSwipeTargetsForProfile(active.id).size)
            
            profileRepository.insertSwipeTarget(
                SwipeTarget(
                    profileId = active.id,
                    startX = startX,
                    startY = startY,
                    endX = endX,
                    endY = endY,
                    delayMs = 0L,
                    durationMs = 500L,
                    label = "Swipe ${order + 1}",
                    order = order
                )
            )
        }
    }

    fun deleteLastTarget() {
        scope.launch {
            val active = profileRepository.getActiveProfile() ?: return@launch
            val clicks = profileRepository.getClickTargetsForProfile(active.id)
            val swipes = profileRepository.getSwipeTargetsForProfile(active.id)
            
            val lastClick = clicks.maxByOrNull { it.order }
            val lastSwipe = swipes.maxByOrNull { it.order }
            
            if (lastClick != null && (lastSwipe == null || lastClick.order > lastSwipe.order)) {
                profileRepository.deleteClickTarget(lastClick)
            } else if (lastSwipe != null) {
                profileRepository.deleteSwipeTarget(lastSwipe)
            }
        }
    }

    fun clearActiveProfileTargets() {
        scope.launch {
            val active = profileRepository.getActiveProfile() ?: return@launch
            profileRepository.deleteAllTargetsForProfile(active.id)
        }
    }

    fun closeOverlay() {
        val stopIntent = Intent().apply {
            setClassName(context.packageName, "com.jo.autoclicker.service.OverlayService")
            action = "STOP_OVERLAY"
        }
        context.startService(stopIntent)
    }

    fun saveFabPosition(x: Int, y: Int) {
        scope.launch {
            preferencesRepository.saveFabPosition(x, y)
        }
    }

    fun updatePanelPositionRelativeToFab(fabX: Int, fabY: Int) {
        panelView?.let { panel ->
            val lp = panel.layoutParams as? WindowManager.LayoutParams ?: return
            val screenWidth = getScreenWidth()
            val screenHeight = getScreenHeight()
            val density = getDensity()
            
            val marginPx = (12 * density).toInt()
            val estPanelHeight = (110 * density).toInt()
            val maxPanelWidth = screenWidth - (2 * marginPx)

            var panelY = fabY + fabView!!.height + (8 * density).toInt()
            if (panelY + estPanelHeight > screenHeight) {
                panelY = fabY - estPanelHeight - (8 * density).toInt()
            }
            
            var panelX = fabX
            if (panelX + maxPanelWidth > screenWidth) {
                panelX = screenWidth - maxPanelWidth - marginPx
            }
            
            lp.x = panelX.coerceIn(0, (screenWidth - maxPanelWidth).coerceAtLeast(0))
            lp.y = panelY.coerceAtLeast(0)
            try {
                windowManager.updateViewLayout(panel, lp)
            } catch (e: Exception) {}
        }
    }

    private fun getScreenWidth(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds.width()
        } else {
            @Suppress("DEPRECATION")
            val display = windowManager.defaultDisplay
            val size = Point()
            @Suppress("DEPRECATION")
            display.getRealSize(size)
            size.x
        }
    }

    private fun getScreenHeight(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds.height()
        } else {
            @Suppress("DEPRECATION")
            val display = windowManager.defaultDisplay
            val size = Point()
            @Suppress("DEPRECATION")
            display.getRealSize(size)
            size.y
        }
    }

    private fun getDensity(): Float {
        return context.resources.displayMetrics.density
    }

    private fun observeActiveProfileTargets() {
        if (!_isServiceRunning.value || lifecycleOwner == null) return

        activeProfileJob?.cancel()
        activeProfileJob = scope.launch {
            profileRepository.getActiveProfileWithTargetsFlow().collect { activeWithTargets ->
                if (activeWithTargets != null && _markersVisible.value) {
                    recreateMarkers(activeWithTargets.clickTargets, activeWithTargets.swipeTargets)
                } else {
                    clearAllMarkers()
                }
            }
        }
    }

    private fun recreateMarkers(clicks: List<ClickTarget>, swipes: List<SwipeTarget>) {
        if (!_isServiceRunning.value || lifecycleOwner == null) return

        clearAllMarkers()
        if (!Settings.canDrawOverlays(context)) return
        
        clicks.forEach { click ->
            val marker = ClickMarkerView(
                context = context,
                clickTarget = click,
                onPositionChanged = { target, newX, newY ->
                    scope.launch {
                        profileRepository.updateClickTarget(target.copy(x = newX.toFloat(), y = newY.toFloat()))
                    }
                },
                onDoubleTap = {},
                onDelete = { target ->
                    scope.launch {
                        profileRepository.deleteClickTarget(target)
                    }
                }
            )
            clickMarkerList.add(marker)
            marker.setupTreeOwners()
            try {
                windowManager.addView(marker, buildMarkerLayoutParams(click.x.toInt() - 60, click.y.toInt() - 60, 120, 120))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        swipes.forEach { swipe ->
            val startMarker = SwipeStartMarkerView(
                context = context,
                swipeTarget = swipe,
                onPositionChanged = { target, newX, newY ->
                    scope.launch {
                        profileRepository.updateSwipeTarget(target.copy(startX = newX.toFloat(), startY = newY.toFloat()))
                    }
                },
                onDoubleTap = {},
                onDelete = { target ->
                    scope.launch {
                        profileRepository.deleteSwipeTarget(target)
                    }
                }
            )
            swipeStartMarkerList.add(startMarker)
            startMarker.setupTreeOwners()
            try {
                windowManager.addView(startMarker, buildMarkerLayoutParams(swipe.startX.toInt() - 60, swipe.startY.toInt() - 60, 120, 120))
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val endMarker = SwipeEndMarkerView(
                context = context,
                swipeTarget = swipe,
                onPositionChanged = { target, newX, newY ->
                    scope.launch {
                        profileRepository.updateSwipeTarget(target.copy(endX = newX.toFloat(), endY = newY.toFloat()))
                    }
                },
                onDoubleTap = {},
                onDelete = { target ->
                    scope.launch {
                        profileRepository.deleteSwipeTarget(target)
                    }
                }
            )
            swipeEndMarkerList.add(endMarker)
            endMarker.setupTreeOwners()
            try {
                windowManager.addView(endMarker, buildMarkerLayoutParams(swipe.endX.toInt() - 60, swipe.endY.toInt() - 60, 120, 120))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun clearAllMarkers() {
        clickMarkerList.forEach {
            try { windowManager.removeView(it) } catch (e: Exception) {}
        }
        clickMarkerList.clear()

        swipeStartMarkerList.forEach {
            try { windowManager.removeView(it) } catch (e: Exception) {}
        }
        swipeStartMarkerList.clear()

        swipeEndMarkerList.forEach {
            try { windowManager.removeView(it) } catch (e: Exception) {}
        }
        swipeEndMarkerList.clear()
    }

    private fun updateMarkersVisibility() {
        if (!_markersVisible.value) {
            clearAllMarkers()
        } else if (_isServiceRunning.value && lifecycleOwner != null) {
            observeActiveProfileTargets()
        }
    }

    private fun setTargetMarkersTouchable(touchable: Boolean) {
        val markers = clickMarkerList + swipeStartMarkerList + swipeEndMarkerList
        markers.forEach { marker ->
            val lp = marker.layoutParams as? WindowManager.LayoutParams ?: return@forEach
            lp.flags = if (touchable) {
                lp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            } else {
                lp.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            }
            try {
                windowManager.updateViewLayout(marker, lp)
            } catch (e: Exception) {}
        }
    }

    private fun View.setupTreeOwners() {
        val owner = lifecycleOwner ?: return
        this.setViewTreeLifecycleOwner(owner)
        this.setViewTreeViewModelStoreOwner(owner)
        this.setViewTreeSavedStateRegistryOwner(owner)
    }

    private fun buildLayoutParams(x: Int, y: Int, w: Int, h: Int): WindowManager.LayoutParams {
        val type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        return WindowManager.LayoutParams(
            w, h, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
    }

    private fun buildMarkerLayoutParams(x: Int, y: Int, w: Int, h: Int): WindowManager.LayoutParams {
        return buildLayoutParams(x, y, w, h).apply {
            if (_isExecuting.value) {
                flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            }
        }
    }
}
