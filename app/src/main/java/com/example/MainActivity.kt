package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.components.DealVerdictSheet
import com.example.ui.screens.DetectedProduct
import com.example.ui.screens.StoreBrowserScreen
import com.example.ui.theme.BuySmartTheme
import com.example.ui.theme.CanvasBlack

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BuySmartTheme {
                var inspectedProduct by remember { mutableStateOf<DetectedProduct?>(null) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CanvasBlack
                ) {
                    StoreBrowserScreen(
                        onInspectDeal = { product ->
                            inspectedProduct = product
                        }
                    )

                    inspectedProduct?.let { product ->
                        DealVerdictSheet(
                            product = product,
                            onDismiss = { inspectedProduct = null }
                        )
                    }
                }
            }
        }
    }
}
