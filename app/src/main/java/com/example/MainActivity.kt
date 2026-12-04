package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.MyAppsScreen
import com.example.ui.theme.BuySmartTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkBlackMode by remember { mutableStateOf(true) }
            var isPremiumPlan by remember { mutableStateOf(false) }

            BuySmartTheme(darkTheme = isDarkBlackMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val mainViewModel: MainViewModel = viewModel()
                    val uiState by mainViewModel.uiState.collectAsState()

                    MyAppsScreen(
                        uiState = uiState,
                        onToggleStore = { store -> mainViewModel.onToggleStore(store) },
                        onDeleteStore = { store -> mainViewModel.onDeleteStore(store) },
                        onAddCustomStore = { name, category, urlTemplate, accentHex ->
                            mainViewModel.onAddCustomStore(name, category, urlTemplate, accentHex)
                        },
                        onAddPresetStore = { preset ->
                            mainViewModel.onAddPresetStore(preset)
                        },
                        onSetCurrency = { symbol ->
                            mainViewModel.onSetCurrency(symbol)
                        },
                        onSetAutoClearCache = { enabled ->
                            mainViewModel.onSetAutoClearCache(enabled)
                        },
                        onClearCacheNow = {
                            mainViewModel.onClearCacheNow()
                        },
                        isDarkBlackMode = isDarkBlackMode,
                        onToggleThemeMode = { isDarkBlackMode = it },
                        isPremiumPlan = isPremiumPlan,
                        onTogglePlanMode = { isPremiumPlan = it }
                    )
                }
            }
        }
    }
}
