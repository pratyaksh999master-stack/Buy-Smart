package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.QuoteWithStore
import com.example.data.model.StoreAppEntity
import com.example.data.model.TrackedItemEntity
import com.example.ui.components.CheckedStoreQuoteCard
import com.example.ui.components.LowestWinnerCard
import com.example.ui.components.QuoteEntryDialog
import com.example.ui.components.StoreAvatarBadge
import com.example.ui.components.UncheckedStoreRow
import com.example.ui.util.PriceFormatters
import com.example.ui.viewmodel.MainUiState

private val QUICK_SEARCH_IDEAS = listOf(
    "Amul Butter 500g",
    "Whole Milk 1L",
    "Sony WH-1000XM5",
    "Basmati Rice 5kg",
    "Olive Oil 1L"
)

@Composable
fun CompareScreen(
    uiState: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onStartCompare: (query: String, openLiveChecker: Boolean) -> Unit,
    onSelectItem: (Long) -> Unit,
    onOpenLiveChecker: (TrackedItemEntity, Long?) -> Unit,
    onSaveManualQuote: (itemId: Long, storeId: Long, price: Double, deliveryFee: Double, note: String) -> Unit,
    onRemoveQuote: (itemId: Long, storeId: Long) -> Unit,
    onNavigateToStores: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var editingQuoteTarget by remember {
        mutableStateOf<Triple<TrackedItemEntity, StoreAppEntity, QuoteWithStore?>?>(null)
    }

    val selectedItem = uiState.selectedItem
    val activeStores = uiState.activeStores
    val sortedQuotes = selectedItem?.sortedQuotes.orEmpty()
    val checkedStoreIds = sortedQuotes.map { it.store.id }.toSet()
    val uncheckedStores = activeStores.filter { it.id !in checkedStoreIds }
    val lowestTotal = sortedQuotes.firstOrNull()?.quote?.totalPrice ?: 0.0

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
            // Editorial Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "All stores in one lightweight hub",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onNavigateToStores)
                            .testTag("header_zero_signup_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "No Login • ${PriceFormatters.formatBytes(uiState.storageFootprintBytes)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Search & Instant Multi-Store Launch Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear search"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    keyboardController?.hide()
                                    onStartCompare(uiState.searchQuery, true)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("compare_search_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    onStartCompare(uiState.searchQuery, true)
                                },
                                enabled = uiState.searchQuery.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("compare_live_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check Across ${activeStores.size} Apps")
                            }

                            OutlinedButton(
                                onClick = {
                                    keyboardController?.hide()
                                    onStartCompare(uiState.searchQuery, false)
                                },
                                enabled = uiState.searchQuery.isNotBlank(),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("create_board_only_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Track")
                            }
                        }

                        // Quick sample prompts to fill search box (zero fake prices)
                        if (uiState.searchQuery.isBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Try:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                QUICK_SEARCH_IDEAS.forEach { idea ->
                                    AssistChip(
                                        onClick = { onSearchQueryChange(idea) },
                                        label = { Text(idea, style = MaterialTheme.typography.labelMedium) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Store Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YOUR ACTIVE APPS (${activeStores.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onNavigateToStores) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add / Manage")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeStores.forEach { store ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        if (uiState.searchQuery.isNotBlank()) {
                                            onStartCompare(uiState.searchQuery, true)
                                        } else if (selectedItem != null) {
                                            onOpenLiveChecker(selectedItem.item, store.id)
                                        } else {
                                            onNavigateToStores()
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    StoreAvatarBadge(
                                        name = store.name,
                                        accentColorHex = store.accentColorHex,
                                        size = 24.dp
                                    )
                                    Text(
                                        text = store.name,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onNavigateToStores)
                                .testTag("strip_add_app_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add more store apps",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add App",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            if (selectedItem != null) {
                // Recent Item Selector Chips
                if (uiState.trackedItems.size > 1) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.trackedItems.take(8).forEach { entry ->
                                val isSelected = entry.item.id == selectedItem.item.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectItem(entry.item.id) },
                                    label = {
                                        Text(
                                            text = entry.item.name,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Lowest Winner Card
                item {
                    LowestWinnerCard(
                        itemWithQuotes = selectedItem,
                        currencySymbol = uiState.currencySymbol,
                        activeStoreCount = activeStores.size,
                        onCheckAllLive = {
                            onOpenLiveChecker(selectedItem.item, sortedQuotes.firstOrNull()?.store?.id)
                        },
                        onOpenWinnerStore = { winner ->
                            val targetUrl = winner.quote.productUrl.ifBlank {
                                winner.store.buildSearchUrl(selectedItem.item.name)
                            }
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                                context.startActivity(intent)
                            }
                        }
                    )
                }

                // Ranked Checked Stores
                if (sortedQuotes.isNotEmpty()) {
                    item {
                        Text(
                            text = "PRICE RANKING (${sortedQuotes.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    itemsIndexed(
                        items = sortedQuotes,
                        key = { _, item -> "quote_${item.quote.id}" }
                    ) { index, quoteWithStore ->
                        CheckedStoreQuoteCard(
                            rank = index + 1,
                            quoteWithStore = quoteWithStore,
                            lowestTotal = lowestTotal,
                            currencySymbol = uiState.currencySymbol,
                            onCheckLive = {
                                onOpenLiveChecker(selectedItem.item, quoteWithStore.store.id)
                            },
                            onEditQuote = {
                                editingQuoteTarget = Triple(
                                    selectedItem.item,
                                    quoteWithStore.store,
                                    quoteWithStore
                                )
                            },
                            onDeleteQuote = {
                                onRemoveQuote(selectedItem.item.id, quoteWithStore.store.id)
                            }
                        )
                    }
                }

                // Unchecked Active Stores
                if (uncheckedStores.isNotEmpty()) {
                    item {
                        Text(
                            text = "STILL TO CHECK (${uncheckedStores.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    itemsIndexed(
                        items = uncheckedStores,
                        key = { _, store -> "unchecked_${store.id}" }
                    ) { _, store ->
                        UncheckedStoreRow(
                            store = store,
                            onCheckLive = { onOpenLiveChecker(selectedItem.item, store.id) },
                            onQuickLogPrice = {
                                editingQuoteTarget = Triple(selectedItem.item, store, null)
                            }
                        )
                    }
                }
            } else {
                // First-Launch / Empty State Hero
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_radar_1796311047020),
                                contentDescription = "Price comparison radar across multiple store apps",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(MaterialTheme.shapes.medium)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Skip installing 10 heavy apps",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Text(
                                text = "Search any product once above to browse your added stores side-by-side in guest mode, auto-scan prices, and spot the lowest deal instantly—no accounts, no bloat.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    editingQuoteTarget?.let { (item, store, existing) ->
        QuoteEntryDialog(
            storeName = store.name,
            itemName = item.name,
            currencySymbol = uiState.currencySymbol,
            initialPrice = existing?.quote?.price,
            initialDeliveryFee = existing?.quote?.deliveryFee ?: 0.0,
            initialNote = existing?.quote?.note ?: "",
            onDismiss = { editingQuoteTarget = null },
            onSave = { price, fee, note ->
                onSaveManualQuote(item.id, store.id, price, fee, note)
                editingQuoteTarget = null
            }
        )
    }
}
