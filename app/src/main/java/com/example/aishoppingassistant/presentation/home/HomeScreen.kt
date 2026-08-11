package com.example.aishoppingassistant.presentation.home

import com.example.aishoppingassistant.R
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.aishoppingassistant.domain.model.PromoBanner
import com.example.aishoppingassistant.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class CategoryItem(
    val name: String,
    val icon: ImageVector,
    val bgColor: Color
)

data class FeaturedProduct(
    val id: String,
    val name: String,
    val imageUrl: String,
    val imageUrls: List<String> = emptyList(),
    val price: Double,
    val oldPrice: Double,
    val discountPercent: Int,
    val isNew: Boolean,
    val rating: Float,
    val reviewCount: Int,
    val category: String = "",
    val isFavorite: Boolean = false
)

data class QuickToolItem(
    val name: String,
    val icon: ImageVector,
    val bgColor: Color
)

val categoryIcons = mapOf(
    "Electronics" to Icons.Default.Devices,
    "Fashion" to Icons.Default.Checkroom,
    "Shoes" to Icons.Default.ShoppingBag,
    "Beauty" to Icons.Default.Face,
    "Home" to Icons.Default.Chair,
    "Sports" to Icons.Default.FitnessCenter,
    "Books" to Icons.Default.MenuBook,
    "Food" to Icons.Default.Restaurant,
    "Toys" to Icons.Default.Toys,
    "Health" to Icons.Default.LocalHospital
)

val categoryColors = listOf(
    PinkPastel, GreenPastel, OrangePastel, PurplePastel, YellowPastel,
    BluePastel, CyanPastel, MintGreen
)

val quickTools = listOf(
    QuickToolItem("Scan", Icons.Outlined.QrCodeScanner, PinkPastel),
    QuickToolItem("AI Chat", Icons.Outlined.AutoAwesome, PurplePastel),
    QuickToolItem("Deals", Icons.Outlined.Discount, OrangePastel)
)

@Composable
private fun CategoryDisplayName(name: String): String {
    return when (name) {
        "Fashion" -> stringResource(R.string.category_fashion)
        "Shoes" -> stringResource(R.string.category_shoes)
        "Electronics" -> stringResource(R.string.category_electronics)
        "Beauty" -> stringResource(R.string.category_beauty)
        "Home" -> stringResource(R.string.category_home)
        "Sports" -> stringResource(R.string.category_sports)
        "Books" -> stringResource(R.string.category_books)
        "Food" -> stringResource(R.string.category_food)
        "Toys" -> stringResource(R.string.category_toys)
        "Health" -> stringResource(R.string.category_health)
        else -> name
    }
}

