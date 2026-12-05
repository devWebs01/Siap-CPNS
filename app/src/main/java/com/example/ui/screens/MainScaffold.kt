package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.AdaptiveScaffold
import com.example.ui.theme.SiapCpnsTheme

data class CpnsNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun MainScaffold(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    subtitle: String? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable () -> Unit,
) {
    AdaptiveScaffold(
        selectedTab = selectedTab,
        onSelectTab = onSelectTab,
        subtitle = subtitle,
        snackbarHostState = snackbarHostState,
    ) {
        content()
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun MainScaffoldMultiDevicePreview() {
    SiapCpnsTheme {
        MainScaffold(
            selectedTab = 0,
            onSelectTab = {},
            subtitle = "Kemenhut, Jalur Umum",
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Text(
                    text = "Tata Letak Utama CPNS 2026 Lintas Perangkat",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
