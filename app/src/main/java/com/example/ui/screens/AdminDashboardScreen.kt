package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ArlMartRepository
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.ArlImage
import com.example.ui.ArlMartUiState
import com.example.ui.components.categoryIcon
import com.example.ui.presetImageOptions
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonDiscount
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@Composable
fun AdminDashboardScreen(
    uiState: ArlMartUiState,
    onBack: () -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onSaveBanner: (BannerEntity) -> Unit,
    onToggleBanner: (BannerEntity) -> Unit,
    onDeleteBanner: (BannerEntity) -> Unit,
    onUpdateOrderStatus: (Int, String) -> Unit,
    onPersistPickedImage: suspend (android.net.Uri) -> String?
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showBannerDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        SubScreenTopBar(
            title = "Admin Dashboard",
            subtitle = "Owner: Arslan Malik · ARL MART Pakistan",
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBlack,
            contentColor = BrightGold,
            indicator = { positions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = BrightGold
                )
            }
        ) {
            listOf(
                "Analytics" to Icons.Rounded.Analytics,
                "Products" to Icons.Rounded.Inventory2,
                "Categories" to Icons.Rounded.Category,
                "Banners" to Icons.Rounded.ViewCarousel
            ).forEachIndexed { idx, (label, icon) ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, fontSize = 11.sp) },
                    icon = { Icon(icon, null, modifier = Modifier.size(18.dp)) }
                )
            }
        }

        when (selectedTab) {
            0 -> AdminAnalyticsTab(uiState, onUpdateOrderStatus)
            1 -> AdminProductsTab(
                uiState = uiState,
                onAdd = {
                    editingProduct = null
                    showProductDialog = true
                },
                onEdit = {
                    editingProduct = it
                    showProductDialog = true
                },
                onDelete = onDeleteProduct
            )
            2 -> AdminCategoriesTab(
                uiState = uiState,
                onAdd = { showCategoryDialog = true },
                onDelete = onDeleteCategory
            )
            3 -> AdminBannersTab(
                uiState = uiState,
                onAdd = { showBannerDialog = true },
                onToggle = onToggleBanner,
                onDelete = onDeleteBanner
            )
        }
    }

    if (showProductDialog) {
        ProductEditorDialog(
            initial = editingProduct,
            categories = uiState.categories.map { it.name },
            onDismiss = { showProductDialog = false },
            onPersistPickedImage = onPersistPickedImage,
            onSave = {
                onSaveProduct(it)
                showProductDialog = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            onDismiss = { showCategoryDialog = false },
            onSave = {
                onSaveCategory(it)
                showCategoryDialog = false
            }
        )
    }

    if (showBannerDialog) {
        BannerEditorDialog(
            categories = uiState.categories.map { it.name },
            onDismiss = { showBannerDialog = false },
            onPersistPickedImage = onPersistPickedImage,
            onSave = {
                onSaveBanner(it)
                showBannerDialog = false
            }
        )
    }
}

