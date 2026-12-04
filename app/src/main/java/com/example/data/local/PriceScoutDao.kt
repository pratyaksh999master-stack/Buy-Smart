package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ItemWithQuotes
import com.example.data.model.PriceQuoteEntity
import com.example.data.model.StoreAppEntity
import com.example.data.model.TrackedItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PriceScoutDao {

    @Query("SELECT * FROM store_apps ORDER BY isActive DESC, name ASC")
    fun observeAllStores(): Flow<List<StoreAppEntity>>

    @Query("SELECT * FROM store_apps WHERE isActive = 1 ORDER BY name ASC")
    fun observeActiveStores(): Flow<List<StoreAppEntity>>

    @Query("SELECT COUNT(*) FROM store_apps")
    suspend fun getStoreCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: StoreAppEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<StoreAppEntity>)

    @Update
    suspend fun updateStore(store: StoreAppEntity)

    @Query("UPDATE store_apps SET isActive = :isActive WHERE id = :storeId")
    suspend fun setStoreActive(storeId: Long, isActive: Boolean)

    @Query("DELETE FROM store_apps WHERE id = :storeId")
    suspend fun deleteStoreById(storeId: Long)

    @Transaction
    @Query("SELECT * FROM tracked_items ORDER BY isPinned DESC, lastCheckedAt DESC")
    fun observeAllItemsWithQuotes(): Flow<List<ItemWithQuotes>>

    @Transaction
    @Query("SELECT * FROM tracked_items WHERE id = :itemId")
    fun observeItemWithQuotes(itemId: Long): Flow<ItemWithQuotes?>

    @Query("SELECT * FROM tracked_items WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findItemByExactName(name: String): TrackedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: TrackedItemEntity): Long

    @Update
    suspend fun updateItem(item: TrackedItemEntity)

    @Query("UPDATE tracked_items SET lastCheckedAt = :timestamp WHERE id = :itemId")
    suspend fun touchItemTimestamp(itemId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE tracked_items SET isPinned = :pinned WHERE id = :itemId")
    suspend fun setItemPinned(itemId: Long, pinned: Boolean)

    @Query("DELETE FROM tracked_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuote(quote: PriceQuoteEntity): Long

    @Query("DELETE FROM price_quotes WHERE itemId = :itemId AND storeId = :storeId")
    suspend fun deleteQuote(itemId: Long, storeId: Long)
}