@Composable
private fun QuickToolDisplayName(name: String): String {
    return when (name) {
        "Scan" -> stringResource(R.string.home_scan)
        "AI Chat" -> stringResource(R.string.home_ai_chat)
        "Deals" -> stringResource(R.string.home_deals)
        else -> name
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String = "User",
    onNavigateToChat: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onScanProduct: () -> Unit = {},
    onNearbyStores: () -> Unit = {},
    onNavigateToOrders: () -> Unit = {},
    onNavigateToWishlist: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    onNavigateToCoupons: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onViewAllCategories: () -> Unit = {},
    onViewAllRecommendations: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val products by viewModel.featuredProducts.collectAsState()
    val cartCount by viewModel.cartCount.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val flashSales by viewModel.flashSales.collectAsState()
    val flashSaleEndTime by viewModel.flashSaleEndTime.collectAsState()
    val banners by viewModel.banners.collectAsState()
    val context = LocalContext.current
    val categories = remember { viewModel.getCategories() }
    val discountProducts = remember(products) {
        products.filter { it.discountPercent > 0 }.shuffled().take(6)
    }
    val flashSaleProducts = flashSales.ifEmpty { discountProducts }

    var showNotifications by remember { mutableStateOf(false) }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ─── STICKY TOP BAR ───
            stickyHeader {
                TopBarSection(
                    cartCount = cartCount,
                    onSearchClick = onSearchClick,
                    onCartClick = { onNavigateToCategory("Cart") },
                    onNotificationsClick = { showNotifications = true }
                )
            }

            // ─── BANNER CAROUSEL ───
            item(key = "banner") {
                BannerCarousel(
                    banners = banners,
                    onBannerClick = { banner ->
                        when (banner.linkType) {
                            "product" -> onProductClick(banner.linkValue)
                            "category" -> onNavigateToCategory(banner.linkValue)
                            "url" -> {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(banner.linkValue))
                                context.startActivity(intent)
                            }
                            else -> { /* no-op */ }
                        }
                    }
                )
            }

            item(key = "banner_spacer") {
                Spacer(modifier = Modifier.height(Spacing.xl))
            }

            // ─── CATEGORIES GRID 2x4 ───
            item(key = "categories") {
                CategoryGridSection(
                    categories = categories,
                    onCategoryClick = onNavigateToCategory,
                    onViewAllCategories = onViewAllCategories
                )
            }

            item(key = "cat_spacer") {
                Spacer(modifier = Modifier.height(Spacing.xl))
            }

            // ─── FLASH SALE (conditional) ───
            if (flashSaleProducts.isNotEmpty()) {
                item(key = "flash_sale") {
                    FlashSaleSection(
                        products = flashSaleProducts,
                        endTimeMillis = flashSaleEndTime,
                        onProductClick = onProductClick
                    )
                }
                item(key = "flash_spacer") {
                    Spacer(modifier = Modifier.height(Spacing.xl))
                }
            }

            // ─── FEATURED PRODUCTS 2-COLUMN ───
            item(key = "featured") {
                FeaturedGridSection(
                    products = products,
                    isLoading = isLoading,
                    onProductClick = onProductClick,
                    onSeeAll = onViewAllRecommendations,
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onAddToCart = { viewModel.addToCart(it) }
                )
            }

            item(key = "featured_spacer") {
                Spacer(modifier = Modifier.height(Spacing.xl))
            }

            // ─── QUICK TOOLS ───
            item(key = "quick_tools") {
                QuickToolsSection(
                    onScanProduct = onScanProduct,
                    onAIChat = onNavigateToChat,
                    onDealsToday = { onNavigateToCategory("Deals") },
                    onNavigateToCoupons = onNavigateToCoupons
                )
            }

            // ─── BOTTOM PADDING ───
            item(key = "bottom_pad") {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // ─── NOTIFICATIONS DIALOG ───
    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text(stringResource(R.string.home_notifications_title), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    NotificationItem(stringResource(R.string.home_notif_welcome), stringResource(R.string.home_just_now))
                    NotificationItem(stringResource(R.string.home_notif_order_shipped), stringResource(R.string.home_hours_ago).format("2"))
                    NotificationItem(stringResource(R.string.home_notif_new_deals), stringResource(R.string.home_yesterday))
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text(stringResource(R.string.home_close))
                }
            }
        )
    }
}

@Composable
private fun NotificationItem(message: String, time: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Outlined.Notifications,
            contentDescription = null,
            tint = Purple700,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(Spacing.md))
        Column {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = OnSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(time, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }
    }
}

