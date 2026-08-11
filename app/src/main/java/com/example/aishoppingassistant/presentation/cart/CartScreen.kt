package com.example.aishoppingassistant.presentation.cart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.domain.model.CartItem
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.model.Promo
import com.example.aishoppingassistant.domain.model.Voucher
import com.example.aishoppingassistant.ui.theme.*

// ─── Helper: Vietnamese currency format ───
private fun formatVND(amount: Double): String {
    val rounded = kotlin.math.round(amount).toLong()
    val raw = String.format("%,d", rounded)
    return "${raw.replace(",", ".")}đ"
}

// ─── Colors ───
private val ShopeeOrange = Color(0xFFEE4D2D)
private val PriceRed = Color(0xFFD32F2F)
private val GreenBadge = Color(0xFF00B894)
private val GreyVariant = Color(0xFF757575)
private val LightOrangeBg = Color(0xFFFFF3E0)
private val BorderGrey = Color(0xFFE0E0E0)
private val DisabledGrey = Color(0xFFBDBDBD)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val BgGrey = Color(0xFFF5F5F5)
private val DividerGrey = Color(0xFFEEEEEE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onCheckoutClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit = {},
    viewModel: CartViewModel = hiltViewModel()
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val cartTotal by viewModel.cartTotal.collectAsState()
    val cartCount by viewModel.cartCount.collectAsState()
    val appliedPromo by viewModel.appliedPromo.collectAsState()
    val appliedVoucher by viewModel.appliedVoucher.collectAsState()
    val discountAmount by viewModel.discountAmount.collectAsState()
    val finalTotal by viewModel.finalTotal.collectAsState()
    val availableVouchers by viewModel.availableVouchers.collectAsState()
    val promoMessage by viewModel.promoMessage.collectAsState()
    val context = LocalContext.current

    var showPromoDialog by remember { mutableStateOf(false) }
    var showVoucherSheet by remember { mutableStateOf(false) }
    var promoCodeInput by remember { mutableStateOf("") }

    // Checkbox state
    val checkedItems = remember { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(cartItems) {
        cartItems.forEach { item ->
            if (!checkedItems.containsKey(item.productId)) {
                checkedItems[item.productId] = true
            }
        }
        checkedItems.keys.retainAll(cartItems.map { it.productId }.toSet())
    }

    val allChecked = cartItems.isNotEmpty() && cartItems.all { checkedItems[it.productId] == true }
    val checkedItemCount = cartItems.count { checkedItems[it.productId] == true }
    val checkedTotal = cartItems
        .filter { checkedItems[it.productId] == true }
        .sumOf { it.price * it.quantity }

    LaunchedEffect(Unit) {
        viewModel.loadVouchers()
    }

    // ─── Main layout ───
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGrey)
    ) {
        if (cartItems.isEmpty()) {
            EmptyCart(
                modifier = Modifier.fillMaxSize(),
                onShopNow = onBack
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // ─── Header ───
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 1.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.common_back), modifier = Modifier.size(22.dp))
                            }
                            Text(
                                text = "Giỏ hàng ($cartCount)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { /* Edit mode toggle */ }) {
                                Text(
                                    stringResource(R.string.common_edit),
                                    color = Purple700,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        // Select All row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = allChecked,
                                onCheckedChange = { checked ->
                                    cartItems.forEach { item ->
                                        checkedItems[item.productId] = checked
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Purple700)
                            )
                            Text(
                                stringResource(R.string.cart_select_all),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.clickable {
                                    val newState = !allChecked
                                    cartItems.forEach { item ->
                                        checkedItems[item.productId] = newState
                                    }
                                }
                            )
                        }
                    }
                }

                // ─── Cart Items ───
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
                ) {
                    // Shipping banner
                    item(key = "shipping_banner") {
                        FreeShippingBanner(cartTotal = cartTotal)
                    }

                    items(cartItems, key = { "cart_${it.productId}" }) { item ->
                        CartItemCard(
                            item = item,
                            checked = checkedItems[item.productId] ?: true,
                            onCheckedChange = { checked -> checkedItems[item.productId] = checked },
                            onIncrease = { viewModel.increaseQuantity(item) },
                            onDecrease = { viewModel.decreaseQuantity(item) },
                            onRemove = { viewModel.removeItem(item.productId) },
                            onClick = { onProductClick(item.productId) }
                        )
                    }

                    // Coupon section
                    item(key = "coupon_section") {
                        CouponSection(
                            appliedPromo = appliedPromo,
                            appliedVoucher = appliedVoucher,
                            discountAmount = discountAmount,
                            onPromoClick = { showPromoDialog = true },
                            onVoucherClick = { showVoucherSheet = true },
                            onRemovePromo = { viewModel.removePromo() },
                            onRemoveVoucher = { viewModel.removeVoucher() }
                        )
                    }

                    // Order Summary
                    item(key = "order_summary") {
                        OrderSummary(
                            itemCount = cartCount,
                            subtotal = cartTotal,
                            discountAmount = discountAmount,
                            finalTotal = finalTotal,
                            hasFreeShipping = cartTotal >= 499.0
                        )
                    }

                    // Error / success message
                    promoMessage?.let { msg ->
                        item(key = "promo_message") {
                            PromoMessageBanner(msg)
                        }
                    }

                    // Recommendations
                    item(key = "recommendations") {
                        RecommendationSection(onAddToCart = { product ->
                            viewModel.addItem(product)
                        })
                    }

                    // Bottom spacer for sticky bar
                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }

                // ─── Sticky Bottom Bar ───
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = SurfaceWhite
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Select all + total
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = allChecked,
                                onCheckedChange = { checked ->
                                    cartItems.forEach { item ->
                                        checkedItems[item.productId] = checked
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Purple700)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "Tổng thanh toán",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GreyVariant
                                )
                                Text(
                                    text = formatVND(checkedTotal),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PriceRed
                                )
                            }
                        }

                        // Checkout button
                        Button(
                            onClick = onCheckoutClick,
                            enabled = checkedItemCount > 0,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Purple700,
                                disabledContainerColor = DisabledGrey
                            ),
                            contentPadding = PaddingValues(horizontal = 28.dp)
                        ) {
                            Text(
                                text = "Mua hàng ($checkedItemCount)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // ─── Dialogs ───
    if (showPromoDialog) {
        PromoCodeDialog(
            promoCode = promoCodeInput,
            message = promoMessage,
            onPromoCodeChange = { promoCodeInput = it },
            onDismiss = {
                showPromoDialog = false
                promoCodeInput = ""
            },
            onApply = {
                viewModel.applyPromoCode(promoCodeInput)
            }
        )
    }

    LaunchedEffect(appliedPromo) {
        if (appliedPromo != null && showPromoDialog) {
            showPromoDialog = false
            promoCodeInput = ""
        }
    }

    if (showVoucherSheet) {
        VoucherBottomSheet(
            appliedVoucher = appliedVoucher,
            availableVouchers = availableVouchers,
            onDismiss = { showVoucherSheet = false },
            onSelectVoucher = { voucher ->
                viewModel.applyVoucher(voucher)
                showVoucherSheet = false
            }
        )
    }
}

// ─── FREE SHIPPING BANNER ───
@Composable
private fun FreeShippingBanner(cartTotal: Double) {
    val threshold = 499.0
    val progress = (cartTotal / threshold).coerceIn(0.0, 1.0).toFloat()
    val amountAway = (threshold - cartTotal).coerceAtLeast(0.0)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        color = LightOrangeBg,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocalShipping,
                contentDescription = null,
                tint = ShopeeOrange,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (amountAway > 0) {
                    Text(
                        text = "Thêm ${formatVND(amountAway)} để được miễn phí vận chuyển",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF5D4037)
                    )
                } else {
                    Text(
                        text = "Bạn đã được miễn phí vận chuyển!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = GreenBadge
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ShopeeOrange,
                    trackColor = Color(0xFFFFE0B2),
                )
            }
        }
    }
}

