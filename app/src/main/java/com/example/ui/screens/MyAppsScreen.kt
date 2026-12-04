package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

data class StoreItem(
    val id: String,
    val name: String,
    val category: String,
    val discountBadge: String,
    val enabled: Boolean = true,
    val isPremiumOnly: Boolean = false,
    val accentHex: String = "#10B981"
)

data class PresetStore(
    val name: String,
    val category: String,
    val urlTemplate: String,
    val accentHex: String,
    val discountBadge: String = "Up to 25% OFF",
    val isPremiumOnly: Boolean = false
)

data class MyAppsUiState(
    val stores: List<StoreItem> = defaultIndianStores(),
    val presetStores: List<PresetStore> = defaultIndianPresets(),
    val currencySymbol: String = "₹",
    val autoClearCache: Boolean = true,
    val cacheSizeLabel: String = "14.2 MB"
)

fun defaultIndianStores(): List<StoreItem> = listOf(
    StoreItem("blinkit", "Blinkit", "Quick Commerce", "10-min • Up to 30% OFF", true, false, "#FACC15"),
    StoreItem("zepto", "Zepto", "Quick Commerce", "10-min • ₹100 OFF", true, false, "#A855F7"),
    StoreItem("instamart", "Swiggy Instamart", "Quick Commerce", "Fast • Up to 25% OFF", true, false, "#FB923C"),
    StoreItem("amazon_in", "Amazon India", "Marketplace", "Lightning • Up to 40% OFF", true, false, "#F59E0B"),
    StoreItem("flipkart", "Flipkart", "Marketplace", "SuperCoins • Up to 35% OFF", true, false, "#3B82F6"),
    StoreItem("myntra", "Myntra", "Fashion", "Extra 15% • Style Deals", false, true, "#EC4899"),
    StoreItem("jiomart", "JioMart", "Groceries", "Daily • Up to 20% OFF", false, true, "#2563EB"),
    StoreItem("bigbasket", "BigBasket", "Groceries", "bbnow • Up to 22% OFF", false, true, "#22C55E")
).distinctBy { it.name.trim().lowercase() }

fun defaultIndianPresets(): List<PresetStore> = listOf(
    PresetStore("AJIO", "Fashion", "https://www.ajio.com/search/?text={query}", "#111827", "Up to 50% OFF", true),
    PresetStore("Nykaa", "Beauty", "https://www.nykaa.com/search/result/?q={query}", "#DB2777", "Up to 30% OFF", true),
    PresetStore("Croma", "Electronics", "https://www.croma.com/searchB?q={query}", "#0EA5E9", "Bank Offers", true)
)