// ═══════════════ TOP BAR (sticky header) ═══════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBarSection(
    cartCount: Int,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 4.dp,
        color = White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo
            Text(
                text = "AIShop",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Purple700
            )

            // Right icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.home_search_hint),
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onCartClick) {
                    Box {
                        Icon(
                            Icons.Outlined.ShoppingCart,
                            contentDescription = stringResource(R.string.nav_cart),
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        if (cartCount > 0) {
                            Badge(
                                containerColor = RedBadge,
                                contentColor = White,
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "$cartCount",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                IconButton(onClick = onNotificationsClick) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.home_notifications),
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

// ═══════════════ SEARCH BAR ═══════════════
@Composable
private fun SearchBarSection(onSearchClick: () -> Unit) {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg)
            .height(52.dp)
            .clickable { onSearchClick() },
        placeholder = {
            Text(
                stringResource(R.string.home_search_placeholder),
                color = OnSurfaceVariant.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        leadingIcon = {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = OnSurfaceVariant)
        },
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple200,
            unfocusedBorderColor = Color(0xFFE0E0E8),
            focusedContainerColor = SurfaceGray,
            unfocusedContainerColor = SurfaceGray
        ),
        singleLine = true
    )
}

// ═══════════════ BANNER CAROUSEL ═══════════════
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BannerCarousel(
    banners: List<PromoBanner>,
    onBannerClick: (PromoBanner) -> Unit
) {
    if (banners.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { banners.size })
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll every 4 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            val nextPage = (pagerState.currentPage + 1) % banners.size
            coroutineScope.launch {
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Spacing.lg),
            pageSpacing = 12.dp
        ) { page ->
            val banner = banners[page]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBannerClick(banner) },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    if (banner.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = banner.imageUrl,
                            contentDescription = banner.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Purple700, Color(0xFF9B59B6), Purple700)
                                    )
                                )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                banner.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                banner.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = White.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = mapBannerTitleToIcon(banner.title),
                            contentDescription = null,
                            tint = White.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dot indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(banners.size) { index ->
                val isActive = pagerState.currentPage == index
                val width by animateFloatAsState(
                    targetValue = if (isActive) 20f else 8f,
                    label = "dot_width"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = width.dp, height = 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isActive) Purple700 else Purple200)
                )
            }
        }
    }
}

private fun mapBannerTitleToIcon(title: String): ImageVector {
    return when {
        title.contains("vận chuyển", ignoreCase = true) -> Icons.Default.LocalShipping
        title.contains("mới", ignoreCase = true) -> Icons.Default.NewReleases
        title.contains("khuyến mãi", ignoreCase = true) || title.contains("giảm", ignoreCase = true) -> Icons.Default.LocalOffer
        else -> Icons.Default.Campaign
    }
}

