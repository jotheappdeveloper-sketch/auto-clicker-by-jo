package com.jo.autoclicker.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.jo.autoclicker.domain.model.ProfileWithTargets
import com.jo.autoclicker.domain.model.StopMode
import com.jo.autoclicker.domain.model.TargetMode
import com.jo.autoclicker.domain.repository.ProfileRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlin.coroutines.resume
import javax.inject.Inject

@AndroidEntryPoint
class AutoClickerService : AccessibilityService() {

    @Inject
    lateinit var profileRepository: ProfileRepository

    private var job: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    companion object {
        var isServiceConnected = false
            private set

        var isExecuting = false
            private set
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                "com.jo.autoclicker.ACTION_START_AUTOMATION" -> startAutomation()
                "com.jo.autoclicker.ACTION_STOP_AUTOMATION" -> stopAutomation()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            addAction("com.jo.autoclicker.ACTION_START_AUTOMATION")
            addAction("com.jo.autoclicker.ACTION_STOP_AUTOMATION")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceConnected = true
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isServiceConnected = false
        stopAutomation()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(receiver)
        serviceScope.cancel()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    private fun startAutomation() {
        if (isExecuting) return
        
        if (!isServiceConnected) {
            Toast.makeText(this, "Accessibility Service not connected properly.", Toast.LENGTH_SHORT).show()
            return
        }

        isExecuting = true
        
        // Broadcast that we started
        sendBroadcast(Intent("com.jo.autoclicker.ACTION_AUTOMATION_STARTED").apply {
            setPackage(packageName)
        })

        job = serviceScope.launch {
            val activeProfile = profileRepository.getActiveProfileWithTargets() ?: run {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AutoClickerService, "No active profile found.", Toast.LENGTH_SHORT).show()
                }
                stopAutomation()
                return@launch
            }
            
            if (activeProfile.clickTargets.isEmpty() && activeProfile.swipeTargets.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AutoClickerService, "No targets defined for this profile.", Toast.LENGTH_SHORT).show()
                }
                stopAutomation()
                return@launch
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(this@AutoClickerService, "Automation Started: ${activeProfile.profile.name}", Toast.LENGTH_SHORT).show()
            }
            runAutomationLoop(activeProfile)
        }
    }

    private fun stopAutomation() {
        job?.cancel()
        job = null
        isExecuting = false
        // Broadcast that we stopped
        sendBroadcast(Intent("com.jo.autoclicker.ACTION_AUTOMATION_STOPPED").apply {
            setPackage(packageName)
        })
    }

    private suspend fun runAutomationLoop(active: ProfileWithTargets) {
        val profile = active.profile
        val clickTargets = active.clickTargets.sortedBy { it.order }
        val swipeTargets = active.swipeTargets.sortedBy { it.order }

        val startTime = System.currentTimeMillis()
        var cyclesCount = 0

        try {
            while (currentCoroutineContext().isActive) {
                if (profile.stopMode == StopMode.TIMER) {
                    val elapsed = System.currentTimeMillis() - startTime
                    val limitMs = profile.stopTimeMinutes * 60 * 1000L
                    if (elapsed >= limitMs) {
                        break
                    }
                }

                if (profile.stopMode == StopMode.CYCLE_COUNT && cyclesCount >= profile.stopCycles) {
                    break
                }

                if (profile.mode == TargetMode.SINGLE) {
                    if (clickTargets.isNotEmpty()) {
                        val firstClick = clickTargets.first()
                        delay(firstClick.delayMs)
                        performClick(firstClick.x, firstClick.y)
                        delay(profile.clickDelayMs)
                    } else if (swipeTargets.isNotEmpty()) {
                        val firstSwipe = swipeTargets.first()
                        delay(firstSwipe.delayMs)
                        performSwipe(
                            firstSwipe.startX, firstSwipe.startY,
                            firstSwipe.endX, firstSwipe.endY,
                            firstSwipe.durationMs
                        )
                        delay(profile.swipeDelayMs)
                    } else {
                        break
                    }
                } else {
                    val totalTargets = clickTargets.size + swipeTargets.size
                    for (i in 0 until totalTargets) {
                        if (!currentCoroutineContext().isActive) break

                        val click = clickTargets.firstOrNull { it.order == i }
                        if (click != null) {
                            delay(click.delayMs)
                            performClick(click.x, click.y)
                            delay(profile.clickDelayMs)
                            continue
                        }

                        val swipe = swipeTargets.firstOrNull { it.order == i }
                        if (swipe != null) {
                            delay(swipe.delayMs)
                            performSwipe(
                                swipe.startX, swipe.startY,
                                swipe.endX, swipe.endY,
                                swipe.durationMs
                            )
                            delay(profile.swipeDelayMs)
                        }
                    }
                }
                cyclesCount++
            }
        } catch (e: CancellationException) {
            // Loop cancelled
        } finally {
            stopAutomation()
        }
    }

    private suspend fun performClick(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 50L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val result = dispatchGestureAndWait(gesture)
        if (!result) {
            Toast.makeText(this, "Click dispatch failed at ($x, $y)", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun performSwipe(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long) {
        val path = Path().apply { moveTo(startX, startY); lineTo(endX, endY) }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val result = dispatchGestureAndWait(gesture)
        if (!result) {
            Toast.makeText(this, "Swipe dispatch failed", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun dispatchGestureAndWait(gesture: GestureDescription): Boolean {
        return suspendCancellableCoroutine { continuation ->
            var resumed = false
            fun resumeOnce(result: Boolean) {
                if (!resumed && continuation.isActive) {
                    resumed = true
                    continuation.resume(result)
                }
            }

            val dispatched = dispatchGesture(
                gesture,
                object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        resumeOnce(true)
                    }

                    override fun onCancelled(gestureDescription: GestureDescription?) {
                        resumeOnce(false)
                    }
                },
                null
            )

            if (!dispatched) {
                resumeOnce(false)
            }
        }
    }
}