@Composable
private fun AdminAnalyticsTab(
    uiState: ArlMartUiState,
    onUpdateOrderStatus: (Int, String) -> Unit
) {
    val categoryDistribution = remember(uiState.products, uiState.categories) {
        uiState.categories.map { cat ->
            cat.name.take(6) to uiState.products.count { it.categoryName.equals(cat.name, true) }
        }
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Revenue", ArlMartRepository.formatPkr(uiState.totalRevenuePkr), "All orders", Modifier.weight(1f))
                KpiCard("Orders", "${uiState.orders.size}", "Placed", Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Products", "${uiState.products.size}", "${uiState.categories.size} departments", Modifier.weight(1f))
                KpiCard("Affiliate Clicks", "${uiState.totalAffiliateClicks}", "Partner referrals", Modifier.weight(1f))
            }
        }

        // Category inventory Canvas bar chart
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianBlack,
                border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Catalog Distribution by Category", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    val maxVal = (categoryDistribution.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val barCount = categoryDistribution.size.coerceAtLeast(1)
                        val slot = size.width / barCount
                        val barW = slot * 0.52f
                        categoryDistribution.forEachIndexed { i, (_, count) ->
                            val ratio = count.toFloat() / maxVal.toFloat()
                            val h = (size.height - 16f) * ratio.coerceAtLeast(0.06f)
                            val x = i * slot + (slot - barW) / 2f
                            val y = size.height - h
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(BrightGold, ImperialGold)),
                                topLeft = Offset(x, y),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        categoryDistribution.forEach { (short, count) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$count", color = BrightGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(short, color = PureWhite.copy(alpha = 0.7f), fontSize = 8.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Affiliate click tracking log
        item {
            Text("Affiliate Click Tracking", style = MaterialTheme.typography.titleMedium)
        }
        if (uiState.affiliateClicks.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "No affiliate link clicks logged yet. Tapping \"Buy on Partner Seller\" on any product logs a real tracked visit here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(uiState.affiliateClicks.take(10), key = { it.id }) { click ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, null, tint = ImperialGold, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(click.productTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${click.sellerName} · ${click.affiliateUrl}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Manage orders
        if (uiState.orders.isNotEmpty()) {
            item { Text("Recent Orders Management", style = MaterialTheme.typography.titleMedium) }
            items(uiState.orders, key = { "adm_ord_${it.id}" }) { ord ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ord.orderCode} · ${ord.customerName}", style = MaterialTheme.typography.titleSmall)
                            Text(ArlMartRepository.formatPkr(ord.totalPkr), style = MaterialTheme.typography.labelMedium, color = ImperialGold)
                        }
                        Text("${ord.city} · ${ord.itemsSummary}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Confirmed", "Shipped", "Delivered").forEach { status ->
                                FilterChip(
                                    selected = ord.status == status,
                                    onClick = { onUpdateOrderStatus(ord.id, status) },
                                    label = { Text(status, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (status == "Delivered") EmeraldVerified else ObsidianBlack,
                                        selectedLabelColor = PureWhite
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontFamily = PlayfairDisplayFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ImperialGold)
        }
    }
}

@Composable
private fun AdminProductsTab(
    uiState: ArlMartUiState,
    onAdd: () -> Unit,
    onEdit: (ProductEntity) -> Unit,
    onDelete: (ProductEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_product_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add New Product", style = MaterialTheme.typography.labelLarge)
            }
        }
        items(uiState.products, key = { it.id }) { p ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArlImage(
                        imageKey = p.imageKey,
                        contentDescription = p.title,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${p.categoryName} · Stock: ${p.stock}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${ArlMartRepository.formatPkr(p.pricePkr)} · ${p.affiliateClicks} clicks", style = MaterialTheme.typography.labelMedium, color = ImperialGold)
                    }
                    IconButton(onClick = { onEdit(p) }) {
                        Icon(Icons.Outlined.Edit, stringResource(R.string.cd_edit), tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { onDelete(p) }) {
                        Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.cd_delete), tint = CrimsonDiscount)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    uiState: ArlMartUiState,
    onAdd: () -> Unit,
    onDelete: (CategoryEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add Category", style = MaterialTheme.typography.labelLarge)
            }
        }
        items(uiState.categories, key = { it.id }) { cat ->
            val count = uiState.products.count { it.categoryName.equals(cat.name, true) }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianBlack
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(categoryIcon(cat.iconKey), null, tint = BrightGold, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleSmall)
                        Text("$count products · ${cat.subtitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDelete(cat) }) {
                        Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.cd_delete), tint = CrimsonDiscount)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBannersTab(
    uiState: ArlMartUiState,
    onAdd: () -> Unit,
    onToggle: (BannerEntity) -> Unit,
    onDelete: (BannerEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add Promotional Banner", style = MaterialTheme.typography.labelLarge)
            }
        }
        items(uiState.banners, key = { it.id }) { b ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArlImage(
                        imageKey = b.imageKey,
                        contentDescription = b.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.title, style = MaterialTheme.typography.titleSmall)
                            Text("${b.badgeText} · ${b.targetCategory}", style = MaterialTheme.typography.bodySmall, color = ImperialGold)
                        }
                        Switch(
                            checked = b.isActive,
                            onCheckedChange = { onToggle(b) },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = BrightGold)
                        )
                        IconButton(onClick = { onDelete(b) }) {
                            Icon(Icons.Outlined.DeleteOutline, stringResource(R.string.cd_delete), tint = CrimsonDiscount)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductEditorDialog(
    initial: ProductEntity?,
    categories: List<String>,
    onDismiss: () -> Unit,
    onPersistPickedImage: suspend (android.net.Uri) -> String?,
    onSave: (ProductEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var brand by remember { mutableStateOf(initial?.brand ?: "ARL Select") }
    var price by remember { mutableStateOf(initial?.pricePkr?.toString() ?: "") }
    var originalPrice by remember { mutableStateOf(initial?.originalPricePkr?.toString() ?: "") }
    var stock by remember { mutableStateOf(initial?.stock?.toString() ?: "10") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.categoryName ?: categories.firstOrNull() ?: "Mobile Phones") }
    var imageKey by remember { mutableStateOf(initial?.imageKey ?: "res:img_p_phone") }
    var affiliateUrl by remember { mutableStateOf(initial?.affiliateUrl ?: "https://www.daraz.pk/") }
    var sellerName by remember { mutableStateOf(initial?.sellerName ?: "ARL MART Official") }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: true) }
    var isTrending by remember { mutableStateOf(initial?.isTrending ?: false) }
    var isBestOffer by remember { mutableStateOf(initial?.isBestOffer ?: false) }
    var isNewArrival by remember { mutableStateOf(initial?.isNewArrival ?: true) }

    // Zero-permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onPersistPickedImage(uri)
                if (saved != null) imageKey = saved
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Product" else "Edit Product", fontFamily = PlayfairDisplayFamily) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArlImage(
                    imageKey = imageKey,
                    contentDescription = "Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upload_product_photo_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ImperialGold)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, tint = ImperialGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload Product Picture")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presetImageOptions) { (label, key) ->
                        FilterChip(
                            selected = imageKey == key,
                            onClick = { imageKey = key },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Product Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter(Char::isDigit) },
                        label = { Text("Price (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = originalPrice,
                        onValueChange = { originalPrice = it.filter(Char::isDigit) },
                        label = { Text("Original Rs.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it.filter(Char::isDigit) },
                    label = { Text("Stock Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ObsidianBlack,
                                selectedLabelColor = BrightGold
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sellerName, onValueChange = { sellerName = it }, label = { Text("Partner / Seller Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = affiliateUrl, onValueChange = { affiliateUrl = it }, label = { Text("Affiliate / Seller URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it }, colors = CheckboxDefaults.colors(checkedColor = ImperialGold))
                    Text("Featured", fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    Checkbox(checked = isTrending, onCheckedChange = { isTrending = it }, colors = CheckboxDefaults.colors(checkedColor = ImperialGold))
                    Text("Trending", fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isBestOffer, onCheckedChange = { isBestOffer = it }, colors = CheckboxDefaults.colors(checkedColor = ImperialGold))
                    Text("Best Offer", fontSize = 12.sp)
                    Spacer(Modifier.width(8.dp))
                    Checkbox(checked = isNewArrival, onCheckedChange = { isNewArrival = it }, colors = CheckboxDefaults.colors(checkedColor = ImperialGold))
                    Text("New", fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = price.toLongOrNull() ?: 0L
                    val orig = (originalPrice.toLongOrNull() ?: p).coerceAtLeast(p)
                    if (title.isNotBlank() && p > 0L) {
                        onSave(
                            ProductEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                description = description.trim().ifBlank { "Curated luxury product available on ARL MART Pakistan." },
                                pricePkr = p,
                                originalPricePkr = orig,
                                categoryName = category,
                                imageKey = imageKey,
                                rating = initial?.rating ?: 4.8f,
                                reviewCount = initial?.reviewCount ?: 12,
                                stock = stock.toIntOrNull() ?: 10,
                                brand = brand.trim().ifBlank { "ARL Select" },
                                badge = if (isNewArrival) "NEW" else if (isBestOffer) "DEAL" else "FEATURED",
                                isFeatured = isFeatured,
                                isTrending = isTrending,
                                isBestOffer = isBestOffer,
                                isNewArrival = isNewArrival,
                                affiliateUrl = affiliateUrl.trim(),
                                sellerName = sellerName.trim().ifBlank { "ARL MART Official" },
                                affiliateClicks = initial?.affiliateClicks ?: 0
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) {
                Text("Save Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CategoryEditorDialog(
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var iconKey by remember { mutableStateOf("phone") }
    val icons = listOf("phone", "headphones", "laptop", "mens", "womens", "shoes", "watch", "beauty", "home")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Category", fontFamily = PlayfairDisplayFamily) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Short Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(icons) { key ->
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { iconKey = key },
                            color = if (iconKey == key) ObsidianBlack else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (iconKey == key) BrightGold else MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(categoryIcon(key), key, tint = if (iconKey == key) BrightGold else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            CategoryEntity(
                                name = name.trim(),
                                iconKey = iconKey,
                                imageKey = "res:img_hero_flagship",
                                subtitle = subtitle.trim().ifBlank { "Curated collection" },
                                sortOrder = 10
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) {
                Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun BannerEditorDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onPersistPickedImage: suspend (android.net.Uri) -> String?,
    onSave: (BannerEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("LIMITED OFFER") }
    var cta by remember { mutableStateOf("Shop Now") }
    var targetCat by remember { mutableStateOf(categories.firstOrNull() ?: "Mobile Phones") }
    var imageKey by remember { mutableStateOf("res:img_hero_flagship") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onPersistPickedImage(uri)
                if (saved != null) imageKey = saved
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Promotional Banner", fontFamily = PlayfairDisplayFamily) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Banner Image")
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Banner Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge (e.g., GRAND SALE)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cta, onValueChange = { cta = it }, label = { Text("Button Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { c ->
                        FilterChip(selected = targetCat == c, onClick = { targetCat = c }, label = { Text(c, fontSize = 11.sp) }, modifier = Modifier.height(48.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            BannerEntity(
                                title = title.trim(),
                                subtitle = subtitle.trim().ifBlank { "Exclusive deals now live across Pakistan." },
                                badgeText = badge.trim(),
                                ctaText = cta.trim().ifBlank { "Shop Now" },
                                targetCategory = targetCat,
                                imageKey = imageKey,
                                isActive = true
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = BrightGold)
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
