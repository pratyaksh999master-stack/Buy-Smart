package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ItemWithQuotes
import com.example.data.model.TrackedItemEntity
import com.example.ui.components.StoreAvatarBadge
import com.example.ui.theme.MonoFontFamily
import com.example.ui.util.PriceFormatters
import com.example.ui.viewmodel.MainUiState

private enum class WatchlistSort(val label: String) {
    RECENT("Recent"),
    SAVINGS("Most Savings"),
    PINNED("Pinned First")
}

@Composable
fun WatchlistScreen(
    uiState: MainUiState,
    onInspectItem: (Long) -> Unit,
    onRecheckLive: (TrackedItemEntity) -> Unit,
    onTogglePin: (TrackedItemEntity) -> Unit,
    onUpdateTargetPrice: (TrackedItemEntity, Double?) -> Unit,
    onDeleteItem: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterQuery by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf(WatchlistSort.RECENT) }
    var targetPriceDialogItem by remember { mutableStateOf<TrackedItemEntity?>(null) }

    val filteredItems = remember(uiState.trackedItems, filterQuery, sortBy) {
        val matching = if (filterQuery.isBlank()) {
            uiState.trackedItems
        } else {
            uiState.trackedItems.filter {
                it.item.name.contains(filterQuery.trim(), ignoreCase = true)
            }
        }
        when (sortBy) {
            WatchlistSort.RECENT -> matching.sortedByDescending { it.item.lastCheckedAt }
            WatchlistSort.SAVINGS -> matching.sortedByDescending { it.maxSavings }
            WatchlistSort.PINNED -> matching.sortedWith(
                compareByDescending<ItemWithQuotes> { it.item.isPinned }
                    .thenByDescending { it.item.lastCheckedAt }
            )
        }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Watchlist",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Saved items with lowest-price store tracking",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = { Text("Filter saved items...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("watchlist_filter_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WatchlistSort.entries.forEach { option ->
                        FilterChip(
                            selected = sortBy == option,
                            onClick = { sortBy = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = if (uiState.trackedItems.isEmpty()) {
                                    "No items saved yet"
                                } else {
                                    "No matching items"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Compare any product on the Compare tab to track its lowest store price locally.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredItems,
                    key = { it.item.id }
                ) { entry ->
                    WatchlistItemCard(
                        entry = entry,
                        currencySymbol = uiState.currencySymbol,
                        onInspect = { onInspectItem(entry.item.id) },
                        onRecheck = { onRecheckLive(entry.item) },
                        onTogglePin = { onTogglePin(entry.item) },
                        onSetTarget = { targetPriceDialogItem = entry.item },
                        onDelete = { onDeleteItem(entry.item.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    targetPriceDialogItem?.let { item ->
        TargetPriceDialog(
            item = item,
            currencySymbol = uiState.currencySymbol,
            onDismiss = { targetPriceDialogItem = null },
            onSave = { target ->
                onUpdateTargetPrice(item, target)
                targetPriceDialogItem = null
            }
        )
    }
}

@Composable
private fun WatchlistItemCard(
    entry: ItemWithQuotes,
    currencySymbol: String,
    onInspect: () -> Unit,
    onRecheck: () -> Unit,
    onTogglePin: () -> Unit,
    onSetTarget: () -> Unit,
    onDelete: () -> Unit
) {
    val lowest = entry.lowestQuote
    val targetHit = lowest != null &&
        entry.item.targetPrice != null &&
        lowest.quote.totalPrice <= entry.item.targetPrice

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("watchlist_item_${entry.item.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (targetHit) 1.5.dp else 1.dp,
            color = if (targetHit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.item.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${entry.quotes.size} apps logged • ${PriceFormatters.formatRelativeTime(entry.item.lastCheckedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (entry.item.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin item",
                            tint = if (entry.item.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (lowest != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StoreAvatarBadge(
                                name = lowest.store.name,
                                accentColorHex = lowest.store.accentColorHex,
                                size = 30.dp
                            )
                            Column {
                                Text(
                                    text = "Lowest on ${lowest.store.name}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (entry.maxSavings > 0.0) {
                                    Text(
                                        text = "Saves ${PriceFormatters.formatPrice(entry.maxSavings, currencySymbol)} vs highest",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Text(
                            text = PriceFormatters.formatPrice(lowest.quote.totalPrice, currencySymbol),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (entry.item.targetPrice != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (targetHit) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = if (targetHit) {
                            "Target met! (Goal: ${PriceFormatters.formatPrice(entry.item.targetPrice, currencySymbol)})"
                        } else {
                            "Target goal: ${PriceFormatters.formatPrice(entry.item.targetPrice, currencySymbol)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (targetHit) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRecheck,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Re-check Live")
                }
                OutlinedButton(onClick = onSetTarget) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Target")
                }
            }
        }
    }
}

@Composable
private fun TargetPriceDialog(
    item: TrackedItemEntity,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (Double?) -> Unit
) {
    var targetText by remember(item) {
        mutableStateOf(
            item.targetPrice?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            } ?: ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target Price Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Highlight \"${item.name}\" when a store drops to or below this price.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Target price ($currencySymbol)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(targetText.trim().toDoubleOrNull()) }) {
                Text("Save Goal")
            }
        },
        dismissButton = {
            Row {
                if (item.targetPrice != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Clear")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
