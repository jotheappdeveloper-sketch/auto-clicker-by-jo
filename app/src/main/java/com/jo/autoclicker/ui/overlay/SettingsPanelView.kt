package com.jo.autoclicker.ui.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jo.autoclicker.MainActivity
import com.jo.autoclicker.R
import com.jo.autoclicker.ui.theme.AutoClickerTheme

@SuppressLint("ViewConstructor")
class SettingsPanelView(
    context: Context,
    private val overlayManager: OverlayManager
) : FrameLayout(context) {

    init {
        isClickable = true
        val composeView = ComposeView(context).apply {
            isClickable = false
            isFocusable = false
            layoutParams = LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
            setContent {
                AutoClickerTheme {
                    PanelContent()
                }
            }
        }
        addView(composeView)
    }

    @Composable
    private fun PanelContent() {
        val markersVisible by overlayManager.markersVisible.collectAsState()
        val scrollState = rememberScrollState()
        val maxPanelWidth = (LocalConfiguration.current.screenWidthDp - 24).dp

        Row(
            modifier = Modifier
                .widthIn(max = maxPanelWidth)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xEE303030))
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            PanelActionButton(
                label = stringResource(R.string.open_app),
                icon = Icons.Default.Home,
                iconTint = Color.White,
                contentDescription = "Open App",
                onClick = {
                    val intent = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    context.startActivity(intent)
                }
            )
            PanelActionButton(
                label = "Click",
                icon = Icons.Default.AddCircle,
                iconTint = Color.White,
                contentDescription = "Add Click",
                onClick = { overlayManager.startClickCapture() }
            )
            PanelActionButton(
                label = "Swipe",
                icon = Icons.AutoMirrored.Filled.TrendingFlat,
                iconTint = Color.White,
                contentDescription = "Add Swipe",
                onClick = { overlayManager.startSwipeCapture() }
            )
            PanelActionButton(
                label = "Undo",
                icon = Icons.Default.RemoveCircleOutline,
                iconTint = Color.White,
                contentDescription = "Delete Last",
                onClick = { overlayManager.deleteLastTarget() }
            )
            PanelActionButton(
                label = if (markersVisible) "Hide" else "Show",
                icon = if (markersVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                iconTint = Color.White,
                contentDescription = "Toggle Visibility",
                onClick = { overlayManager.toggleMarkersVisibility() }
            )
            PanelActionButton(
                label = "Close",
                icon = Icons.Default.Close,
                iconTint = Color(0xFFFF6B6B),
                contentDescription = "Close",
                onClick = { overlayManager.closeOverlay() }
            )
        }
    }

    @Composable
    private fun PanelActionButton(
        label: String,
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        iconTint: Color,
        contentDescription: String,
        onClick: () -> Unit
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(48.dp)
        ) {
            IconButton(onClick = onClick, modifier = Modifier.size(40.dp)) {
                Icon(imageVector = icon, contentDescription = contentDescription, tint = iconTint)
            }
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
