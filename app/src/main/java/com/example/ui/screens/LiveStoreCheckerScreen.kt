package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Troubleshoot
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.ItemWithQuotes
import com.example.data.model.StoreAppEntity
import com.example.ui.components.StoreAvatarBadge
import com.example.ui.theme.MonoFontFamily
import com.example.ui.util.PriceFormatters
import com.example.ui.viewmodel.StoreCheckerState
import org.json.JSONArray

private const val PRICE_SCAN_JS = """
(function() {
  try {
    var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
    var counts = {};
    var node;
    var regex = /(?:₹|Rs\.?|\$|€|£)\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)/gi;
    while ((node = walker.nextNode())) {
      var parent = node.parentElement;
      if (!parent) continue;
      var tag = parent.tagName ? parent.tagName.toUpperCase() : '';
      if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'NOSCRIPT' || tag === 'DEL' || tag === 'S' || tag === 'STRIKE') continue;
      var style = window.getComputedStyle(parent);
      if (style && (style.textDecorationLine || '').indexOf('line-through') !== -1) continue;
      var txt = node.nodeValue || '';
      var match;
      while ((match = regex.exec(txt)) !== null) {
        var raw = match[1].replace(/,/g, '');
        var val = parseFloat(raw);
        if (!isNaN(val) && val > 0 && val < 10000000) {
          var key = val.toFixed(2);
          counts[key] = (counts[key] || 0) + 1;
        }
      }
    }
    var entries = Object.keys(counts).map(function(k) { return { v: parseFloat(k), c: counts[k] }; });
    entries.sort(function(a, b) { return b.c - a.c || a.v - b.v; });
    return JSON.stringify(entries.slice(0, 6).map(function(e) { return e.v; }));
  } catch (e) {
    return "[]";
  }
})();
"""

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveStoreCheckerScreen(
    checkerState: StoreCheckerState,
    activeStores: List<StoreAppEntity>,
    itemWithQuotes: ItemWithQuotes?,
    currencySymbol: String,
    onSwitchStore: (StoreAppEntity) -> Unit,
    onProgressUpdate: (isLoading: Boolean, progress: Int, pageUrl: String?) -> Unit,
    onPricesDetected: (List<Double>) -> Unit,
    onSaveQuote: (price: Double, deliveryFee: Double, note: String, advanceToNext: Boolean) -> Unit,
    onBackToComparison: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToComparison)

    val context = LocalContext.current
    val activeStore = activeStores.firstOrNull { it.id == checkerState.activeStoreId }
        ?: activeStores.firstOrNull()

    val savedQuoteMap = remember(itemWithQuotes) {
        itemWithQuotes?.quotes?.associate { it.store.id to it.quote.totalPrice }.orEmpty()
    }
    val lowestSavedPrice = remember(savedQuoteMap) {
        savedQuoteMap.values.minOrNull()
    }

    var priceInput by remember(checkerState.activeStoreId, checkerState.itemId) {
        val existing = itemWithQuotes?.quotes?.firstOrNull { it.store.id == checkerState.activeStoreId }?.quote
        mutableStateOf(
            existing?.price?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
        )
    }
    var noteInput by remember(checkerState.activeStoreId, checkerState.itemId) {
        val existing = itemWithQuotes?.quotes?.firstOrNull { it.store.id == checkerState.activeStoreId }?.quote
        mutableStateOf(existing?.note ?: "")
    }

    var reloadNonce by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedStoreUrl by remember { mutableStateOf("") }

    fun triggerPriceScan(view: WebView?) {
        view?.evaluateJavascript(PRICE_SCAN_JS) { jsonResult ->
            val parsed = parseDetectedPricesJson(jsonResult)
            onPricesDetected(parsed)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    LaunchedEffect(activeStore?.id, checkerState.itemName, reloadNonce) {
        val targetUrl = activeStore?.buildSearchUrl(checkerState.itemName).orEmpty()
        if (targetUrl.isNotEmpty() && (targetUrl != lastLoadedStoreUrl || reloadNonce > 0)) {
            lastLoadedStoreUrl = targetUrl
            webViewRef?.loadUrl(targetUrl)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackToComparison,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("checker_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to comparison"
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = checkerState.itemName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeStore?.name ?: "Store"} • Guest Check",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                reloadNonce++
                                webViewRef?.reload()
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reload store page"
                            )
                        }

                        IconButton(
                            onClick = {
                                val openUrl = checkerState.currentPageUrl.ifBlank {
                                    activeStore?.buildSearchUrl(checkerState.itemName).orEmpty()
                                }
                                if (openUrl.startsWith("http://") || openUrl.startsWith("https://")) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(openUrl)))
                                    }
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open in external browser"
                            )
                        }
                    }

                    // Store Switcher Pill Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeStores.forEach { store ->
                            val isSelected = store.id == checkerState.activeStoreId
                            val savedPrice = savedQuoteMap[store.id]
                            val isCurrentLowest = savedPrice != null && lowestSavedPrice != null && savedPrice <= lowestSavedPrice

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isCurrentLowest -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                },
                                border = if (isSelected) {
                                    null
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSwitchStore(store) }
                                    .testTag("checker_store_pill_${store.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StoreAvatarBadge(
                                        name = store.name,
                                        accentColorHex = store.accentColorHex,
                                        size = 20.dp
                                    )
                                    Text(
                                        text = store.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (savedPrice != null) {
                                        Text(
                                            text = PriceFormatters.formatPrice(savedPrice, currencySymbol),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (checkerState.isLoading) {
                        LinearProgressIndicator(
                            progress = { (checkerState.progress / 100f).coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Auto-detected prices row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = { triggerPriceScan(webViewRef) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Troubleshoot,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Scan Prices") },
                            modifier = Modifier.testTag("scan_prices_chip")
                        )

                        if (checkerState.detectedPrices.isEmpty()) {
                            Text(
                                text = "Tap a detected price or type it below",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            checkerState.detectedPrices.forEach { detected ->
                                AssistChip(
                                    onClick = {
                                        priceInput = if (detected % 1.0 == 0.0) {
                                            detected.toInt().toString()
                                        } else {
                                            detected.toString()
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = PriceFormatters.formatPrice(detected, currencySymbol),
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily)
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Price Input & Save CTA Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it },
                            label = { Text("Price ($currencySymbol)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checker_price_input")
                        )

                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Note") },
                            placeholder = { Text("10m / off") },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f)
                        )

                        val parsedPrice = priceInput.trim().toDoubleOrNull()
                        Button(
                            onClick = {
                                if (parsedPrice != null && parsedPrice > 0.0) {
                                    onSaveQuote(parsedPrice, 0.0, noteInput.trim(), true)
                                }
                            },
                            enabled = parsedPrice != null && parsedPrice > 0.0,
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("checker_save_next_button")
                        ) {
                            Icon(
                                imageVector = if (activeStores.size > 1) {
                                    Icons.AutoMirrored.Filled.ArrowForward
                                } else {
                                    Icons.Default.Check
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (activeStores.size > 1) "Save & Next" else "Save")
                        }
                    }

                    if (savedQuoteMap.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val lowestEntry = itemWithQuotes?.lowestQuote
                            Text(
                                text = if (lowestEntry != null) {
                                    "Best so far: ${lowestEntry.store.name} (${PriceFormatters.formatPrice(lowestEntry.quote.totalPrice, currencySymbol)})"
                                } else {
                                    "${savedQuoteMap.size} stores logged"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(
                                onClick = onBackToComparison,
                                modifier = Modifier.testTag("view_winner_board_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Compare Board")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = false
                            allowContentAccess = false
                            cacheMode = WebSettings.LOAD_NO_CACHE
                            useWideViewPort = true
                            loadWithOverviewMode = true
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                onProgressUpdate(newProgress < 100, newProgress, view?.url)
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val scheme = request?.url?.scheme?.lowercase() ?: return true
                                return scheme != "http" && scheme != "https"
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                onProgressUpdate(false, 100, url)
                                triggerPriceScan(view)
                            }
                        }
                        webViewRef = this
                        val initialUrl = activeStore?.buildSearchUrl(checkerState.itemName).orEmpty()
                        if (initialUrl.isNotEmpty()) {
                            lastLoadedStoreUrl = initialUrl
                            loadUrl(initialUrl)
                        }
                    }
                }
            )
        }
    }
}

private fun parseDetectedPricesJson(raw: String?): List<Double> {
    if (raw.isNullOrBlank() || raw == "null") return emptyList()
    return runCatching {
        val unescaped = if (raw.startsWith("\"") && raw.endsWith("\"")) {
            raw.substring(1, raw.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
        } else {
            raw
        }
        val arr = JSONArray(unescaped)
        buildList {
            for (i in 0 until arr.length()) {
                val value = arr.optDouble(i, -1.0)
                if (value > 0.0) add(value)
            }
        }
    }.getOrDefault(emptyList())
}
