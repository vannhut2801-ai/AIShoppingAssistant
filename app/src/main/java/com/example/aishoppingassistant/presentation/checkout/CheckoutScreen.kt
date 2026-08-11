package com.example.aishoppingassistant.presentation.checkout

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.domain.model.*

// ── Local Colors ──────────────────────────────────────────────
private val PrimaryPurple = Color(0xFF6B21A8)
private val Green = Color(0xFF10B981)
private val RedPrice = Color(0xFFEF4444)
private val DarkText = Color(0xFF111827)
private val SecondaryText = Color(0xFF6B7280)
private val Border = Color(0xFFD1D5DB)
private val Separator = Color(0xFFE5E7EB)
private val CardWhite = Color(0xFFFFFFFF)
private val Background = Color(0xFFF8F9FA)
private val SelectedBg = Color(0xFFF3F4F6)
private val DisabledGray = Color(0xFF9CA3AF)
private val DefaultBadgeBg = Color(0xFFEDE9FE)

// ── Main Screen ───────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onPlaceOrder: (String) -> Unit,
    onEditCart: () -> Unit = {},
    onStartPayment: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems.collectAsState()
    val addresses by viewModel.addresses.collectAsState()
    val selectedAddress by viewModel.selectedAddress.collectAsState()
    val selectedShipping by viewModel.selectedShippingMethod.collectAsState()
    val selectedPayment by viewModel.selectedPaymentMethod.collectAsState()
    val couponCode by viewModel.couponCode.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val couponError by viewModel.couponError.collectAsState()
    val subtotal by viewModel.subtotal.collectAsState()
    val shippingFee by viewModel.shippingFee.collectAsState()
    val discountAmount by viewModel.discountAmount.collectAsState()
    val total by viewModel.total.collectAsState()
    val itemCount by viewModel.itemCount.collectAsState()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsState()
    val orderSuccessId by viewModel.orderSuccessId.collectAsState()
    val orderError by viewModel.orderError.collectAsState()
    val availableCoupons by viewModel.availableCoupons.collectAsState()

    var couponInput by remember { mutableStateOf("") }
    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showOrderSuccessDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(couponError) {
        couponError?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    LaunchedEffect(orderError) {
        orderError?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    LaunchedEffect(orderSuccessId) {
        orderSuccessId?.let {
            showOrderSuccessDialog = true
        }
    }

    val steps = listOf(
        context.getString(R.string.checkout_shipping),
        context.getString(R.string.checkout_payment),
        context.getString(R.string.checkout_review),
        context.getString(R.string.checkout_done)
    )

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        context.getString(R.string.checkout_title),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = DarkText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = context.getString(R.string.common_back),
                            tint = DarkText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
            )
        },
        bottomBar = {
            StickyBottomBar(
                total = total,
                itemCount = itemCount,
                onContinue = {
                    if (selectedPayment == PaymentMethod.COD || selectedPayment == PaymentMethod.CARD) {
                        viewModel.placeOrder()
                    } else {
                        onStartPayment(selectedPayment.name)
                    }
                },
                isProcessing = isPlacingOrder,
                selectedAddress = selectedAddress,
                selectedPaymentMethod = selectedPayment
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
        ) {
            // Section 1: Address
            item(key = "address") {
                AddressSection(
                    addresses = addresses,
                    selectedAddress = selectedAddress,
                    onSelect = { viewModel.selectAddress(it) },
                    onAddNew = { showAddAddressDialog = true }
                )
            }

            // Section 2: Products
            item(key = "products") {
                ProductsSection(cartItems = cartItems, onEditCart = onEditCart)
            }

            // Section 3: Shipping Method
            item(key = "shipping") {
                ShippingSection(
                    selected = selectedShipping,
                    onSelect = { viewModel.selectShippingMethod(it) }
                )
            }

            // Section 4: Discount Code
            item(key = "discount") {
                DiscountCodeSection(
                    couponInput = couponInput,
                    onInputChange = { couponInput = it; viewModel.setCouponCode(it) },
                    appliedCoupon = appliedCoupon,
                    availableCoupons = availableCoupons,
                    onApply = {
                        viewModel.setCouponCode(couponInput)
                        viewModel.applyCoupon()
                        couponInput = ""
                    },
                    onClear = { viewModel.clearCoupon() },
                    onSelectCoupon = { viewModel.selectCoupon(it) }
                )
            }

            // Section 5: Payment Method
            item(key = "payment_method") {
                PaymentMethodSection(
                    selectedMethod = selectedPayment,
                    onSelect = { viewModel.selectPaymentMethod(it) }
                )
            }

            // Section 6: Payment Details (total summary, must be last)
            item(key = "payment_details") {
                PaymentDetailsSection(
                    subtotal = subtotal,
                    itemCount = itemCount,
                    shippingFee = shippingFee,
                    discountAmount = discountAmount,
                    total = total,
                    formatCurrency = viewModel::formatCurrency
                )
            }

            item(key = "spacer") { Spacer(Modifier.height(16.dp)) }
        }
    }

    // Add Address Dialog
    if (showAddAddressDialog) {
        AddAddressDialog(
            onDismiss = { showAddAddressDialog = false },
            onSave = { address ->
                viewModel.addNewAddress(address)
                showAddAddressDialog = false
            }
        )
    }

    // Order Success Dialog
    if (showOrderSuccessDialog) {
        OrderSuccessDialog(
            orderId = orderSuccessId ?: "",
            onDismiss = {
                showOrderSuccessDialog = false
                viewModel.clearOrderResult()
                onPlaceOrder(orderSuccessId ?: "")
            }
        )
    }
}

