package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PriceScoutDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.ItemWithQuotes
import com.example.data.model.StoreAppEntity
import com.example.data.model.StorePreset
import com.example.data.model.TrackedItemEntity
import com.example.data.repository.PriceScoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreCheckerState(
    val itemId: Long,
    val itemName: String,
    val activeStoreId: Long,
    val detectedPrices: List<Double> = emptyList(),
    val currentPageUrl: String = "",
    val isLoading: Boolean = true,
    val progress: Int = 0
)

data class MainUiState(
    val allStores: List<StoreAppEntity> = emptyList(),
    val activeStores: List<StoreAppEntity> = emptyList(),
    val trackedItems: List<ItemWithQuotes> = emptyList(),
    val selectedItemId: Long? = null,
    val searchQuery: String = "",
    val currencySymbol: String = "₹",
    val autoClearCache: Boolean = true,
    val storageFootprintBytes: Long = 0L,
    val isReady: Boolean = false
) {
    val selectedItem: ItemWithQuotes?
        get() = trackedItems.firstOrNull { it.item.id == selectedItemId }
            ?: trackedItems.firstOrNull()
}

class PriceScoutViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PriceScoutDatabase.getInstance(application)
    private val prefs = UserPreferencesRepository(application)
    private val repository = PriceScoutRepository(
        context = application,
        dao = database.priceScoutDao(),
        prefs = prefs
    )

    private val _searchQuery = MutableStateFlow("")
    private val _selectedItemId = MutableStateFlow<Long?>(null)
    private val _storageBytes = MutableStateFlow(0L)
    private val _isSeeded = MutableStateFlow(false)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _checkerState = MutableStateFlow<StoreCheckerState?>(null)
    val checkerState: StateFlow<StoreCheckerState?> = _checkerState.asStateFlow()

    private data class CoreDataTuple(
        val allStores: List<StoreAppEntity>,
        val activeStores: List<StoreAppEntity>,
        val trackedItems: List<ItemWithQuotes>,
        val currency: String,
        val autoClear: Boolean
    )

    private data class UiMetaTuple(
        val query: String,
        val selectedId: Long?,
        val bytes: Long,
        val seeded: Boolean
    )

    private val coreDataFlow = combine(
        repository.allStores,
        repository.activeStores,
        repository.allItemsWithQuotes,
        repository.currencySymbol,
        repository.autoClearCache
    ) { allStores, activeStores, trackedItems, currency, autoClear ->
        CoreDataTuple(allStores, activeStores, trackedItems, currency, autoClear)
    }

    private val uiMetaFlow = combine(
        _searchQuery,
        _selectedItemId,
        _storageBytes,
        _isSeeded
    ) { query, selectedId, bytes, seeded ->
        UiMetaTuple(query, selectedId, bytes, seeded)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreDataFlow,
        uiMetaFlow
    ) { core, meta ->
        MainUiState(
            allStores = core.allStores,
            activeStores = core.activeStores,
            trackedItems = core.trackedItems,
            selectedItemId = meta.selectedId,
            searchQuery = meta.query,
            currencySymbol = core.currency,
            autoClearCache = core.autoClear,
            storageFootprintBytes = meta.bytes,
            isReady = meta.seeded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultStoresSeeded()
            _isSeeded.value = true
            refreshStorageFootprint()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectItem(itemId: Long) {
        _selectedItemId.value = itemId
    }

    fun startCompareForQuery(
        rawQuery: String,
        category: String = "General",
        openLiveChecker: Boolean = true,
        onCheckerReady: (Long) -> Unit = {}
    ) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            showMessage("Enter an item name to compare prices")
            return
        }
        viewModelScope.launch {
            val itemId = repository.getOrCreateTrackedItem(trimmed, category)
            _selectedItemId.value = itemId
            _searchQuery.value = trimmed
            if (openLiveChecker) {
                val active = repository.activeStores.first()
                if (active.isEmpty()) {
                    showMessage("Enable at least one store app in My Apps first")
                    return@launch
                }
                val firstStore = active.first()
                _checkerState.value = StoreCheckerState(
                    itemId = itemId,
                    itemName = trimmed,
                    activeStoreId = firstStore.id,
                    currentPageUrl = firstStore.buildSearchUrl(trimmed),
                    isLoading = true
                )
                onCheckerReady(itemId)
            }
        }
    }

    fun openLiveCheckerForItem(item: TrackedItemEntity, preferredStoreId: Long? = null, onReady: () -> Unit = {}) {
        viewModelScope.launch {
            val active = repository.activeStores.first()
            if (active.isEmpty()) {
                showMessage("Enable at least one store app in My Apps")
                return@launch
            }
            val targetStore = active.firstOrNull { it.id == preferredStoreId } ?: active.first()
            _selectedItemId.value = item.id
            _checkerState.value = StoreCheckerState(
                itemId = item.id,
                itemName = item.name,
                activeStoreId = targetStore.id,
                currentPageUrl = targetStore.buildSearchUrl(item.name),
                isLoading = true
            )
            onReady()
        }
    }

    fun switchCheckerStore(store: StoreAppEntity) {
        _checkerState.update { current ->
            current?.copy(
                activeStoreId = store.id,
                detectedPrices = emptyList(),
                currentPageUrl = store.buildSearchUrl(current.itemName),
                isLoading = true,
                progress = 10
            )
        }
    }

    fun updateCheckerProgress(isLoading: Boolean, progress: Int, pageUrl: String? = null) {
        _checkerState.update { current ->
            current?.copy(
                isLoading = isLoading,
                progress = progress,
                currentPageUrl = pageUrl ?: current.currentPageUrl
            )
        }
    }

    fun updateDetectedPrices(prices: List<Double>) {
        _checkerState.update { current ->
            current?.copy(detectedPrices = prices)
        }
    }

    fun saveQuoteFromChecker(
        price: Double,
        deliveryFee: Double = 0.0,
        note: String = "",
        advanceToNextStore: Boolean = true
    ) {
        val session = _checkerState.value ?: return
        val activeStores = uiState.value.activeStores
        viewModelScope.launch {
            repository.upsertQuote(
                itemId = session.itemId,
                storeId = session.activeStoreId,
                price = price,
                deliveryFee = deliveryFee,
                note = note,
                productUrl = session.currentPageUrl
            )
            refreshStorageFootprint()
            val storeName = activeStores.firstOrNull { it.id == session.activeStoreId }?.name ?: "Store"
            showMessage("Saved ${uiState.value.currencySymbol}${price.toInt()} on $storeName")

            if (advanceToNextStore && activeStores.size > 1) {
                val currentIdx = activeStores.indexOfFirst { it.id == session.activeStoreId }
                val nextIdx = (currentIdx + 1) % activeStores.size
                val nextStore = activeStores[nextIdx]
                switchCheckerStore(nextStore)
            }
        }
    }

    fun closeLiveChecker() {
        val shouldClear = uiState.value.autoClearCache
        _checkerState.value = null
        viewModelScope.launch {
            if (shouldClear) {
                repository.clearTempWebCache()
            }
            refreshStorageFootprint()
        }
    }

    fun saveManualQuote(
        itemId: Long,
        storeId: Long,
        price: Double,
        deliveryFee: Double = 0.0,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.upsertQuote(
                itemId = itemId,
                storeId = storeId,
                price = price,
                deliveryFee = deliveryFee,
                note = note
            )
            refreshStorageFootprint()
            showMessage("Price updated")
        }
    }

    fun removeQuote(itemId: Long, storeId: Long) {
        viewModelScope.launch {
            repository.removeQuote(itemId, storeId)
            refreshStorageFootprint()
        }
    }

    fun toggleItemPinned(item: TrackedItemEntity) {
        viewModelScope.launch {
            repository.toggleItemPinned(item.id, !item.isPinned)
        }
    }

    fun updateTargetPrice(item: TrackedItemEntity, targetPrice: Double?) {
        viewModelScope.launch {
            repository.updateItemTargetPrice(item, targetPrice)
            showMessage(if (targetPrice != null) "Target alert price set" else "Target price cleared")
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch {
            repository.deleteItem(itemId)
            if (_selectedItemId.value == itemId) {
                _selectedItemId.value = null
            }
            refreshStorageFootprint()
            showMessage("Item removed")
        }
    }

    fun toggleStoreActive(store: StoreAppEntity) {
        viewModelScope.launch {
            repository.toggleStoreActive(store.id, !store.isActive)
        }
    }

    fun addCustomStore(
        name: String,
        category: String,
        searchUrlTemplate: String,
        accentColorHex: Long
    ) {
        if (name.isBlank() || searchUrlTemplate.isBlank()) {
            showMessage("Store name and search URL are required")
            return
        }
        viewModelScope.launch {
            repository.addCustomStore(name, category, searchUrlTemplate, accentColorHex)
            refreshStorageFootprint()
            showMessage("Added $name to your apps")
        }
    }

    fun addPresetStore(preset: StorePreset) {
        viewModelScope.launch {
            val existing = uiState.value.allStores.firstOrNull {
                it.name.equals(preset.name, ignoreCase = true)
            }
            if (existing != null) {
                repository.toggleStoreActive(existing.id, true)
                showMessage("${preset.name} enabled")
            } else {
                repository.addPresetIfMissing(preset)
                showMessage("Added ${preset.name}")
            }
        }
    }

    fun deleteStore(store: StoreAppEntity) {
        viewModelScope.launch {
            repository.deleteStore(store.id)
            refreshStorageFootprint()
            showMessage("${store.name} removed")
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
        }
    }

    fun setAutoClearCache(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoClearCache(enabled)
        }
    }

    fun clearCacheNow() {
        viewModelScope.launch {
            repository.clearTempWebCache()
            refreshStorageFootprint()
            showMessage("Temporary web cache cleared")
        }
    }

    fun refreshStorageFootprint() {
        viewModelScope.launch {
            _storageBytes.value = repository.calculateStorageFootprintBytes()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }
}
