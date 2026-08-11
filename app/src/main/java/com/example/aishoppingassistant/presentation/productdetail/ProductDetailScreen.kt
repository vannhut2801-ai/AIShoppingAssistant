package com.example.aishoppingassistant.presentation.productdetail

import com.example.aishoppingassistant.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.aishoppingassistant.domain.model.Review
import com.example.aishoppingassistant.presentation.wishlist.WishlistViewModel
import com.example.aishoppingassistant.ui.theme.*
import kotlin.math.roundToInt

import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onBackClick: () -> Unit,
    onAddToCartSuccess: () -> Unit = {},
    onChatClick: () -> Unit = {},
    onProductClick: (String) -> Unit = {},
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val product by viewModel.product.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isError by viewModel.error.collectAsState()
    val reviews by viewModel.reviews.collectAsState()
    val averageRating by viewModel.averageRating.collectAsState()
    val reviewCount by viewModel.reviewCount.collectAsState()
    val relatedProducts by viewModel.relatedProducts.collectAsState()
    var showAddedDialog by remember { mutableStateOf(false) }
    var quantity by remember { mutableIntStateOf(1) }
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var selectedSize by remember { mutableStateOf("") }
    val context = LocalContext.current
    val wishlistViewModel: WishlistViewModel = hiltViewModel()
    val isInWishlist = wishlistViewModel.isInWishlist(productId)

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onChatClick) {
                        Icon(
                            Icons.Default.Chat,
                            contentDescription = stringResource(R.string.chat_admin_title),
                            tint = Purple700
                        )
                    }
                    IconButton(onClick = { wishlistViewModel.toggleWishlist(productId) }) {
                        Icon(
                            if (isInWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isInWishlist) RedBadge else OnSurface
                        )
                    }
                    val shareProductLabel = stringResource(R.string.str_check_out_product)
                    val shareViaLabel = stringResource(R.string.str_chia_sẻ_qua_daf04f)
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "$shareProductLabel: ${product?.name}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, shareViaLabel))
                    }) {
                        Icon(
                            Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = OnSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Purple700)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Loading...", color = OnSurfaceVariant)
                        }
                    }
                }
                isError -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = Error,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Failed to load product",
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = { viewModel.loadProduct(productId) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple700)
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
                product != null -> {
                    val p = product!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // ── Image Gallery ──
                        ImageGallery(
                            imageUrls = if (p.imageUrls.isNotEmpty()) p.imageUrls else listOf(p.imageUrl),
                            selectedIndex = selectedImageIndex,
                            onSelectImage = { selectedImageIndex = it }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                            // ── Category Badge ──
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Purple50
                            ) {
                                Text(
                                    p.category,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Purple700,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // ── Product Name ──
                            Text(
                                p.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // ── Price Row ──
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.category_products_price_format).format(p.price),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                if (p.originalPrice > 0 && p.originalPrice > p.price) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.category_products_price_format).format(p.originalPrice),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PriceOld,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val discount = ((1 - p.price / p.originalPrice) * 100).toInt()
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFFFE0E0)
                                    ) {
                                        Text(
                                            "$discount% OFF",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Error,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // ── Rating Row ──
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(5) { index ->
                                    Icon(
                                        if (index < p.rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = null,
                                        tint = Color(0xFFFFC107),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "${p.rating}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnSurface
                                )
                                if (reviewCount > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "(${formatReviewCount(reviewCount)} ${stringResource(R.string.str_reviews_lower)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(16.dp))

                            // ── Features Row ──
                            if (p.features.isNotEmpty()) {
                                FeatureRow(p.features)
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // ── Color Selection ──
                            if (p.colors.isNotEmpty()) {
                                ColorSelector(
                                    colors = p.colors,
                                    selectedIndex = selectedColorIndex,
                                    onSelectColor = { selectedColorIndex = it }
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // ── Size Selection ──
                            SizeSelector(
                                selectedSize = selectedSize,
                                onSelectSize = { selectedSize = it }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(16.dp))

                            // ── Highlights ──
                            if (p.highlights.isNotEmpty()) {
                                HighlightsSection(p.highlights)
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // ── Reviews ──
                            if (reviewCount > 0) {
                                ReviewsSection(reviews, averageRating, reviewCount)
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // ── Related Products ──
                            if (relatedProducts.isNotEmpty()) {
                                RelatedProductsSection(
                                    products = relatedProducts,
                                    onProductClick = onProductClick
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = SurfaceGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // ── Quantity & Stock ──
                            QuantitySelector(
                                quantity = quantity,
                                stockCount = p.stockCount,
                                onQuantityChange = { quantity = it.coerceIn(1, maxOf(p.stockCount, 1)) }
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    // ── Fixed Bottom Action Buttons ──
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        shadowElevation = 8.dp,
                        color = White
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Cart icon button
                            OutlinedButton(
                                onClick = { onAddToCartSuccess() },
                                modifier = Modifier.size(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(0.dp),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(Purple700)
                                )
                            ) {
                                Icon(
                                    Icons.Outlined.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = Purple700,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Add to Cart button
                            Button(
                                onClick = {
                                    val colorName = if (selectedColorIndex < p.colors.size) p.colors[selectedColorIndex] else ""
                                    viewModel.addToCart(quantity, selectedSize, colorName)
                                    showAddedDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Purple700,
                                    contentColor = White
                                )
                            ) {
                                Text(stringResource(R.string.product_add_to_cart),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Buy Now button
                            Button(
                                onClick = {
                                    val colorName = if (selectedColorIndex < p.colors.size) p.colors[selectedColorIndex] else ""
                                    viewModel.addToCart(quantity, selectedSize, colorName)
                                    onAddToCartSuccess()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OnSurface,
                                    contentColor = White
                                )
                            ) {
                                Text(
                                    "Mua ngay",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Added to Cart Dialog ──
    if (showAddedDialog) {
        AlertDialog(
            onDismissRequest = { showAddedDialog = false },
            icon = {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MintGreen)
            },
            title = {
                Text(stringResource(R.string.product_detail_added_to_cart_title), fontWeight = FontWeight.SemiBold)
            },
            text = {
                Text(stringResource(R.string.product_detail_added_to_cart_message))
            },
            confirmButton = {
                TextButton(onClick = {
                    showAddedDialog = false
                    onAddToCartSuccess()
                }) {
                    Text("OK", color = Purple700)
                }
            }
        )
    }
}

// ──────────────────────────────────────────────
// Sub-composables
// ──────────────────────────────────────────────

@Composable
private fun ImageGallery(
    imageUrls: List<String>,
    selectedIndex: Int,
    onSelectImage: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .padding(start = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left thumbnails column
        Column(
            modifier = Modifier.width(74.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val visibleCount = minOf(imageUrls.size, 4)
            for (i in 0 until visibleCount) {
                val isOverlay = (i == 3 && imageUrls.size > 4)
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (selectedIndex == i) Modifier.border(2.dp, Purple700, RoundedCornerShape(10.dp))
                            else Modifier
                        )
                        .clickable { onSelectImage(i) }
                ) {
                    AsyncImage(
                        model = imageUrls[i],
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (isOverlay) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "+${imageUrls.size - 4}",
                                color = White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }

        // Main image with dots
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = imageUrls[selectedIndex],
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dot indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(imageUrls.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == selectedIndex) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == selectedIndex) Purple700
                                else Color(0xFFD0D0DD)
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(4.dp))
    }
}

@Composable
private fun FeatureRow(features: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val icons = listOf(
            Icons.Default.Headphones to stringResource(R.string.str_chống_ồn_4f705f),
            Icons.Default.BatteryFull to "Pin",
            Icons.Default.Bolt to stringResource(R.string.str_sạc_nhanh_03aef4),
            Icons.Default.Bluetooth to stringResource(R.string.str_đa_điểm_17c363)
        )
        features.take(4).forEachIndexed { index, _ ->
            val (icon, label) = if (index < icons.size) icons[index] else icons[0]
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(72.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Purple50),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = Purple700,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ColorSelector(
    colors: List<String>,
    selectedIndex: Int,
    onSelectColor: (Int) -> Unit
) {
    Column {
        Text(
            "${stringResource(R.string.str_color)}: ${colors[selectedIndex]}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = OnSurface
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            colors.forEachIndexed { index, colorName ->
                val colorValue = parseColor(colorName)
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colorValue)
                        .then(
                            if (isSelected) Modifier.border(3.dp, Purple700, CircleShape)
                            else Modifier.border(1.dp, Color(0xFFD0D0DD), CircleShape)
                        )
                        .clickable { onSelectColor(index) }
                )
            }
        }
    }
}

@Composable
private fun SizeSelector(
    selectedSize: String,
    onSelectSize: (String) -> Unit
) {
    val sizes = listOf("S", "M", "L", "XL", "XXL")
    Column {
        Text(
            "Kích thước",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = OnSurface
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            sizes.forEach { size ->
                val isSelected = selectedSize == size
                Surface(
                    modifier = Modifier
                        .clickable { onSelectSize(size) }
                        .then(
                            if (isSelected) Modifier.border(2.dp, Purple700, RoundedCornerShape(8.dp))
                            else Modifier.border(1.dp, Color(0xFFD0D0DD), RoundedCornerShape(8.dp))
                        ),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) Purple50 else White
                ) {
                    Text(
                        size,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Purple700 else OnSurface,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightsSection(highlights: List<String>) {
    Column {
        Text(
            stringResource(R.string.str_điểm_nổi_bật_09656d),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = OnSurface
        )
        Spacer(modifier = Modifier.height(10.dp))
        highlights.forEach { highlight ->
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MintGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    highlight,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun QuantitySelector(
    quantity: Int,
    stockCount: Int,
    onQuantityChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(stringResource(R.string.product_quantity),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = OnSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Inventory,
                    contentDescription = null,
                    tint = MintGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.product_in_stock),
                    style = MaterialTheme.typography.bodySmall,
                    color = MintGreen,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.str_thường_giao_trong_24h_af38ac),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
        }

        // Quantity stepper
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            IconButton(
                onClick = { if (quantity > 1) onQuantityChange(quantity - 1) },
                modifier = Modifier
                    .size(40.dp)
                    .border(1.dp, SurfaceGray, RoundedCornerShape(8.dp))
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = stringResource(R.string.str_giảm_facada),
                    modifier = Modifier.size(18.dp),
                    tint = OnSurface
                )
            }

            Text(
                "$quantity",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = OnSurface
            )

            IconButton(
                onClick = { if (quantity < stockCount) onQuantityChange(quantity + 1) },
                modifier = Modifier
                    .size(40.dp)
                    .border(1.dp, SurfaceGray, RoundedCornerShape(8.dp))
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.str_tăng_5dc5cc),
                    modifier = Modifier.size(18.dp),
                    tint = OnSurface
                )
            }
        }
    }
}

// ──────────────────────────────────────────────
// Reviews Section
// ──────────────────────────────────────────────

@Composable
private fun ReviewsSection(reviews: List<Review>, averageRating: Float, reviewCount: Int) {
    Column {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.str_đánh_giá_sản_phẩm_c42157),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            repeat(5) { index ->
                Icon(
                    if (index < averageRating.roundToInt()) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                String.format("%.1f", averageRating),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OnSurface
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                stringResource(R.string.str_reviewcount_đánh_giá_6ec950),
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Review list
        reviews.take(10).forEach { review ->
            ReviewCard(review)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceGray
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar placeholder
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Purple50
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            review.userName.ifBlank { review.userId }.take(1).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Purple700
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        review.userName.ifBlank { review.userId },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSurface
                    )
                    Text(
                        formatDate(review.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
                Row {
                    repeat(5) { index ->
                        Icon(
                            if (index < review.rating) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            if (review.comment.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    review.comment,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Review image thumbnails
            if (review.imageUrls.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(review.imageUrls.take(3)) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Review image",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
            // Reply
        }
    }
}

// ──────────────────────────────────────────────
// Related Products Section
// ──────────────────────────────────────────────

@Composable
private fun RelatedProductsSection(
    products: List<com.example.aishoppingassistant.domain.model.Product>,
    onProductClick: (String) -> Unit
) {
    Column {
        Text(
            stringResource(R.string.product_related_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OnSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                RelatedProductCard(product = product, onClick = { onProductClick(product.id) })
            }
        }
    }
}

@Composable
private fun RelatedProductCard(
    product: com.example.aishoppingassistant.domain.model.Product,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = White,
        shadowElevation = 2.dp
    ) {
        Column {
            AsyncImage(
                model = product.imageUrls.firstOrNull() ?: product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = OnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    stringResource(R.string.category_products_price_format).format(product.price),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Purple700
                )
            }
        }
    }
}

// ──────────────────────────────────────────────
// Utility
// ──────────────────────────────────────────────

private fun formatReviewCount(count: Int): String {
    return when {
        count >= 1_000_000 -> "${count / 1_000_000}M"
        count >= 1_000 -> "${count / 1000}.${(count % 1000) / 100}k"
        else -> "$count"
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
private fun parseColor(colorName: String): Color {
    return when (colorName.lowercase().trim()) {
        "white", stringResource(R.string.str_trắng_c6f66b) -> Color(0xFFF5F5F5)
        "black", stringResource(R.string.str_đen_861ef1) -> Color(0xFF2D2D2D)
        "silver", stringResource(R.string.str_bạc_81d928) -> Color(0xFFC0C0C0)
        "blue", stringResource(R.string.str_xanh_dương_d1ba5b) -> Color(0xFF2196F3)
        "red", "đỏ" -> Color(0xFFF44336)
        "green", stringResource(R.string.str_xanh_lá_8f3df1) -> Color(0xFF4CAF50)
        "purple", stringResource(R.string.str_tím_13ff1d) -> Color(0xFF9C27B0)
        "gold", stringResource(R.string.str_vàng_6f33f6) -> Color(0xFFFFC107)
        "pink", stringResource(R.string.str_hồng_e45511) -> Color(0xFFE91E63)
        "gray", "grey", stringResource(R.string.str_xám_3b86b9) -> Color(0xFF9E9E9E)
        "orange", "cam" -> Color(0xFFFF9800)
        "navy", "xanh navy" -> Color(0xFF1A237E)
        else -> Color(0xFFCCCCCC)
    }
}
