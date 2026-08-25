package com.jo.autoclicker.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.jo.autoclicker.ui.theme.AutoClickerTheme

@SuppressLint("ViewConstructor")
class FloatingFabView(
    context: Context,
    private val overlayManager: OverlayManager
) : FrameLayout(context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDraggingInternal = false
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val touchSlopSquared = touchSlop * touchSlop

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean {
            return true
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            overlayManager.toggleAutomation()
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            overlayManager.togglePanel()
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
            overlayManager.togglePanel()
            return true
        }
    })

    init {
        isClickable = true
        val composeView = ComposeView(context).apply {
            // Let touch events pass through to the FrameLayout
            isClickable = false
            isFocusable = false
            setContent {
                AutoClickerTheme {
                    FabContent()
                }
            }
        }
        addView(composeView)
    }

    @Composable
    private fun FabContent() {
        // Collect state from overlayManager
        val isExecuting by overlayManager.isExecuting.collectAsState()
        
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xCC303030)) // smoked grey
                .border(2.dp, Color.White, CircleShape), // white outer border
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isExecuting) Icons.Outlined.Stop else Icons.Outlined.RadioButtonChecked,
                contentDescription = "FAB",
                tint = if (isExecuting) Color(0xFFFF6B6B) else Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val lp = layoutParams as? WindowManager.LayoutParams ?: return super.dispatchTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                initialX = lp.x
                initialY = lp.y
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                isDraggingInternal = false
                gestureDetector.onTouchEvent(event)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - initialTouchX
                val dy = event.rawY - initialTouchY
                if (!isDraggingInternal && dx * dx + dy * dy > touchSlopSquared) {
                    isDraggingInternal = true
                }

                if (isDraggingInternal) {
                    lp.x = initialX + (event.rawX - initialTouchX).toInt()
                    lp.y = initialY + (event.rawY - initialTouchY).toInt()
                    try {
                        windowManager.updateViewLayout(this, lp)
                        overlayManager.updatePanelPositionRelativeToFab(lp.x, lp.y)
                    } catch (e: Exception) {
                        isDraggingInternal = false
                    }
                    return true
                }

                gestureDetector.onTouchEvent(event)
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isDraggingInternal) {
                    overlayManager.saveFabPosition(lp.x, lp.y)
                    isDraggingInternal = false
                    return true
                }

                gestureDetector.onTouchEvent(event)
                return true
            }

            else -> {
                gestureDetector.onTouchEvent(event)
                return true
            }
        }

        return true
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            return true
        }

        return super.onTouchEvent(event)
    }
}
