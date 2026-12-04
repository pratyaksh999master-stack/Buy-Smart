package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.PriceQuoteEntity
import com.example.data.model.StoreAppEntity
import com.example.data.model.TrackedItemEntity

@Database(
    entities = [
        StoreAppEntity::class,
        TrackedItemEntity::class,
        PriceQuoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PriceScoutDatabase : RoomDatabase() {
    abstract fun priceScoutDao(): PriceScoutDao

    companion object {
        @Volatile
        private var INSTANCE: PriceScoutDatabase? = null

        fun getInstance(context: Context): PriceScoutDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PriceScoutDatabase::class.java,
                    "pricescout_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