// ── Section 1: Address ────────────────────────────────────────
@Composable
private fun AddressSection(
    addresses: List<Address>,
    selectedAddress: Address?,
    onSelect: (Address) -> Unit,
    onAddNew: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = context.getString(R.string.checkout_shipping_address),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = DarkText
                    )
                }
                Text(
                    text = "+ ${context.getString(R.string.checkout_add_new)}",
                    color = PrimaryPurple,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onAddNew() }
                )
            }

            Spacer(Modifier.height(12.dp))

            addresses.forEachIndexed { index, addr ->
                val isSelected = addr.id == selectedAddress?.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) SelectedBg else CardWhite)
                        .then(
                            if (isSelected)
                                Modifier.border(1.dp, PrimaryPurple, RoundedCornerShape(8.dp))
                            else Modifier
                        )
                        .clickable { onSelect(addr) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelect(addr) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = PrimaryPurple,
                            unselectedColor = Border
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = addr.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DarkText
                            )
                            if (addr.isDefault) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(DefaultBadgeBg)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = context.getString(R.string.checkout_default_label),
                                        fontSize = 11.sp,
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = addr.phone,
                                fontSize = 13.sp,
                                color = SecondaryText
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${addr.street}, ${addr.district}, ${addr.city}",
                            fontSize = 14.sp,
                            color = SecondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (index < addresses.lastIndex) {
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// ── Section 2: Shipping Method ────────────────────────────────
@Composable
private fun ShippingSection(
    selected: ShippingMethod,
    onSelect: (ShippingMethod) -> Unit
) {
    val context = LocalContext.current
5
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocalShipping,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = context.getString(R.string.checkout_shipping_method),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
            }

            Spacer(Modifier.height(12.dp))

            ShippingMethod.entries.forEachIndexed { index, method ->
                val isSelected = method == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) SelectedBg else CardWhite)
                        .then(
                            if (isSelected)
                                Modifier.border(1.dp, PrimaryPurple, RoundedCornerShape(8.dp))
                            else Modifier
                        )
                        .clickable { onSelect(method) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelect(method) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = PrimaryPurple,
                            unselectedColor = Border
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = when (method) {
                            ShippingMethod.STANDARD -> Icons.Filled.TwoWheeler
                            ShippingMethod.SAME_DAY -> Icons.Filled.AccessTime
                            ShippingMethod.EXPRESS -> Icons.Filled.LocalShipping
                        },
                        contentDescription = null,
                        tint = if (isSelected) PrimaryPurple else DisabledGray,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = method.label,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = DarkText
                        )
                        Text(
                            text = method.duration,
                            fontSize = 13.sp,
                            color = SecondaryText
                        )
                    }
                    Text(
                        text = if (method.fee == 0.0) context.getString(R.string.str_miễn_phí_a3ca98)
                        else formatCurrencyStatic(method.fee),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (method.fee == 0.0) Green else DarkText
                    )
                }
                if (index < ShippingMethod.entries.lastIndex) {
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// ── Section 3: Products ───────────────────────────────────────
@Composable
private fun ProductsSection(cartItems: List<CartItem>, onEditCart: () -> Unit) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${context.getString(R.string.checkout_order_items)} (${cartItems.size})",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = DarkText
                    )
                }
                Text(
                    text = context.getString(R.string.checkout_edit_cart),
                    color = PrimaryPurple,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onEditCart() }
                )
            }

            Spacer(Modifier.height(12.dp))

            cartItems.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DarkText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "x${item.quantity}",
                            fontSize = 14.sp,
                            color = SecondaryText
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = formatCurrencyStatic(item.price),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DarkText
                        )
                    }
                }
                if (index < cartItems.lastIndex) {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

// ── Section 4: Payment Details ────────────────────────────────
@Composable
private fun PaymentDetailsSection(
    subtotal: Double,
    itemCount: Int,
    shippingFee: Double,
    discountAmount: Double,
    total: Double,
    formatCurrency: (Double) -> String
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Receipt,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = context.getString(R.string.checkout_summary_title),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
            }

            Spacer(Modifier.height(12.dp))

            DetailRow(
                label = "${context.getString(R.string.checkout_subtotal)} ($itemCount ${context.getString(R.string.checkout_order_items).lowercase()})",
                value = formatCurrency(subtotal),
                valueColor = DarkText,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(8.dp))

            DetailRow(
                label = context.getString(R.string.checkout_shipping_fee),
                value = if (shippingFee == 0.0) context.getString(R.string.str_miễn_phí_a3ca98)
                else formatCurrency(shippingFee),
                valueColor = if (shippingFee == 0.0) Green else DarkText,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(8.dp))

            DetailRow(
                label = context.getString(R.string.coupon_discount),
                value = if (discountAmount > 0.0) "-${formatCurrency(discountAmount)}" else "-0đ",
                valueColor = if (discountAmount > 0.0) Green else SecondaryText,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Separator, thickness = 1.dp)
            Spacer(Modifier.height(12.dp))

            DetailRow(
                label = context.getString(R.string.checkout_total),
                value = formatCurrency(total),
                valueColor = PrimaryPurple,
                fontSize = 18.sp,
                labelWeight = FontWeight.Bold,
                valueWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    labelWeight: FontWeight = FontWeight.Normal,
    valueWeight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = labelWeight,
            color = SecondaryText
        )
        Text(
            text = value,
            fontSize = fontSize,
            fontWeight = valueWeight,
            color = valueColor
        )
    }
}

