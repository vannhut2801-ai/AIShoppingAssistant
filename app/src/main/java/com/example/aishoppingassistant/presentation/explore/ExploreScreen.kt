package com.example.aishoppingassistant.presentation.explore

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.presentation.home.FeaturedProduct
import com.example.aishoppingassistant.presentation.home.HomeViewModel
import com.example.aishoppingassistant.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ─── Banner data ────────────────────────────────────────────────────────────
private data class Banner(
    val titleRes: Int,
    val descRes: Int,
    val gradientStart: Color,
    val gradientEnd: Color
)

private val bannerList = listOf(
    Banner(R.string.explore_banner_summer_title, R.string.explore_banner_summer_desc,
        Color(0xFF6B21A8), Color(0xFFEC4899)),
    Banner(R.string.explore_banner_new_title, R.string.explore_banner_new_desc,
        Color(0xFF2563EB), Color(0xFF06B6D4)),
    Banner(R.string.explore_banner_free_ship_title, R.string.explore_banner_free_ship_desc,
        Color(0xFFEA580C), Color(0xFFF59E0B))
)

// ─── Category data ──────────────────────────────────────────────────────────
private data class ExploreCategory(
    val nameKey: String,
    val icon: ImageVector,
    val pastelColor: Color
)

private val exploreCategories = listOf(
    ExploreCategory("Fashion", Icons.Filled.ShoppingBag,
        Color(0xFFFFE0EC)),
    ExploreCategory("Shoes", Icons.Filled.DirectionsRun,
        Color(0xFFD4F5E9)),
    ExploreCategory("Electronics", Icons.Filled.Laptop,
        Color(0xFFFFEED4)),
    ExploreCategory("Beauty", Icons.Filled.Face,
        Color(0xFFEAD5FF)),
    ExploreCategory("Home & Living", Icons.Filled.Chair,
        Color(0xFFFFF3CD)),
    ExploreCategory("Sports", Icons.Filled.SportsSoccer,
        Color(0xFFD5F0E2)),
    ExploreCategory("Books", Icons.Filled.MenuBook,
        Color(0xFFFFDDD6)),
    ExploreCategory("Toys", Icons.Filled.Toys,
        Color(0xFFFFE4C4))
)

// ─── Category name resolver ─────────────────────────────────────────────────
@Composable
private fun categoryDisplayName(nameKey: String): String {
    return when (nameKey) {
        "Fashion" -> stringResource(R.string.category_fashion)
        "Shoes" -> stringResource(R.string.category_shoes)
        "Electronics" -> stringResource(R.string.category_electronics)
        "Beauty" -> stringResource(R.string.category_beauty)
        "Home & Living" -> stringResource(R.string.category_home)
        "Sports" -> stringResource(R.string.category_sports)
        "Books" -> stringResource(R.string.category_books)
        "Toys" -> stringResource(R.string.category_toys)
        else -> nameKey
    }
}

// ─── Price formatter ────────────────────────────────────────────────────────
@Composable
private fun formatPrice(price: Double): String {
    return stringResource(R.string.category_products_price_format).format(price)
}

