package com.jo.autoclicker.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jo.autoclicker.ui.theme.AutoClickerTheme

enum class CaptureType { CLICK, SWIPE }

@SuppressLint("ViewConstructor")
class CaptureOverlayView(
    context: Context,
    private val type: CaptureType,
    private val onCaptured: (List<Pair<Float, Float>>) -> Unit
) : FrameLayout(context) {

    private data class CapturePoint(
        val rawX: Float,
        val rawY: Float,
        val localX: Float,
        val localY: Float
    )

    private val points = mutableStateListOf<CapturePoint>()
    private var currentPoint by mutableStateOf<CapturePoint?>(null)
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    init {
        val composeView = ComposeView(context).apply {
            setContent {
                AutoClickerTheme {
                    CaptureContent()
                }
            }
        }
        addView(composeView)
    }

    @Composable
    private fun CaptureContent() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x1AFFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            val start = points.getOrNull(0)
            val end = points.getOrNull(1) ?: currentPoint.takeIf { start != null }

            Canvas(modifier = Modifier.fillMaxSize()) {
                if (start != null && end != null) {
                    drawLine(
                        color = Color(0xCCFFFFFF),
                        start = Offset(start.localX, start.localY),
                        end = Offset(end.localX, end.localY),
                        strokeWidth = 6f
                    )
                }

                start?.let {
                    drawCircle(
                        color = if (type == CaptureType.SWIPE) Color(0xCC66D9A0) else Color(0xCC7C8BFF),
                        radius = 28f,
                        center = Offset(it.localX, it.localY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 8f,
                        center = Offset(it.localX, it.localY)
                    )
                }

                if (type == CaptureType.SWIPE) {
                    end?.let {
                        drawCircle(
                            color = Color(0xCCFF6B6B),
                            radius = 28f,
                            center = Offset(it.localX, it.localY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 8f,
                            center = Offset(it.localX, it.localY)
                        )
                    }
                }
            }

            val message = when (type) {
                CaptureType.CLICK -> "Tap to place Click marker"
                CaptureType.SWIPE -> if (points.isEmpty()) {
                    "Press, drag, and release to place Swipe"
                } else {
                    "Release at Swipe END"
                }
            }
            Text(
                text = message,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.background(Color(0x80000000))
            )
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        return when (type) {
            CaptureType.CLICK -> handleClickCapture(event)
            CaptureType.SWIPE -> handleSwipeCapture(event)
        }
    }

    private fun handleClickCapture(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                points.clear()
                currentPoint = event.toCapturePoint()
                points.add(currentPoint!!)
                return true
            }

            MotionEvent.ACTION_UP -> {
                val point = points.firstOrNull() ?: event.toCapturePoint()
                onCaptured(listOf(point.rawX to point.rawY))
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                points.clear()
                currentPoint = null
                return true
            }
        }
        return true
    }

    private fun handleSwipeCapture(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                points.clear()
                currentPoint = event.toCapturePoint()
                points.add(currentPoint!!)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                currentPoint = event.toCapturePoint()
                return true
            }

            MotionEvent.ACTION_UP -> {
                val start = points.firstOrNull() ?: return true
                val end = event.toCapturePoint()
                currentPoint = end

                val dx = end.rawX - start.rawX
                val dy = end.rawY - start.rawY
                if (dx * dx + dy * dy > touchSlop * touchSlop) {
                    points.add(end)
                    onCaptured(listOf(start.rawX to start.rawY, end.rawX to end.rawY))
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                points.clear()
                currentPoint = null
                return true
            }
        }
        return true
    }

    private fun MotionEvent.toCapturePoint(): CapturePoint {
        return CapturePoint(
            rawX = rawX,
            rawY = rawY,
            localX = x,
            localY = y
        )
    }
}
