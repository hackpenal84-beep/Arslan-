package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ArlMartRepository
import com.example.data.ProductEntity
import com.example.ui.ArlMartUiState
import com.example.ui.components.GoldObsidianGradientHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite

private val pakistanCities = listOf("Lahore", "Karachi", "Islamabad", "Rawalpindi", "Faisalabad", "Multan", "Peshawar", "Quetta", "Sialkot")

@Composable
fun CheckoutScreen(
    uiState: ArlMartUiState,
    buyNowProduct: ProductEntity?,
    onBack: () -> Unit,
    onPlaceOrder: (name: String, phone: String, address: String, city: String, payment: String) -> Unit
) {
    BackHandler(onBack = onBack)
    var fullName by remember { mutableStateOf(uiState.currentUser?.fullName ?: "") }
    var phone by remember { mutableStateOf(uiState.currentUser?.phone ?: "") }
    var city by remember { mutableStateOf(uiState.currentUser?.city?.ifBlank { "Lahore" } ?: "Lahore") }
    var address by remember { mutableStateOf(uiState.currentUser?.address ?: "") }
    var paymentMethod by remember { mutableStateOf("Cash on Delivery (COD)") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val subtotal = buyNowProduct?.pricePkr ?: uiState.cartSubtotal
    val delivery = if (subtotal == 0L || subtotal >= 10000L) 0L else 299L
    val total = subtotal + delivery
    val itemCount = if (buyNowProduct != null) 1 else uiState.cartCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GoldObsidianGradientHeader {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), tint = PureWhite)
                }
                Column {
                    Text(
                        text = "Checkout",
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = PureWhite
                    )
                    Text("Pakistan Express Dispatch", style = MaterialTheme.typography.bodySmall, color = BrightGold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Shipping Details", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; errorMsg = null },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; errorMsg = null },
                            label = { Text("Mobile Number (+92 3XX...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("City (Pakistan)", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(pakistanCities) { c ->
                                FilterChip(
                                    selected = city == c,
                                    onClick = { city = c },
                                    label = { Text(c) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ObsidianBlack,
                                        selectedLabelColor = BrightGold
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it; errorMsg = null },
                            label = { Text("Street Address / Sector / House #") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorMsg != null) {
                            Text(
                                text = errorMsg ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                        val methods = listOf(
                            Triple("Cash on Delivery (COD)", "Pay when your parcel arrives", Icons.Rounded.Payments),
                            Triple("JazzCash / EasyPaisa", "Instant mobile wallet payment", Icons.Rounded.PhoneAndroid),
                            Triple("Debit / Credit Card", "Visa & Mastercard accepted", Icons.Rounded.CreditCard)
                        )
                        methods.forEach { (title, sub, icon) ->
                            val selected = paymentMethod == title
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { paymentMethod = title }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { paymentMethod = title },
                                    colors = RadioButtonDefaults.colors(selectedColor = ImperialGold)
                                )
                                Icon(icon, null, tint = if (selected) ImperialGold else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall)
                                    Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Order Summary ($itemCount item${if (itemCount == 1) "" else "s"})", style = MaterialTheme.typography.titleMedium)
                        if (buyNowProduct != null) {
                            SummaryRow("1× ${buyNowProduct.title}", ArlMartRepository.formatPkr(buyNowProduct.pricePkr))
                        } else {
                            uiState.cartRows.forEach { row ->
                                SummaryRow("${row.quantity}× ${row.product.title}", ArlMartRepository.formatPkr(row.lineTotal))
                            }
                        }
                        SummaryRow("Delivery Fee", if (delivery == 0L) "FREE" else ArlMartRepository.formatPkr(delivery), highlight = delivery == 0L)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = ArlMartRepository.formatPkr(total),
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Button(
                onClick = {
                    if (fullName.isBlank() || phone.isBlank() || address.isBlank()) {
                        errorMsg = "Please complete your name, phone, and delivery address."
                    } else {
                        onPlaceOrder(fullName.trim(), phone.trim(), address.trim(), city, paymentMethod)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .height(52.dp)
                    .testTag("place_order_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) {
                Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Place Order · ${ArlMartRepository.formatPkr(total)}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
