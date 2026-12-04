package com.example.data.repository

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import com.example.data.local.PriceScoutDao
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.ItemWithQuotes
import com.example.data.model.PriceQuoteEntity
import com.example.data.model.StoreAppEntity
import com.example.data.model.StoreDirectory
import com.example.data.model.StorePreset
import com.example.data.model.TrackedItemEntity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class PriceScoutRepository(
    private val context: Context,
    private val dao: PriceScoutDao,
    private val prefs: UserPreferencesRepository
) {
    val allStores: Flow<List<StoreAppEntity>> = dao.observeAllStores()
    val activeStores: Flow<List<StoreAppEntity>> = dao.observeActiveStores()
    val allItemsWithQuotes: Flow<List<ItemWithQuotes>> = dao.observeAllItemsWithQuotes()
    val currencySymbol: Flow<String> = prefs.currencySymbol
    val autoClearCache: Flow<Boolean> = prefs.autoClearCache

    fun observeItemWithQuotes(itemId: Long): Flow<ItemWithQuotes?> =
        dao.observeItemWithQuotes(itemId)

    suspend fun ensureDefaultStoresSeeded() {
        val alreadySeeded = prefs.hasSeededDefaults.first()
        if (!alreadySeeded && dao.getStoreCount() == 0) {
            val defaultEntities = StoreDirectory.presets.map { preset ->
                StoreAppEntity(
                    name = preset.name,
                    category = preset.category,
                    searchUrlTemplate = preset.searchUrlTemplate,
                    homeUrl = preset.homeUrl,
                    accentColorHex = preset.accentColorHex,
                    isActive = preset.defaultEnabled,
                    isPreset = true
                )
            }
            dao.insertStores(defaultEntities)
            prefs.markDefaultsSeeded()
        }
    }

    suspend fun toggleStoreActive(storeId: Long, isActive: Boolean) {
        dao.setStoreActive(storeId, isActive)
    }

    suspend fun addCustomStore(
        name: String,
        category: String,
        searchUrlTemplate: String,
        accentColorHex: Long
    ): Long {
        val cleanUrl = normalizeUrlTemplate(searchUrlTemplate)
        val homeUrl = extractHomeUrl(cleanUrl)
        return dao.insertStore(
            StoreAppEntity(
                name = name.trim(),
                category = category,
                searchUrlTemplate = cleanUrl,
                homeUrl = homeUrl,
                accentColorHex = accentColorHex,
                isActive = true,
                isPreset = false
            )
        )
    }

    suspend fun addPresetIfMissing(preset: StorePreset): Long {
        return dao.insertStore(
            StoreAppEntity(
                name = preset.name,
                category = preset.category,
                searchUrlTemplate = preset.searchUrlTemplate,
                homeUrl = preset.homeUrl,
                accentColorHex = preset.accentColorHex,
                isActive = true,
                isPreset = true
            )
        )
    }

    suspend fun deleteStore(storeId: Long) {
        dao.deleteStoreById(storeId)
    }

    suspend fun getOrCreateTrackedItem(name: String, category: String = "General"): Long {
        val trimmed = name.trim()
        val existing = dao.findItemByExactName(trimmed)
        if (existing != null) {
            dao.touchItemTimestamp(existing.id)
            return existing.id
        }
        return dao.insertItem(
            TrackedItemEntity(
                name = trimmed,
                category = category
            )
        )
    }

    suspend fun upsertQuote(
        itemId: Long,
        storeId: Long,
        price: Double,
        deliveryFee: Double = 0.0,
        note: String = "",
        productUrl: String = ""
    ) {
        dao.upsertQuote(
            PriceQuoteEntity(
                itemId = itemId,
                storeId = storeId,
                price = price,
                deliveryFee = deliveryFee,
                note = note.trim(),
                productUrl = productUrl,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.touchItemTimestamp(itemId)
    }

    suspend fun removeQuote(itemId: Long, storeId: Long) {
        dao.deleteQuote(itemId, storeId)
    }

    suspend fun toggleItemPinned(itemId: Long, pinned: Boolean) {
        dao.setItemPinned(itemId, pinned)
    }

    suspend fun updateItemTargetPrice(item: TrackedItemEntity, targetPrice: Double?) {
        dao.updateItem(item.copy(targetPrice = targetPrice))
    }

    suspend fun deleteItem(itemId: Long) {
        dao.deleteItemById(itemId)
    }

    suspend fun setCurrencySymbol(symbol: String) {
        prefs.setCurrencySymbol(symbol)
    }

    suspend fun setAutoClearCache(enabled: Boolean) {
        prefs.setAutoClearCache(enabled)
    }

    suspend fun calculateStorageFootprintBytes(): Long = withContext(Dispatchers.IO) {
        val cacheBytes = directorySize(context.cacheDir)
        val webViewDir = File(context.applicationInfo.dataDir, "app_webview")
        val webViewBytes = if (webViewDir.exists()) directorySize(webViewDir) else 0L
        val dbFile = context.getDatabasePath("pricescout_local.db")
        val dbBytes = if (dbFile.exists()) dbFile.length() else 0L
        cacheBytes + webViewBytes + dbBytes
    }

    suspend fun clearTempWebCache() {
        withContext(Dispatchers.Main) {
            runCatching {
                WebStorage.getInstance().deleteAllData()
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
            }
        }
        withContext(Dispatchers.IO) {
            runCatching {
                context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                val webViewCache = File(context.applicationInfo.dataDir, "app_webview/Default/Cache")
                if (webViewCache.exists()) webViewCache.deleteRecursively()
            }
        }
    }

    private fun directorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) total += file.length()
        }
        return total
    }

    private fun normalizeUrlTemplate(raw: String): String {
        val trimmed = raw.trim()
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return withScheme
    }

    private fun extractHomeUrl(urlTemplate: String): String {
        return runCatching {
            val uri = android.net.Uri.parse(urlTemplate.replace("{query}", "test"))
            val scheme = uri.scheme ?: "https"
            val host = uri.host ?: return urlTemplate
            "$scheme://$host"
        }.getOrDefault(urlTemplate)
    }
}
