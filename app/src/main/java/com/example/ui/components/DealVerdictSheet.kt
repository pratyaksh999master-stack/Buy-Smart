package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.screens.DetectedProduct
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.DealEmerald
import com.example.ui.theme.DealEmeraldSoft
import com.example.ui.theme.FairAmber
import com.example.ui.theme.FairAmberSoft
import com.example.ui.theme.InflatedCoral
import com.example.ui.theme.InflatedCoralSoft
import com.example.ui.theme.PriceLargeStyle
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private fun parseRupees(raw: String): Double {
    val cleaned = raw.replace(Regex("[^0-9.]"), "")
    return cleaned.toDoubleOrNull() ?: 0.0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealVerdictSheet(
    product: DetectedProduct,
    onDismiss: () -> Unit
) {
    val listedPrice = remember(product.priceText) { parseRupees(product.priceText) }
    var mrpInput by remember(product.url) { mutableStateOf("") }
    var typicalPriceInput by remember(product.url) { mutableStateOf("") }
    var couponInput by remember(product.url) { mutableStateOf("") }

    val mrp = parseRupees(mrpInput)
    val typical = parseRupees(typicalPriceInput)
    val coupon = parseRupees(couponInput)
    val netPrice = (listedPrice - coupon).coerceAtLeast(0.0)

    val fakeMrpFlag = mrp > 0.0 && typical > 0.0 && mrp >= typical * 1.45
    val (verdictLabel, verdictColor, verdictBg) = when {
        fakeMrpFlag -> Triple("Inflated MRP", InflatedCoral, InflatedCoralSoft)
        typical > 0.0 && netPrice <= typical * 0.92 -> Triple("Strong Deal", DealEmerald, DealEmeraldSoft)
        else -> Triple("Fair / Check History", FairAmber, FairAmberSoft)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = verdictBg,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Text(
                    text = "${product.store} · $verdictLabel",
                    color = verdictColor,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Text(
                text = product.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 2
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Net Checkout Price",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "₹${"%.0f".format(netPrice)}",
                        style = PriceLargeStyle,
                        color = DealEmerald
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = mrpInput,
                    onValueChange = { mrpInput = it },
                    label = { Text("MRP (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = typicalPriceInput,
                    onValueChange = { typicalPriceInput = it },
                    label = { Text("Typical (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = { couponInput = it },
                    label = { Text("Off (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