// ── Section 5: Discount Code ──────────────────────────────────
@Composable
private fun DiscountCodeSection(
    couponInput: String,
    onInputChange: (String) -> Unit,
    appliedCoupon: AppliedCoupon?,
    availableCoupons: List<Coupon>,
    onApply: () -> Unit,
    onClear: () -> Unit,
    onSelectCoupon: (Coupon) -> Unit
) {
    val context = LocalContext.current
    val enabled = couponInput.isNotBlank()
    var expanded by remember { mutableStateOf(false) }
    val activeCoupons = availableCoupons.filter { it.isActive }
    val displayCoupons = if (expanded) activeCoupons else activeCoupons.take(3)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocalOffer,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = context.getString(R.string.coupon_title),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
            }

            Spacer(Modifier.height(12.dp))

            // Input + Apply button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    placeholder = {
                        Text(
                            context.getString(R.string.coupon_enter_code),
                            fontSize = 14.sp,
                            color = SecondaryText
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Border,
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite
                    ),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                        capitalization = KeyboardCapitalization.Characters
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (enabled) onApply() }
                    )
                )
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = onApply,
                    enabled = enabled,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        disabledContainerColor = Border,
                        disabledContentColor = Color.White
                    )
                ) {
                    Text(
                        text = context.getString(R.string.coupon_apply),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Applied coupon badge
            if (appliedCoupon != null) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Green.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Green,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${appliedCoupon.code} - ${appliedCoupon.description}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Green,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Remove coupon",
                            tint = Green,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Available coupons
            if (activeCoupons.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Separator, thickness = 1.dp)
                Spacer(Modifier.height(12.dp))

                Text(
                    text = context.getString(R.string.coupon_available),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = SecondaryText
                )

                Spacer(Modifier.height(10.dp))

                displayCoupons.forEach { coupon ->
                    val isSelected = appliedCoupon?.code == coupon.code
                    CouponCard(
                        coupon = coupon,
                        isSelected = isSelected,
                        onSelect = { onSelectCoupon(coupon) }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                // See more button
                if (activeCoupons.size > 3) {
                    Text(
                        text = context.getString(R.string.coupon_see_more, activeCoupons.size - 3),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryPurple,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded }
                            .padding(vertical = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CouponCard(
    coupon: Coupon,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val context = LocalContext.current
    val borderColor = if (isSelected) PrimaryPurple else Color(0xFFE9D5FF)
    val bgColor = if (isSelected) Color(0xFFF3E8FF) else Color(0xFFF8F0FF)

    val discountText = when (coupon.discountType) {
        DiscountType.PERCENTAGE -> "${context.getString(R.string.coupon_discount)} ${coupon.discountValue.toInt()}%"
        DiscountType.FIXED -> "${context.getString(R.string.coupon_discount)} ${formatCurrencyStatic(coupon.discountValue)}"
    }

    val minOrderText = if (coupon.minOrderValue > 0.0) {
        "Đơn tối thiểu ${formatCurrencyStatic(coupon.minOrderValue)}"
    } else {
        "Không giới hạn"
    }

    val expiryText = "HSD: ${
        java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(coupon.expiryDate))
    }"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .clickable { onSelect() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ticket icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFEDE9FE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ConfirmationNumber,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = coupon.code,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DarkText
                )
                Text(
                    text = discountText,
                    fontSize = 12.sp,
                    color = SecondaryText
                )
                Text(
                    text = minOrderText,
                    fontSize = 12.sp,
                    color = SecondaryText
                )
                Text(
                    text = expiryText,
                    fontSize = 11.sp,
                    color = SecondaryText.copy(alpha = 0.7f)
                )
            }

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier.height(32.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) Green else PrimaryPurple
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
            ) {
                Text(
                    text = if (isSelected) context.getString(R.string.coupon_selected)
                    else context.getString(R.string.coupon_apply),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

// ── Section 6: Payment Method ─────────────────────────────────
@Composable
private fun PaymentMethodSection(
    selectedMethod: PaymentMethod,
    onSelect: (PaymentMethod) -> Unit
) {
    val context = LocalContext.current

    val paymentOptions = listOf(
        Triple(PaymentMethod.COD, Icons.Filled.Payments, context.getString(R.string.checkout_cod)),
        Triple(PaymentMethod.MOMO, Icons.Filled.AccountBalanceWallet, context.getString(R.string.checkout_momo)),
        Triple(PaymentMethod.ZALOPAY, Icons.Filled.QrCode, context.getString(R.string.checkout_zalopay)),
        Triple(PaymentMethod.CARD, Icons.Filled.CreditCard, context.getString(R.string.checkout_credit_card))
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CreditCard,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = context.getString(R.string.checkout_payment_method),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
            }

            Spacer(Modifier.height(12.dp))

            paymentOptions.forEachIndexed { index, (method, icon, label) ->
                val isSelected = method == selectedMethod
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) SelectedBg else CardWhite)
                        .then(
                            if (isSelected)
                                Modifier.border(1.dp, PrimaryPurple, RoundedCornerShape(8.dp))
                            else Modifier
                        )
                        .clickable { onSelect(method) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelect(method) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = PrimaryPurple,
                            unselectedColor = Border
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) PrimaryPurple else DisabledGray,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = label,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = DarkText
                    )
                }
                if (index < paymentOptions.lastIndex) {
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// ── Sticky Bottom Bar ─────────────────────────────────────────
@Composable
private fun StickyBottomBar(
    total: Double,
    itemCount: Int,
    onContinue: () -> Unit,
    isProcessing: Boolean,
    selectedAddress: Address? = null,
    selectedPaymentMethod: PaymentMethod? = null
) {
    val context = LocalContext.current
    val isButtonEnabled = !isProcessing && itemCount > 0 && selectedAddress != null && selectedPaymentMethod != null

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = CardWhite
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = context.getString(R.string.checkout_total_payment),
                    fontSize = 12.sp,
                    color = SecondaryText
                )
                Text(
                    text = formatCurrencyStatic(total),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = RedPrice
                )
            }

            Button(
                onClick = onContinue,
                enabled = isButtonEnabled,
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 140.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple,
                    disabledContainerColor = Border
                )
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = context.getString(R.string.checkout_continue),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ── Add Address Dialog ────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAddressDialog(
    onDismiss: () -> Unit,
    onSave: (Address) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = context.getString(R.string.checkout_add_address_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DarkText
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(context.getString(R.string.checkout_full_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Border
                    )
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(context.getString(R.string.checkout_phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Border
                    )
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text(context.getString(R.string.checkout_address)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = Border
                    )
                )

                Spacer(Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text(context.getString(R.string.checkout_district)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = Border
                        )
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text(context.getString(R.string.checkout_city)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = Border
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isDefault,
                        onCheckedChange = { isDefault = it },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryPurple)
                    )
                    Text(
                        text = context.getString(R.string.checkout_set_default),
                        fontSize = 14.sp,
                        color = DarkText
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = context.getString(R.string.checkout_cancel),
                            color = SecondaryText,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.isNotBlank() && street.isNotBlank()) {
                                onSave(
                                    Address(
                                        id = "addr_${System.currentTimeMillis()}",
                                        name = name,
                                        phone = phone,
                                        street = street,
                                        district = district,
                                        city = city,
                                        isDefault = isDefault
                                    )
                                )
                            }
                        },
                        enabled = name.isNotBlank() && phone.isNotBlank() && street.isNotBlank(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text(
                            text = context.getString(R.string.checkout_save),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ── Order Success Dialog ──────────────────────────────────────
@Composable
private fun OrderSuccessDialog(
    orderId: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Green,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = context.getString(R.string.checkout_order_success),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = DarkText
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = context.getString(R.string.checkout_order_success_msg),
                    fontSize = 14.sp,
                    color = SecondaryText,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Mã đơn hàng: $orderId",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text(
                        text = "OK",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ── Static Format Currency (for composables) ──────────────────
private fun formatCurrencyStatic(amount: Double): String {
    val fmt = java.text.DecimalFormat("#,###")
    return "${fmt.format(amount).replace(',', '.')}đ"
}
