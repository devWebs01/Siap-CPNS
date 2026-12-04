package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppWindowSize {
    CompactSmall,     // < 360.dp
    CompactStandard,  // 360.dp <= width < 600.dp
    Medium,           // 600.dp <= width < 840.dp (Foldables & Small Tablets)
    Expanded          // >= 840.dp (Large Tablets & Landscape Split-View)
}

object ResponsiveTokens {
    @Composable
    @ReadOnlyComposable
    fun horizontalScreenMargin(windowSize: AppWindowSize): Dp = when (windowSize) {
        AppWindowSize.CompactSmall -> 12.dp
        AppWindowSize.CompactStandard -> 16.dp
        AppWindowSize.Medium, AppWindowSize.Expanded -> 24.dp
    }

    @Composable
    @ReadOnlyComposable
    fun cardInnerPadding(windowSize: AppWindowSize): Dp = when (windowSize) {
        AppWindowSize.CompactSmall -> 12.dp
        AppWindowSize.CompactStandard -> 16.dp
        AppWindowSize.Medium, AppWindowSize.Expanded -> 20.dp
    }

    val maxReadableContentWidth: Dp = 680.dp
}

@Composable
fun calculateAppWindowSize(): AppWindowSize {
    return BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthDp = maxWidth
        when {
            widthDp < 360.dp -> AppWindowSize.CompactSmall
            widthDp < 600.dp -> AppWindowSize.CompactStandard
            widthDp < 840.dp -> AppWindowSize.Medium
            else -> AppWindowSize.Expanded
        }
    }
}
