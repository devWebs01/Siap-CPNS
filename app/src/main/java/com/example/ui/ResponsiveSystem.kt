package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.components.IconBadgeSquare
import com.example.ui.screens.CpnsNavTab
import com.example.ui.theme.SiapCpnsTheme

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
fun rememberAppWindowSize(): AppWindowSize {
    val configuration = LocalConfiguration.current
    val widthDp = configuration.screenWidthDp.dp
    return remember(widthDp) {
        when {
            widthDp < 360.dp -> AppWindowSize.CompactSmall
            widthDp < 600.dp -> AppWindowSize.CompactStandard
            widthDp < 840.dp -> AppWindowSize.Medium
            else -> AppWindowSize.Expanded
        }
    }
}

val BoxWithConstraintsScope.appWindowSize: AppWindowSize
    get() = when {
        maxWidth < 360.dp -> AppWindowSize.CompactSmall
        maxWidth < 600.dp -> AppWindowSize.CompactStandard
        maxWidth < 840.dp -> AppWindowSize.Medium
        else -> AppWindowSize.Expanded
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveScaffold(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    subtitle: String? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (AppWindowSize) -> Unit,
) {
    val tabs = remember {
        listOf(
            CpnsNavTab("Hari Ini", Icons.Filled.Home, Icons.Outlined.Home, "nav_dashboard"),
            CpnsNavTab("Latihan", Icons.Filled.AssignmentTurnedIn, Icons.Outlined.AssignmentTurnedIn, "nav_practice"),
            CpnsNavTab("Tutor AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tutor_ai"),
            CpnsNavTab("Profil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val windowSize = appWindowSize
        val useRail = windowSize == AppWindowSize.Medium || windowSize == AppWindowSize.Expanded

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.statusBarsPadding()) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                IconBadgeSquare(
                                    icon = Icons.Filled.VerifiedUser,
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    size = 34.dp,
                                )
                                Column {
                                    Text(
                                        text = "Siap CPNS 2026",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.height(64.dp),
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { onSelectTab(index) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        tabs.forEachIndexed { index, tab ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { onSelectTab(index) },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                    disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    content(windowSize)
                }
            }
        }
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun AdaptiveScaffoldMultiDevicePreview() {
    SiapCpnsTheme {
        AdaptiveScaffold(
            selectedTab = 0,
            onSelectTab = {},
            subtitle = "Kemenhut • Jalur Umum",
        ) { windowSize ->
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                Text(
                    text = "Mode Layar: $windowSize",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