// ─── CART ITEM CARD ───
@Composable
private fun CartItemCard(
    item: CartItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Checkbox
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.padding(top = 28.dp),
                colors = CheckboxDefaults.colors(checkedColor = Purple700)
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Product image
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                val variantText = if (item.variant.isNotBlank()) "Phân loại: ${item.variant}" else ""
                if (variantText.isNotEmpty()) {
                    Text(
                        text = variantText,
                        style = MaterialTheme.typography.bodySmall,
                        color = GreyVariant,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quantity row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Decrease
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BgGrey)
                            .clickable(onClick = onDecrease),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = "Giảm",
                            modifier = Modifier.size(16.dp),
                            tint = GreyVariant
                        )
                    }
                    Text(
                        text = "${item.quantity}",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    // Increase
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BgGrey)
                            .clickable(onClick = onIncrease),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Tăng",
                            modifier = Modifier.size(16.dp),
                            tint = GreyVariant
                        )
                    }
                }
            }

            // Price + delete
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Text(
                    text = formatVND(item.price),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = PriceRed
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Xóa",
                        tint = GreyVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ─── COUPON SECTION ───
@Composable
private fun CouponSection(
    appliedPromo: Promo?,
    appliedVoucher: Voucher?,
    discountAmount: Double,
    onPromoClick: () -> Unit,
    onVoucherClick: () -> Unit,
    onRemovePromo: () -> Unit,
    onRemoveVoucher: () -> Unit
) {
    val hasApplied = appliedPromo != null || appliedVoucher != null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column {
            // Dashed border effect via drawBehind
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val stroke = Stroke(
                            width = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                        drawRoundRect(
                            color = if (hasApplied) ShopeeOrange else Purple700.copy(alpha = 0.4f),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                            style = stroke
                        )
                    }
                    .clickable {
                        if (hasApplied) {
                            if (appliedPromo != null) onRemovePromo()
                            else onRemoveVoucher()
                        } else {
                            onPromoClick()
                        }
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.ConfirmationNumber,
                    contentDescription = null,
                    tint = if (hasApplied) ShopeeOrange else Purple700,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mã giảm giá",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    if (hasApplied) {
                        val label = appliedPromo?.code ?: appliedVoucher?.title ?: ""
                        Text(
                            text = "$label (-${formatVND(discountAmount)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShopeeOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "Chọn hoặc nhập mã",
                            style = MaterialTheme.typography.bodySmall,
                            color = GreyVariant
                        )
                    }
                }
                if (hasApplied) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = ShopeeOrange.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Đã áp dụng",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ShopeeOrange
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GreyVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Voucher row
            if (!hasApplied) {
                HorizontalDivider(color = DividerGrey, thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onVoucherClick)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        tint = Purple700,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Voucher của Shop",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = GreyVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ─── PROMO MESSAGE BANNER ───
@Composable
private fun PromoMessageBanner(msg: String) {
    val isSuccess = msg.contains("Đã") || msg.contains("thành công")
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (isSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    ) {
        Text(
            text = msg,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isSuccess) GreenBadge else Color(0xFFC62828),
            fontWeight = FontWeight.Medium
        )
    }
}

// ─── ORDER SUMMARY ───
@Composable
private fun OrderSummary(
    itemCount: Int,
    subtotal: Double,
    discountAmount: Double,
    finalTotal: Double,
    hasFreeShipping: Boolean
) {
    val shippingFee = if (hasFreeShipping) 0.0 else 30.0
    val total = finalTotal + shippingFee

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SummaryRow("Tạm tính ($itemCount sản phẩm)", formatVND(subtotal))
            Spacer(modifier = Modifier.height(8.dp))

            SummaryRow(
                "Phí vận chuyển",
                if (hasFreeShipping) "Miễn phí" else formatVND(shippingFee),
                valueColor = if (hasFreeShipping) GreenBadge else GreyVariant
            )

            if (discountAmount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRow(
                    "Giảm giá",
                    "-${formatVND(discountAmount)}",
                    valueColor = GreenBadge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DividerGrey)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tổng cộng",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatVND(total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PriceRed
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = GreyVariant) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = GreyVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = valueColor)
    }
}

