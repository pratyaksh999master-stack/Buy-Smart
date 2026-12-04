package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracked_items")
data class TrackedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "General",
    val targetPrice: Double? = null,
    val isPinned: Boolean = false,
    val lastCheckedAt: Long = System.currentTimeMillis()
)
