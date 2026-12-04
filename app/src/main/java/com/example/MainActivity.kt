package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.LiveStoreCheckerScreen
import com.example.ui.screens.MyAppsScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.PriceScoutTheme
import com.example.ui.viewmodel.PriceScoutViewModel

const val ROUTE_COMPARE = "compare"
const val ROUTE_WATCHLIST = "watchlist"
const val ROUTE_MY_APPS = "my_apps"
const val ROUTE_LIVE_CHECKER = "live_checker"

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    TopDestination(
        route = ROUTE_COMPARE,
        labelRes = R.string.tab_compare,
        selectedIcon = Icons.Filled.CompareArrows,
        unselectedIcon = Icons.Outlined.CompareArrows,
        testTag = "nav_compare"
    ),
    TopDestination(
        route = ROUTE_WATCHLIST,
        labelRes = R.string.tab_watchlist,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_watchlist"
    ),
    TopDestination(
        route = ROUTE_MY_APPS,
        labelRes = R.string.tab_stores,
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "nav_my_apps"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PriceScoutTheme {
                PriceScoutApp()
            }
        }
    }
}

@Composable
fun PriceScoutApp(
    viewModel: PriceScoutViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val checkerState by viewModel.checkerState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showNavigationChrome = currentRoute != ROUTE_LIVE_CHECKER

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = if (showNavigationChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showNavigationChrome && !isExpandedWidth) {
                    NavigationBar {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = backStackEntry?.destination?.hierarchy?.any {
                                it.route == dest.route
                            } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationChrome && isExpandedWidth) {
                    NavigationRail {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = backStackEntry?.destination?.hierarchy?.any {
                                it.route == dest.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_COMPARE
                ) {
                    composable(ROUTE_COMPARE) {
                        CompareScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onStartCompare = { query, openLive ->
                                viewModel.startCompareForQuery(
                                    rawQuery = query,
                                    openLiveChecker = openLive,
                                    onCheckerReady = {
                                        navController.navigate(ROUTE_LIVE_CHECKER) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            },
                            onSelectItem = viewModel::selectItem,
                            onOpenLiveChecker = { item, storeId ->
                                viewModel.openLiveCheckerForItem(item, storeId) {
                                    navController.navigate(ROUTE_LIVE_CHECKER) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onSaveManualQuote = viewModel::saveManualQuote,
                            onRemoveQuote = viewModel::removeQuote,
                            onNavigateToStores = { navigateTopLevel(ROUTE_MY_APPS) }
                        )
                    }

                    composable(ROUTE_WATCHLIST) {
                        WatchlistScreen(
                            uiState = uiState,
                            onInspectItem = { itemId ->
                                viewModel.selectItem(itemId)
                                navigateTopLevel(ROUTE_COMPARE)
                            },
                            onRecheckLive = { item ->
                                viewModel.openLiveCheckerForItem(item) {
                                    navController.navigate(ROUTE_LIVE_CHECKER) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onTogglePin = viewModel::toggleItemPinned,
                            onUpdateTargetPrice = viewModel::updateTargetPrice,
                            onDeleteItem = viewModel::deleteItem
                        )
                    }

                    composable(ROUTE_MY_APPS) {
                        MyAppsScreen(
                            uiState = uiState,
                            onToggleStore = viewModel::toggleStoreActive,
                            onDeleteStore = viewModel::deleteStore,
                            onAddCustomStore = viewModel::addCustomStore,
                            onAddPresetStore = viewModel::addPresetStore,
                            onSetCurrency = viewModel::setCurrencySymbol,
                            onSetAutoClearCache = viewModel::setAutoClearCache,
                            onClearCacheNow = viewModel::clearCacheNow
                        )
                    }

                    composable(ROUTE_LIVE_CHECKER) {
                        val activeSession = checkerState
                        if (activeSession != null) {
                            val currentItemWithQuotes = uiState.trackedItems.firstOrNull {
                                it.item.id == activeSession.itemId
                            }
                            LiveStoreCheckerScreen(
                                checkerState = activeSession,
                                activeStores = uiState.activeStores,
                                itemWithQuotes = currentItemWithQuotes,
                                currencySymbol = uiState.currencySymbol,
                                onSwitchStore = viewModel::switchCheckerStore,
                                onProgressUpdate = viewModel::updateCheckerProgress,
                                onPricesDetected = viewModel::updateDetectedPrices,
                                onSaveQuote = viewModel::saveQuoteFromChecker,
                                onBackToComparison = {
                                    viewModel.closeLiveChecker()
                                    navController.popBackStack()
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}
}