// ─── RECOMMENDATIONS ───
@Composable
private fun RecommendationSection(onAddToCart: (Product) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Có thể bạn cũng thích",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        val recProducts = remember {
            listOf(
                Product("p1", "Herschel Backpack", "Stylish backpack", 59.99, "", "Accessories", "Herschel", 4.5f, 20, null),
                Product("p2", "Ray-Ban Sunglasses", "UV protection", 129.99, "", "Accessories", "Ray-Ban", 4.7f, 15, null),
                Product("p3", "Chanel No.5 Perfume", "Classic scent", 99.99, "", "Beauty", "Chanel", 4.8f, 10, null),
                Product("p4", "Leather Wallet", "Premium leather", 45.99, "", "Accessories", "Generic", 4.3f, 30, null)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(recProducts, key = { "rec_${it.id}" }) { product ->
                RecommendationCard(product = product, onAddToCart = onAddToCart)
            }
        }
    }
}

@Composable
private fun RecommendationCard(product: Product, onAddToCart: (Product) -> Unit) {
    Card(
        modifier = Modifier.width(130.dp),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)),
                    contentScale = ContentScale.Crop
                )
                // Add to cart button
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp)
                        .size(26.dp)
                        .clickable { onAddToCart(product) },
                    shape = CircleShape,
                    color = Purple700
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Thêm",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp
                )
                Text(
                    text = formatVND(product.price),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PriceRed,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ─── PROMO CODE DIALOG ───
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PromoCodeDialog(
    promoCode: String,
    message: String?,
    onPromoCodeChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.cart_promo_title), fontWeight = FontWeight.SemiBold)
        },
        text = {
            Column {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = onPromoCodeChange,
                    label = { Text(stringResource(R.string.cart_promo_label)) },
                    placeholder = { Text(stringResource(R.string.cart_promo_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = message != null && !message.startsWith("Đã"),
                    supportingText = message?.let {
                        { Text(it, color = if (it.startsWith("Đã")) Purple700 else MaterialTheme.colorScheme.error) }
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onApply,
                enabled = promoCode.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Purple700)
            ) {
                Text(stringResource(R.string.cart_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

// ─── VOUCHER BOTTOM SHEET ───
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VoucherBottomSheet(
    appliedVoucher: Voucher?,
    availableVouchers: List<Voucher>,
    onDismiss: () -> Unit,
    onSelectVoucher: (Voucher) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                stringResource(R.string.cart_select_voucher),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (availableVouchers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.ConfirmationNumber,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = GreyVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Không có voucher nào",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GreyVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(availableVouchers) { voucher ->
                        VoucherCard(
                            voucher = voucher,
                            isApplied = appliedVoucher?.id == voucher.id,
                            onApply = { onSelectVoucher(voucher) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoucherCard(
    voucher: Voucher,
    isApplied: Boolean,
    onApply: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isApplied) Color(0xFFF0F4FF) else SurfaceWhite
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = if (isApplied) BorderStroke(2.dp, Purple700) else null
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Purple700.copy(alpha = 0.08f)
            ) {
                Text(
                    text = if (voucher.discountType == "percentage")
                        "${voucher.discountValue.toInt()}%"
                    else
                        formatVND(voucher.discountValue),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Purple700
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = voucher.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = voucher.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = GreyVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (voucher.minOrder > 0) {
                    Text(
                        text = "Đơn tối thiểu: ${formatVND(voucher.minOrder)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GreyVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isApplied) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Đã chọn",
                    tint = GreenBadge,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                OutlinedButton(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    border = BorderStroke(1.dp, Purple700)
                ) {
                    Text(stringResource(R.string.cart_apply), style = MaterialTheme.typography.labelSmall, color = Purple700)
                }
            }
        }
    }
}

// ─── EMPTY STATE ───
@Composable
private fun EmptyCart(
    modifier: Modifier = Modifier,
    onShopNow: () -> Unit = {}
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = GreyVariant.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                stringResource(R.string.cart_empty),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = GreyVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Thêm sản phẩm để bắt đầu mua sắm",
                style = MaterialTheme.typography.bodyMedium,
                color = GreyVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(
                onClick = onShopNow,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Purple700)
            ) {
                Text(
                    text = "Mua sắm ngay",
                    color = Purple700,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}
