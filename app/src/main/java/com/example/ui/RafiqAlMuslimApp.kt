package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AppDestination
import com.example.data.BottomTab
import com.example.ui.components.CityPickerSheet
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SectionsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.screens.WirdScreen

private data class NavItemSpec(
    val tab: BottomTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun RafiqAlMuslimApp(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.messageToast) {
        val message = uiState.messageToast
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeToastMessage()
        }
    }

    val navItems = remember {
        listOf(
            NavItemSpec(BottomTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavItemSpec(BottomTab.SECTIONS, R.string.nav_sections, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_sections"),
            NavItemSpec(BottomTab.TASBIH, R.string.nav_tasbih, Icons.Rounded.Fingerprint, Icons.Outlined.Fingerprint, "nav_tasbih"),
            NavItemSpec(BottomTab.ABOUT, R.string.nav_about, Icons.Rounded.Info, Icons.Outlined.Info, "nav_about")
        )
    }

    val showBottomBar = uiState.currentDestination is AppDestination.Tab

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                val activeTab = (uiState.currentDestination as AppDestination.Tab).tab
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    navItems.forEach { item ->
                        val selected = activeTab == item.tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = uiState.currentDestination,
                label = "app_destination_transition"
            ) { destination ->
                when (destination) {
                    is AppDestination.Tab -> when (destination.tab) {
                        BottomTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onOpenCityPicker = viewModel::openCityPicker,
                            onNavigate = viewModel::navigateTo,
                            onNextDhikr = viewModel::nextDailyDhikr,
                            onShowMessage = viewModel::showToastMessage
                        )
                        BottomTab.SECTIONS -> SectionsScreen(
                            onNavigate = viewModel::navigateTo
                        )
                        BottomTab.TASBIH -> TasbihScreen(
                            uiState = uiState,
                            onIncrement = viewModel::incrementTasbih,
                            onReset = viewModel::resetTasbih,
                            onSelectTarget = viewModel::selectTasbihTarget,
                            onSelectPhrase = viewModel::selectTasbihPhrase
                        )
                        BottomTab.ABOUT -> AboutScreen()
                    }
                    AppDestination.PrayerTimes -> PrayerTimesScreen(
                        uiState = uiState,
                        onOpenCityPicker = viewModel::openCityPicker,
                        onBack = viewModel::navigateBack
                    )
                    AppDestination.Adhkar -> AdhkarScreen(
                        uiState = uiState,
                        onIncrementDhikr = viewModel::incrementDhikrProgress,
                        onResetCategory = viewModel::resetDhikrCategory,
                        onShowMessage = viewModel::showToastMessage,
                        onBack = viewModel::navigateBack
                    )
                    AppDestination.Quran -> QuranScreen(
                        uiState = uiState,
                        onAdjustFontSize = viewModel::adjustQuranFontSize,
                        onBack = viewModel::navigateBack
                    )
                    AppDestination.Duas -> DuasScreen(
                        onShowMessage = viewModel::showToastMessage,
                        onBack = viewModel::navigateBack
                    )
                    AppDestination.Wird -> WirdScreen(
                        uiState = uiState,
                        onSetGoal = viewModel::setWirdGoal,
                        onAdjustDone = viewModel::adjustWirdDone,
                        onBack = viewModel::navigateBack
                    )
                    AppDestination.Tracker -> TrackerScreen(
                        uiState = uiState,
                        onToggleItem = viewModel::toggleTrackerItem,
                        onBack = viewModel::navigateBack
                    )
                }
            }
        }
    }

    if (uiState.showCityPicker) {
        CityPickerSheet(
            selectedCity = uiState.city,
            onSelect = viewModel::selectCity,
            onDismiss = viewModel::dismissCityPicker
        )
    }
}