// ─── Main Screen ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExploreScreen(
    onCategoryClick: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onCameraClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val featuredProducts by viewModel.featuredProducts.collectAsState()
    val trendingProducts = remember(featuredProducts) {
        featuredProducts.sortedByDescending { it.rating }.take(6)
    }
    val flashSaleProducts = remember(featuredProducts) {
        featuredProducts.filter { it.discountPercent > 0 }.sortedByDescending { it.discountPercent }
    }

    Scaffold(
        containerColor = Color(0xFFF8F9FA),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.nav_explore),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B21A8)
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF6B21A8)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── 1. Search bar ──────────────────────────────────────────────
            item {
                SearchBarSection(onSearchClick = onSearchClick, onCameraClick = onCameraClick)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // ── 2. Banner carousel ─────────────────────────────────────────
            item {
                BannerCarousel()
                Spacer(modifier = Modifier.height(20.dp))
            }

            // ── 3. Category grid ───────────────────────────────────────────
            item {
                SectionHeader(
                    title = stringResource(R.string.explore_categories_title),
                    onSeeAll = null
                )
                Spacer(modifier = Modifier.height(12.dp))
                CategoryGrid(onCategoryClick = onCategoryClick)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // ── 4. Trending products ───────────────────────────────────────
            if (trendingProducts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.explore_trending_title),
                        icon = Icons.Filled.LocalFireDepartment,
                        iconTint = Color(0xFFEF4444),
                        onSeeAll = null
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                items(
                    trendingProducts.chunked(2),
                    key = { it.firstOrNull()?.id ?: "trending-row-0" }
                ) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { product ->
                            ProductCard(
                                product = product,
                                onClick = { onProductClick(product.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                item { Spacer(modifier = Modifier.height(4.dp)) }
            }

            // ── 5. Flash sale ──────────────────────────────────────────────
            if (flashSaleProducts.isNotEmpty()) {
                item {
                    FlashSaleHeader()
                    Spacer(modifier = Modifier.height(12.dp))
                }
                item {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(flashSaleProducts, key = { it.id }) { product ->
                            FlashSaleCard(
                                product = product,
                                onClick = { onProductClick(product.id) }
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }

            // bottom spacing
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ─── 1. Search bar composable ───────────────────────────────────────────────
@Composable
private fun SearchBarSection(onSearchClick: () -> Unit, onCameraClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSearchClick() }
            .background(Color.White)
            .border(1.dp, Color(0xFFE9D5FF), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Search,
                contentDescription = "Tìm kiếm",
                tint = Color(0xFF7C3AED),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.explore_search_placeholder),
                color = Color.Gray,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onCameraClick) {
                Icon(
                    Icons.Filled.CameraAlt,
                    contentDescription = "Chụp ảnh tìm kiếm",
                    tint = Color(0xFF7C3AED),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ─── 2. Banner carousel ─────────────────────────────────────────────────────
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BannerCarousel() {
    val pagerState = rememberPagerState(pageCount = { bannerList.size })
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            val nextPage = (pagerState.currentPage + 1) % bannerList.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val banner = bannerList[page]
            BannerCard(banner)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dot indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(bannerList.size) { index ->
                val isSelected = index == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isSelected) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color(0xFF6B21A8) else Color(0xFFD8B4FE)
                        )
                )
            }
        }
    }
}

@Composable
private fun BannerCard(banner: Banner) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(banner.gradientStart, banner.gradientEnd),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = stringResource(banner.titleRes),
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(banner.descRes),
                color = White.copy(alpha = 0.9f),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.clickable { }
            ) {
                Text(
                    text = stringResource(R.string.explore_shop_now),
                    color = banner.gradientStart,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

// ─── 3. Category grid ───────────────────────────────────────────────────────
@Composable
private fun CategoryGrid(onCategoryClick: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        exploreCategories.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { cat ->
                    CategoryItem(
                        icon = cat.icon,
                        label = categoryDisplayName(cat.nameKey),
                        color = cat.pastelColor,
                        onClick = { onCategoryClick(cat.nameKey) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(4 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .clickable { onClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF6B21A8),
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = OnSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontSize = 11.sp,
            lineHeight = 13.sp
        )
    }
}

// ─── 4. Section header ──────────────────────────────────────────────────────
@Composable
private fun SectionHeader(
    title: String,
    icon: ImageVector? = null,
    iconTint: Color = Color.Unspecified,
    onSeeAll: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = OnSurface
            )
        }
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll, contentPadding = PaddingValues(0.dp)) {
                Text(
                    stringResource(R.string.explore_see_all),
                    color = Color(0xFF6B21A8),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ─── 5. Product card (trending) ─────────────────────────────────────────────
@Composable
private fun ProductCard(
    product: FeaturedProduct,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column {
            // Image
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                )
                if (product.isNew) {
                    Surface(
                        color = Color(0xFF10B981),
                        shape = RoundedCornerShape(bottomStart = 8.dp),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = stringResource(R.string.home_new_badge),
                            color = White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                if (product.discountPercent > 0) {
                    Surface(
                        color = Color(0xFFEF4444),
                        shape = RoundedCornerShape(topStart = 8.dp),
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            color = White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            // Info
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = OnSurface,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatPrice(product.price),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B21A8),
                        fontSize = 13.sp
                    )
                    if (product.oldPrice > 0 && product.oldPrice > product.price) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatPrice(product.oldPrice),
                            color = Color.Gray,
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                if (product.rating > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = product.rating.toString(),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ─── 6. Flash sale section ──────────────────────────────────────────────────
@Composable
private fun FlashSaleHeader() {
    // Countdown timer state
    var remainingSeconds by remember { mutableStateOf(3 * 3600 + 22 * 60 + 15) } // demo: 3h22m15s

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        }
    }

    val hours = remainingSeconds / 3600
    val minutes = (remainingSeconds % 3600) / 60
    val seconds = remainingSeconds % 60

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.FlashOn,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                stringResource(R.string.explore_flash_sale_title),
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Color(0xFFEF4444)
            )
            Spacer(modifier = Modifier.width(12.dp))
            // Countdown boxes
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(R.string.explore_flash_sale_ending), fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                TimeBox(hours / 10)
                TimeBox(hours % 10)
                Text(":", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                TimeBox(minutes / 10)
                TimeBox(minutes % 10)
                Text(":", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                TimeBox(seconds / 10)
                TimeBox(seconds % 10)
            }
        }
        TextButton(onClick = { }, contentPadding = PaddingValues(0.dp)) {
            Text(
                stringResource(R.string.explore_see_all),
                color = Color(0xFF6B21A8),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TimeBox(value: Int) {
    Surface(
        color = Color(0xFFEF4444),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = value.toString(),
            color = White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun FlashSaleCard(
    product: FeaturedProduct,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(140.dp)
            .clickable { onClick() }
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                )
                Surface(
                    color = Color(0xFFEF4444),
                    shape = RoundedCornerShape(bottomStart = 8.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "-${product.discountPercent}%",
                        color = White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatPrice(product.price),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatPrice(product.oldPrice),
                        color = Color.Gray,
                        fontSize = 10.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }
        }
    }
}
