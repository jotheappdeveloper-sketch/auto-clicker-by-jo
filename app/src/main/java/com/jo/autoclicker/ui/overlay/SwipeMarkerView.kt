package com.jo.autoclicker.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jo.autoclicker.domain.model.SwipeTarget
import com.jo.autoclicker.ui.theme.AutoClickerTheme

@SuppressLint("ViewConstructor")
class SwipeStartMarkerView(
    context: Context,
    val swipeTarget: SwipeTarget,
    private val onPositionChanged: (SwipeTarget, Int, Int) -> Unit,
    private val onDoubleTap: (SwipeTarget) -> Unit,
    private val onDelete: (SwipeTarget) -> Unit
) : FrameLayout(context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging by mutableStateOf(false)

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            onDoubleTap(swipeTarget)
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            onDelete(swipeTarget)
        }
    })

    init {
        val composeView = ComposeView(context).apply {
            setContent {
                AutoClickerTheme {
                    MarkerContent()
                }
            }
        }
        addView(composeView)
    }

    @Composable
    private fun MarkerContent() {
        val scale by animateFloatAsState(if (isDragging) 1.2f else 1f)
        val backgroundColor = if (isDragging) Color(0xCC66D9A0) else Color(0x8066D9A0)

        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(backgroundColor) // green tint for start
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "S${swipeTarget.order + 1}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!isAttachedToWindow) return false
        val lp = layoutParams as? WindowManager.LayoutParams ?: return false

        when (ev.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = lp.x
                initialY = lp.y
                initialTouchX = ev.rawX
                initialTouchY = ev.rawY
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.rawX - initialTouchX
                val dy = ev.rawY - initialTouchY
                if (dx * dx + dy * dy > 25) {
                    isDragging = true
                    return true
                }
            }
        }
        return super.onInterceptTouchEvent(ev)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (gestureDetector.onTouchEvent(event)) {
            return true
        }

        if (!isAttachedToWindow) return false
        val lp = layoutParams as? WindowManager.LayoutParams ?: return false

        when (event.action) {
            MotionEvent.ACTION_MOVE -> {
                if (isDragging) {
                    lp.x = initialX + (event.rawX - initialTouchX).toInt()
                    lp.y = initialY + (event.rawY - initialTouchY).toInt()
                    try {
                        windowManager.updateViewLayout(this, lp)
                    } catch (e: Exception) {
                        isDragging = false
                    }
                }
            }
            MotionEvent.ACTION_UP -> {
                if (isDragging) {
                    onPositionChanged(swipeTarget, lp.x + width / 2, lp.y + height / 2)
                    isDragging = false
                }
            }
        }
        return true
    }
}

@SuppressLint("ViewConstructor")
class SwipeEndMarkerView(
    context: Context,
    val swipeTarget: SwipeTarget,
    private val onPositionChanged: (SwipeTarget, Int, Int) -> Unit,
    private val onDoubleTap: (SwipeTarget) -> Unit,
    private val onDelete: (SwipeTarget) -> Unit
) : FrameLayout(context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging by mutableStateOf(false)

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            onDoubleTap(swipeTarget)
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            onDelete(swipeTarget)
        }
    })

    init {
        val composeView = ComposeView(context).apply {
            setContent {
                AutoClickerTheme {
                    MarkerContent()
                }
            }
        }
        addView(composeView)
    }

    @Composable
    private fun MarkerContent() {
        val scale by animateFloatAsState(if (isDragging) 1.2f else 1f)
        val backgroundColor = if (isDragging) Color(0xCCFF6B6B) else Color(0x80FF6B6B)

        Box(
            modifier = Modifier
                .size(48.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(backgroundColor) // red tint for end
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "E${swipeTarget.order + 1}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (!isAttachedToWindow) return false
        val lp = layoutParams as? WindowManager.LayoutParams ?: return false

        when (ev.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = lp.x
                initialY = lp.y
                initialTouchX = ev.rawX
                initialTouchY = ev.rawY
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.rawX - initialTouchX
                val dy = ev.rawY - initialTouchY
                if (dx * dx + dy * dy > 25) {
                    isDragging = true
                    return true
                }
            }
        }
        return super.onInterceptTouchEvent(ev)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (gestureDetector.onTouchEvent(event)) {
            return true
        }

        if (!isAttachedToWindow) return false
        val lp = layoutParams as? WindowManager.LayoutParams ?: return false

        when (event.action) {
            MotionEvent.ACTION_MOVE -> {
                if (isDragging) {
                    lp.x = initialX + (event.rawX - initialTouchX).toInt()
                    lp.y = initialY + (event.rawY - initialTouchY).toInt()
                    try {
                        windowManager.updateViewLayout(this, lp)
                    } catch (e: Exception) {
                        isDragging = false
                    }
                }
            }
            MotionEvent.ACTION_UP -> {
                if (isDragging) {
                    onPositionChanged(swipeTarget, lp.x + width / 2, lp.y + height / 2)
                    isDragging = false
                }
            }
        }
        return true
    }
}
