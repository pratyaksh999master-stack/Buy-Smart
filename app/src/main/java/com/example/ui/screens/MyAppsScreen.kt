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
    modifier: Modifier = Modifier
) {
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showDirectorySheet by remember { mutableStateOf(false) }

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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "My Store Apps",
                        style = MaterialTheme.typography.headlineMedium
                    )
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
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
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Local footprint: ${PriceFormatters.formatBytes(uiState.storageFootprintBytes)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onClearCacheNow,
                                modifier = Modifier.testTag("clear_cache_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CleaningServices,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clean")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CURRENCY_OPTIONS.forEach { (symbol, code) ->
                            FilterChip(
                                selected = uiState.currencySymbol == symbol,
                                onClick = { onSetCurrency(symbol) },
                                label = { Text("$symbol $code") }
                            )
                        }
                    }
                }
            }

            // Action Buttons: Add Custom Store + Browse Directory
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showAddCustomDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("add_custom_store_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Custom App")
                    }
                    OutlinedButton(
                        onClick = { showDirectorySheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("browse_directory_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.StoreMallDirectory,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Store Directory")
                    }
                }
            }

            item {
                Text(
                    text = "CONFIGURED STORES (${uiState.allStores.count { it.isActive }} active / ${uiState.allStores.size} total)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(
                items = uiState.allStores,
                key = { it.id }
            ) { store ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (store.isActive) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreAvatarBadge(
                            name = store.name,
                            accentColorHex = store.accentColorHex,
                            size = 40.dp
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = store.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${store.category} • ${store.homeUrl.removePrefix("https://").removePrefix("www.")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Switch(
                            checked = store.isActive,
                            onCheckedChange = { onToggleStore(store) },
                            modifier = Modifier.testTag("store_switch_${store.id}")
                        )

                        IconButton(
                            onClick = { onDeleteStore(store) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove ${store.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showAddCustomDialog) {
        AddCustomStoreDialog(
            onDismiss = { showAddCustomDialog = false },
            onAdd = { name, category, urlTemplate, colorHex ->
                onAddCustomStore(name, category, urlTemplate, colorHex)
                showAddCustomDialog = false
            }
        )
    }

    if (showDirectorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showDirectorySheet = false }
        ) {
            StoreDirectorySheetContent(
                existingStoreNames = uiState.allStores.filter { it.isActive }.map { it.name.lowercase() }.toSet(),
                onAddPreset = { preset ->
                    onAddPresetStore(preset)
                },
                onClose = { showDirectorySheet = false }
            )
        }
    }
}

@Composable
private fun AddCustomStoreDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, category: String, urlTemplate: String, accentHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var searchUrl by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Custom") }
    var selectedColor by remember { mutableLongStateOf(CUSTOM_ACCENT_COLORS.first()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Any Store / App") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = { Text("Store or app name") },
                    placeholder = { Text("e.g. D-Mart Ready, Costco") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_store_name_input")
                )

                OutlinedTextField(
                    value = searchUrl,
                    onValueChange = {
                        searchUrl = it
                        errorText = null
                    },
                    label = { Text("Search URL template") },
                    placeholder = { Text("https://store.com/search?q={query}") },
                    supportingText = {
                        Text("Use {query} where the item name goes, or paste the store's search URL")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_store_url_input")
                )

                Text(
                    text = "Badge color",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CUSTOM_ACCENT_COLORS.forEach { hex ->
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || searchUrl.isBlank()) {
                        errorText = "Enter both a store name and search URL"
                    } else {
                        onAdd(name.trim(), selectedCategory, searchUrl.trim(), selectedColor)
                    }
                },
                modifier = Modifier.testTag("save_custom_store_button")
            ) {
                Text("Add Store")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun StoreDirectorySheetContent(
    existingStoreNames: Set<String>,
    onAddPreset: (StorePreset) -> Unit,
    onClose: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val filteredPresets = remember(selectedCategory) {
        if (selectedCategory == "All") {
            StoreDirectory.presets
        } else {
            StoreDirectory.presets.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Store Directory",
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onClose) {
                Text("Done")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StoreDirectory.categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredPresets, key = { it.name }) { preset ->
                val isAdded = preset.name.lowercase() in existingStoreNames
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StoreAvatarBadge(
                            name = preset.name,
                            accentColorHex = preset.accentColorHex,
                            size = 36.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = preset.category,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isAdded) {
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            OutlinedButton(onClick = { onAddPreset(preset) }) {
                                Text("Add")
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
