package com.example.data.model

data class StorePreset(
    val name: String,
    val category: String,
    val searchUrlTemplate: String,
    val homeUrl: String,
    val accentColorHex: Long,
    val defaultEnabled: Boolean = false
)

object StoreDirectory {
    val categories = listOf(
        "All",
        "Grocery & Quick",
        "Marketplace & Tech",
        "Fashion & Beauty",
        "Pharmacy & Health"
    )

    val presets: List<StorePreset> = listOf(
        // Grocery & Quick Commerce
        StorePreset(
            name = "Blinkit",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://blinkit.com/s/?q={query}",
            homeUrl = "https://blinkit.com",
            accentColorHex = 0xFFF8CB46,
            defaultEnabled = true
        ),
        StorePreset(
            name = "Zepto",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://www.zeptonow.com/search?query={query}",
            homeUrl = "https://www.zeptonow.com",
            accentColorHex = 0xFF7B2CBF,
            defaultEnabled = true
        ),
        StorePreset(
            name = "Instamart",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://www.swiggy.com/instamart/search?custom_back=true&query={query}",
            homeUrl = "https://www.swiggy.com/instamart",
            accentColorHex = 0xFFFC8019,
            defaultEnabled = false
        ),
        StorePreset(
            name = "BigBasket",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://www.bigbasket.com/ps/?q={query}",
            homeUrl = "https://www.bigbasket.com",
            accentColorHex = 0xFF84C225,
            defaultEnabled = true
        ),
        StorePreset(
            name = "JioMart",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://www.jiomart.com/search/{query}",
            homeUrl = "https://www.jiomart.com",
            accentColorHex = 0xFF0078AD,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Walmart",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://www.walmart.com/search?q={query}",
            homeUrl = "https://www.walmart.com",
            accentColorHex = 0xFF0071CE,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Target",
            category = "Grocery & Quick",
            searchUrlTemplate = "https://www.target.com/s?searchTerm={query}",
            homeUrl = "https://www.target.com",
            accentColorHex = 0xFFCC0000,
            defaultEnabled = false
        ),

        // Marketplace & Tech
        StorePreset(
            name = "Amazon.in",
            category = "Marketplace & Tech",
            searchUrlTemplate = "https://www.amazon.in/s?k={query}",
            homeUrl = "https://www.amazon.in",
            accentColorHex = 0xFFFF9900,
            defaultEnabled = true
        ),
        StorePreset(
            name = "Flipkart",
            category = "Marketplace & Tech",
            searchUrlTemplate = "https://www.flipkart.com/search?q={query}",
            homeUrl = "https://www.flipkart.com",
            accentColorHex = 0xFF2874F0,
            defaultEnabled = true
        ),
        StorePreset(
            name = "Amazon.com",
            category = "Marketplace & Tech",
            searchUrlTemplate = "https://www.amazon.com/s?k={query}",
            homeUrl = "https://www.amazon.com",
            accentColorHex = 0xFFFF9900,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Best Buy",
            category = "Marketplace & Tech",
            searchUrlTemplate = "https://www.bestbuy.com/site/searchpage.jsp?st={query}",
            homeUrl = "https://www.bestbuy.com",
            accentColorHex = 0xFF0046BE,
            defaultEnabled = false
        ),
        StorePreset(
            name = "eBay",
            category = "Marketplace & Tech",
            searchUrlTemplate = "https://www.ebay.com/sch/i.html?_nkw={query}",
            homeUrl = "https://www.ebay.com",
            accentColorHex = 0xFFE53238,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Croma",
            category = "Marketplace & Tech",
            searchUrlTemplate = "https://www.croma.com/searchB?q={query}",
            homeUrl = "https://www.croma.com",
            accentColorHex = 0xFF00B5B5,
            defaultEnabled = false
        ),

        // Fashion & Beauty
        StorePreset(
            name = "Myntra",
            category = "Fashion & Beauty",
            searchUrlTemplate = "https://www.myntra.com/{query}",
            homeUrl = "https://www.myntra.com",
            accentColorHex = 0xFFFF3F6C,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Ajio",
            category = "Fashion & Beauty",
            searchUrlTemplate = "https://www.ajio.com/search/?text={query}",
            homeUrl = "https://www.ajio.com",
            accentColorHex = 0xFF2C4152,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Nykaa",
            category = "Fashion & Beauty",
            searchUrlTemplate = "https://www.nykaa.com/search/result/?q={query}",
            homeUrl = "https://www.nykaa.com",
            accentColorHex = 0xFFFC2779,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Meesho",
            category = "Fashion & Beauty",
            searchUrlTemplate = "https://www.meesho.com/search?q={query}",
            homeUrl = "https://www.meesho.com",
            accentColorHex = 0xFF9F2089,
            defaultEnabled = false
        ),

        // Pharmacy & Health
        StorePreset(
            name = "Tata 1mg",
            category = "Pharmacy & Health",
            searchUrlTemplate = "https://www.1mg.com/search/all?name={query}",
            homeUrl = "https://www.1mg.com",
            accentColorHex = 0xFFFF6F61,
            defaultEnabled = false
        ),
        StorePreset(
            name = "PharmEasy",
            category = "Pharmacy & Health",
            searchUrlTemplate = "https://pharmeasy.in/search/all?name={query}",
            homeUrl = "https://pharmeasy.in",
            accentColorHex = 0xFF10847E,
            defaultEnabled = false
        ),
        StorePreset(
            name = "Apollo 24|7",
            category = "Pharmacy & Health",
            searchUrlTemplate = "https://www.apollopharmacy.in/search-medicines/{query}",
            homeUrl = "https://www.apollopharmacy.in",
            accentColorHex = 0xFF0087BA,
            defaultEnabled = false
        )
    )
}
