package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "store_apps")
data class StoreAppEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val searchUrlTemplate: String,
    val homeUrl: String,
    val accentColorHex: Long,
    val isActive: Boolean = true,
    val isPreset: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun buildSearchUrl(query: String): String {
        val encoded = android.net.Uri.encode(query.trim())
        return if (searchUrlTemplate.contains("{query}")) {
            searchUrlTemplate.replace("{query}", encoded)
        } else if (searchUrlTemplate.endsWith("=") || searchUrlTemplate.endsWith("/")) {
            "$searchUrlTemplate$encoded"
        } else {
            searchUrlTemplate
        }
    }
}
