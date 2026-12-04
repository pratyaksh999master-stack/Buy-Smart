package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.StoreMallDirectory
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.StoreAppEntity
import com.example.data.model.StoreDirectory
import com.example.data.model.StorePreset
import com.example.ui.components.StoreAvatarBadge
import com.example.ui.theme.MonoFontFamily
import com.example.ui.util.PriceFormatters
import com.example.ui.viewmodel.MainUiState

private val CURRENCY_OPTIONS = listOf("₹" to "INR", "$" to "USD", "€" to "EUR", "£" to "GBP")

private val CUSTOM_ACCENT_COLORS = listOf(
    0xFF0B6E4F,
    0xFF2563EB,
    0xFFE86A33,
    0xFF7C3AED,
    0xFFDB2777,
    0xFF0891B2
)

private val STORE_DISCOUNTS = mapOf(
    "amazon.in" to "Up to 15% Bank Offer",
    "amazon" to "Up to 15% Bank Offer",
    "flipkart" to "Extra ₹500 Off Deals",
    "blinkit" to "10-Min Grocery Deal",
    "zepto" to "Free Delivery + Deals",
    "bigbasket" to "Up to 20% Off",
    "instamart" to "Flash Saver Offers",
    "jiomart" to "Cashback Offers",
    "myntra" to "Extra 10% Coupon"
)

private val PREMIUM_ONLY_STORES = setOf("zepto", "myntra", "ajio")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppsScreen(
    uiState: MainUiState,
    onToggleStore: (StoreAppEntity) -> Unit,
    onDeleteStore: (StoreAppEntity) -> Unit,
    onAddCustomStore: (name: String, category: String, urlTemplate: String, accentHex: Long) -> Unit,
    onAddPresetStore: (StorePreset) -> Unit,
    onSetCurrency: (String) -> Unit,
    onSetAutoClearCache: (Boolean) -> Unit,
    onClearCacheNow: () -> Unit,
    isDarkBlackMode: Boolean = true,
    onToggleThemeMode: ((Boolean) -> Unit)? = null,
    isPremiumPlan: Boolean = false,
    onTogglePlanMode: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var localDarkMode by remember { mutableStateOf(isDarkBlackMode) }
    var localPremiumPlan by remember { mutableStateOf(isPremiumPlan) }
    val effectiveDarkMode = onToggleThemeMode?.let { isDarkBlackMode } ?: localDarkMode
    val effectivePremiumPlan = onTogglePlanMode?.let { isPremiumPlan } ?: localPremiumPlan

    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showDirectorySheet by remember { mutableStateOf(false) }

    val uniqueStores = remember(uiState.allStores) {
        uiState.allStores.distinctBy { it.id }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Store Apps",
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = effectivePremiumPlan,
                                onClick = {
                                    val next = !effectivePremiumPlan
                                    localPremiumPlan = next
                                    onTogglePlanMode?.invoke(next)
                                },
                                label = {
                                    Text(
                                        text = if (effectivePremiumPlan) "Premium" else "Free",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                            FilterChip(
                                selected = effectiveDarkMode,
                                onClick = {
                                    val next = !effectiveDarkMode
                                    localDarkMode = next
                                    onToggleThemeMode?.invoke(next)
                                },
                                label = {
                                    Text(
                                        text = if (effectiveDarkMode) "Black" else "White",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }

                    Text(
                        text = "Add any store to compare in one place without installing extra apps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Storage Guard Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SdStorage,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Storage Guard • Zero Signup",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Local footprint: ${PriceFormatters.formatBytes(uiState.storageFootprintBytes)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onClearCacheNow,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("clear_cache_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CleaningServices,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Clean",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "Auto-clear browser cache on exit",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = "Keeps store checks guest-only & storage ultra-light",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.autoClearCache,
                                onCheckedChange = onSetAutoClearCache,
                                modifier = Modifier.testTag("auto_clear_cache_switch")
                            )
                        }
                    }
                }
            }

            // Currency Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PREFERRED CURRENCY",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CURRENCY_OPTIONS.forEach { (symbol, code) ->
                            FilterChip(
                                selected = uiState.currencySymbol == symbol,
                                onClick = { onSetCurrency(