private fun parseAccentColor(hex: String, fallback: Color): Color = runCatching {
    val clean = if (hex.startsWith("#")) hex else "#$hex"
    Color(android.graphics.Color.parseColor(clean))
}.getOrDefault(fallback)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyAppsScreen(
    uiState: MyAppsUiState = MyAppsUiState(),
    onToggleStore: (StoreItem) -> Unit = {},
    onDeleteStore: (StoreItem) -> Unit = {},
    onAddCustomStore: (name: String, category: String, urlTemplate: String, accentHex: String) -> Unit = { _, _, _, _ -> },
    onAddPresetStore: (PresetStore) -> Unit = {},
    onSetCurrency: (String) -> Unit = {},
    onSetAutoClearCache: (Boolean) -> Unit = {},
    onClearCacheNow: () -> Unit = {},
    isDarkBlackMode: Boolean = true,
    onToggleThemeMode: (Boolean) -> Unit = {},
    isPremiumPlan: Boolean = false,
    onTogglePlanMode: (Boolean) -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val dedupedStores = remember(uiState.stores) {
        uiState.stores.distinctBy { it.name.trim().lowercase() }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showUpgradeNotice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "BuySmart",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "No-login Indian store manager & storage guard",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Theme & Plan Toggles Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isDarkBlackMode,
                                onClick = { onToggleThemeMode(true) },
                                label = {
                                    Text(
                                        text = "Black",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorScheme.primary,
                                    selectedLabelColor = colorScheme.onPrimary
                                )
                            )
                            FilterChip(
                                selected = !isDarkBlackMode,
                                onClick = { onToggleThemeMode(false) },
                                label = {
                                    Text(
                                        text = "White",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorScheme.primary,
                                    selectedLabelColor = colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WorkspacePremium,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Tier Mode",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !isPremiumPlan,
                                onClick = { onTogglePlanMode(false) },
                                label = {
                                    Text(
                                        text = "Free",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorScheme.primary,
                                    selectedLabelColor = colorScheme.onPrimary
                                )
                            )
                            FilterChip(
                                selected = isPremiumPlan,
                                onClick = { onTogglePlanMode(true) },
                                label = {
                                    Text(
                                        text = "Premium",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorScheme.primary,
                                    selectedLabelColor = colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Storage Guard & Currency Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CleaningServices,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Storage Guard",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Temp session cache: ${uiState.cacheSizeLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Switch(
                            checked = uiState.autoClearCache,
                            onCheckedChange = onSetAutoClearCache
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("₹", "$", "€").forEach { symbol ->
                                FilterChip(
                                    selected = uiState.currencySymbol == symbol,
                                    onClick = { onSetCurrency(symbol) },
                                    label = {
                                        Text(
                                            text = symbol,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onClearCacheNow,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Clear Cache",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Stores Header + Add Store Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stores (${dedupedStores.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Store",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Deduplicated Store Rows
        items(items = dedupedStores, key = { it.id }) { store ->
            val locked = store.isPremiumOnly && !isPremiumPlan
            val accent = parseAccentColor(store.accentHex, colorScheme.primary)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (locked) Icons.Outlined.Lock else Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = store.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (store.isPremiumOnly) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "PRO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${store.category} • ${store.discountBadge}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Switch(
                        checked = !locked && store.enabled,
                        onCheckedChange = { _ ->
                            if (locked) {
                                showUpgradeNotice = true
                            } else {
                                onToggleStore(store)
                            }
                        }
                    )

                    IconButton(
                        onClick = { onDeleteStore(store) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove ${store.name}",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var customName by remember { mutableStateOf("") }
        var customCategory by remember { mutableStateOf("Quick Commerce") }
        var customUrl by remember { mutableStateOf("https://example.com/search?q={query}") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "Add Store",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.presetStores.isNotEmpty()) {
                        Text(
                            text = "Quick Presets",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.presetStores.forEach { preset ->
                                val presetLocked = preset.isPremiumOnly && !isPremiumPlan
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        if (presetLocked) {
                                            showAddDialog = false
                                            showUpgradeNotice = true
                                        } else {
                                            onAddPresetStore(preset)
                                            showAddDialog = false
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = if (presetLocked) "${preset.name} (PRO)" else preset.name,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Store Name", maxLines = 1) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customCategory,
                        onValueChange = { customCategory = it },
                        label = { Text("Category", maxLines = 1) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customUrl,
                        onValueChange = { customUrl = it },
                        label = { Text("Search URL ({query})", maxLines = 1) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (customName.isNotBlank()) {
                            onAddCustomStore(
                                customName.trim(),
                                customCategory.trim().ifBlank { "Marketplace" },
                                customUrl.trim(),
                                "#10B981"
                            )
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Save", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    if (showUpgradeNotice) {
        AlertDialog(
            onDismissRequest = { showUpgradeNotice = false },
            title = { Text("Premium Store", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                Text("Switch Tier Mode to Premium above to enable PRO stores and presets.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTogglePlanMode(true)
                        showUpgradeNotice = false
                    }
                ) {
                    Text("Enable Premium", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpgradeNotice = false }) {
                    Text("Close", maxLines = 1, softWrap = false)
                }
            }
        )
    }
}
