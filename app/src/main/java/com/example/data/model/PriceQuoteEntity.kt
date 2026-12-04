package com.example.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "price_quotes",
    foreignKeys = [
        ForeignKey(
            entity = TrackedItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StoreAppEntity::class,
            parentColumns = ["id"],
            childColumns = ["storeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["itemId", "storeId"], unique = true),
        Index(value = ["storeId"])
    ]
)
data class PriceQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val storeId: Long,
    val price: Double,
    val deliveryFee: Double = 0.0,
    val note: String = "",
    val productUrl: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalPrice: Double
        get() = price + deliveryFee
}

data class QuoteWithStore(
    @Embedded val quote: PriceQuoteEntity,
    @Relation(
        parentColumn = "storeId",
        entityColumn = "id"
    )
    val store: StoreAppEntity
)

data class ItemWithQuotes(
    @Embedded val item: TrackedItemEntity,
    @Relation(
        entity = PriceQuoteEntity::class,
        parentColumn = "id",
        entityColumn = "itemId"
    )
    val quotes: List<QuoteWithStore>
) {
    val sortedQuotes: List<QuoteWithStore>
        get() = quotes.sortedBy { it.quote.totalPrice }

    val lowestQuote: QuoteWithStore?
        get() = sortedQuotes.firstOrNull()

    val highestQuote: QuoteWithStore?
        get() = sortedQuotes.lastOrNull()

    val maxSavings: Double
        get() {
            val low = lowestQuote?.quote?.totalPrice ?: return 0.0
            val high = highestQuote?.quote?.totalPrice ?: return 0.0
            return (high - low).coerceAtLeast(0.0)
        }
}