// ═══════════════ CATEGORIES GRID 2x4 ═══════════════
@Composable
private fun CategoryGridSection(
    categories: List<String>,
    onCategoryClick: (String) -> Unit,
    onViewAllCategories: () -> Unit
) {
    if (categories.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.home_categories),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = OnSurface
            )
            TextButton(onClick = onViewAllCategories) {
                Text(
                    stringResource(R.string.home_see_all) + " >",
                    color = Purple700,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.sm))

        val displayCategories = categories.take(8)
        val rows = displayCategories.chunked(4)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowCategories.forEach { catName ->
                        val icon = categoryIcons[catName]
                        val bgColor = categoryColors[categories.indexOf(catName) % categoryColors.size]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onCategoryClick(catName) }
                                .padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (icon != null) {
                                    Icon(
                                        icon,
                                        contentDescription = catName,
                                        tint = Purple700,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Text(
                                        catName.take(1),
                                        fontWeight = FontWeight.Bold,
                                        color = Purple700,
                                        fontSize = 18.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                CategoryDisplayName(catName),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    // Fill remaining slots if row has fewer than 4 items
                    repeat(4 - rowCategories.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ═══════════════ FLASH SALE ═══════════════
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FlashSaleSection(
    products: List<FeaturedProduct>,
    endTimeMillis: Long = 0L,
    onProductClick: (String) -> Unit
) {
    // Countdown timer: use real endTime if available, otherwise fall back to end of day
    var remainingSeconds by remember(endTimeMillis) {
        val targetEnd = if (endTimeMillis > 0) {
            endTimeMillis
        } else {
            val endOfDay = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 23)
                set(java.util.Calendar.MINUTE, 59)
                set(java.util.Calendar.SECOND, 59)
            }
            endOfDay.timeInMillis
        }
        val diff = ((targetEnd - System.currentTimeMillis()) / 1000)
        mutableIntStateOf(diff.coerceAtLeast(0).toInt())
    }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    val hours = remainingSeconds / 3600
    val minutes = (remainingSeconds % 3600) / 60
    val seconds = remainingSeconds % 60
    val timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.FlashOn,
                        contentDescription = null,
                        tint = Color(0xFFFF6D00),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.home_flash_sale),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF6D00)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.home_flash_sale_ending),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFF6D00)
                    ) {
                        Text(
                            timeStr,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Product LazyRow
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(products, key = { it.id }) { product ->
                    FlashSaleProductCard(
                        product = product,
                        onClick = { onProductClick(product.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashSaleProductCard(
    product: FeaturedProduct,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                AsyncImage(
                    model = product.imageUrls.firstOrNull() ?: product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                )
                // Discount badge
                if (product.discountPercent > 0) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart),
                        shape = RoundedCornerShape(bottomEnd = 6.dp),
                        color = Color(0xFFFF6D00)
                    ) {
                        Text(
                            "-${product.discountPercent}%",
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            color = White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                product.name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = OnSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.category_products_price_format).format(product.price),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6D00)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    stringResource(R.string.category_products_price_format).format(product.oldPrice),
                    style = MaterialTheme.typography.labelSmall,
                    color = PriceOld,
                    textDecoration = TextDecoration.LineThrough,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// ═══════════════ FEATURED PRODUCTS 2-COLUMN GRID ═══════════════
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedGridSection(
    products: List<FeaturedProduct>,
    isLoading: Boolean,
    onProductClick: (String) -> Unit,
    onSeeAll: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (FeaturedProduct) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.home_featured_for_you),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = OnSurface
            )
            TextButton(onClick = onSeeAll) {
                Text(
                    stringResource(R.string.home_see_all) + " >",
                    color = Purple700,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.md))

        if (isLoading && products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Purple700)
            }
        } else if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xxl),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.home_no_products),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }
        } else {
            // 2-column grid using chunked pairs
            val productPairs = products.chunked(2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                productPairs.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            FeaturedProductGridCard(
                                product = product,
                                onClick = { onProductClick(product.id) },
                                onToggleFavorite = { onToggleFavorite(product.id) },
                                modifier = Modifier
                                    .weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedProductGridCard(
    product: FeaturedProduct,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column {
            // Product image
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                AsyncImage(
                    model = product.imageUrls.firstOrNull() ?: product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Discount badge top-left
                if (product.discountPercent > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(4.dp),
                        color = OrangeBadge
                    ) {
                        Text(
                            "-${product.discountPercent}%",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // New badge top-right
                if (product.isNew) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        shape = RoundedCornerShape(4.dp),
                        color = MintGreen
                    ) {
                        Text(
                            stringResource(R.string.home_new_badge),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // Favorite button bottom-right
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                ) {
                    Icon(
                        if (product.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.home_favorite),
                        tint = if (product.isFavorite) RedBadge else OnSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Product info
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.category_products_price_format).format(product.price),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Purple700
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.category_products_price_format).format(product.oldPrice),
                        style = MaterialTheme.typography.labelSmall,
                        color = PriceOld,
                        textDecoration = TextDecoration.LineThrough,
                        fontSize = 10.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // Rating row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "${product.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "(${product.reviewCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

// ═══════════════ QUICK TOOLS ═══════════════
@Composable
private fun QuickToolsSection(
    onScanProduct: () -> Unit,
    onAIChat: () -> Unit,
    onDealsToday: () -> Unit,
    onNavigateToCoupons: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        quickTools.forEach { tool ->
            val onClick = when (tool.name) {
                "Scan" -> onScanProduct
                "AI Chat" -> onAIChat
                "Deals" -> onNavigateToCoupons
                else -> ({})
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(tool.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        tool.icon,
                        contentDescription = tool.name,
                        tint = Purple700,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    QuickToolDisplayName(tool.name),
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurface,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
