package com.example.aishoppingassistant.presentation.orders

import com.example.aishoppingassistant.R
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.OrderStatus
import com.example.aishoppingassistant.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String,
    onBackClick: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel()
) {
    val order by viewModel.order.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }

    // Review state
    val reviewRating by viewModel.reviewRating.collectAsState()
    val reviewComment by viewModel.reviewComment.collectAsState()
    val isSubmittingReview by viewModel.isSubmittingReview.collectAsState()
    val hasReviewed by viewModel.hasReviewed.collectAsState()
    var showReviewSuccess by remember { mutableStateOf(false) }

    // Image picker state
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            selectedImages = (selectedImages + uris).take(3)
        }
    }

    LaunchedEffect(orderId) {
        viewModel.loadOrder(orderId)
    }

    LaunchedEffect(Unit) {
        viewModel.cancelResult.collect { result ->
            when (result) {
                is OrderDetailViewModel.CancelResult.Success -> { }
                is OrderDetailViewModel.CancelResult.Error -> { }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.reviewResult.collect { result ->
            when (result) {
                is OrderDetailViewModel.ReviewResult.Success -> {
                    showReviewSuccess = true
                }
                is OrderDetailViewModel.ReviewResult.Error -> { }
            }
        }
    }

    // Cancel confirmation dialog
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.order_detail_cancel_confirm_title)) },
            text = { Text(stringResource(R.string.order_detail_cancel_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        viewModel.cancelOrder()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) { Text(stringResource(R.string.order_detail_cancel_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text(stringResource(R.string.order_detail_keep)) }
            }
        )
    }

    // Review success dialog
    if (showReviewSuccess) {
        AlertDialog(
            onDismissRequest = { showReviewSuccess = false },
            title = { Text(stringResource(R.string.order_detail_review_thanks_title)) },
            text = { Text(stringResource(R.string.order_detail_review_recorded)) },
            confirmButton = {
                TextButton(
                    onClick = { showReviewSuccess = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Purple700)
                ) { Text("OK") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.order_detail_title),
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        if (isLoading && order == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Purple700)
            }
        } else {
            order?.let { currentOrder ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    // Status banner
                    item {
                        StatusBanner(currentOrder.status)
                    }

                    // Tracking steps (only for non-cancelled orders)
                    if (currentOrder.status != OrderStatus.CANCELLED) {
                        item {
                            TrackingStepper(currentOrder.status)
                        }
                    }

                    // Order info card
                    item {
                        OrderInfoCard(currentOrder)
                    }

                    // Products list
                    item {
                        Text(
                            stringResource(R.string.str_sản_phẩm_đã_đặt_e8328c),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                    }

                    items(currentOrder.items) { item ->
                        OrderItemRow(item)
                    }

                    // Price summary
                    item {
                        PriceSummaryCard(currentOrder)
                    }

                    // Review section for delivered orders
                    if (currentOrder.status == OrderStatus.DELIVERED && !hasReviewed) {
                        item {
                            ReviewSection(
                                rating = reviewRating,
                                comment = reviewComment,
                                isSubmitting = isSubmittingReview,
                                selectedImages = selectedImages,
                                onRatingChange = { viewModel.updateRating(it) },
                                onCommentChange = { viewModel.updateComment(it) },
                                onAddImage = { imagePickerLauncher.launch("image/*") },
                                onRemoveImage = { index -> selectedImages = selectedImages.toMutableList().also { it.removeAt(index) } },
                                onSubmit = { viewModel.submitReview(selectedImages) }
                            )
                        }
                    }

                    // Cancel button for PENDING orders
                    if (currentOrder.status == OrderStatus.PENDING) {
                        item {
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(Color.Red)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                            ) {
                                Icon(Icons.Outlined.Cancel, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.order_detail_cancel_order))
                            }
                        }
                    }

                    // Need help
                    item {
                        NeedHelpCard()
                    }
                }
            }
        }
    }
}

// ─── STATUS BANNER ──────────────────────────────────────────────

@Composable
private fun StatusBanner(status: OrderStatus) {
    val (bgColor, textColor, icon, title) = when (status) {
        OrderStatus.PENDING -> listOf(
            Color(0xFFFFF3E0), Color(0xFFE65100),
            Icons.Outlined.Pending, stringResource(R.string.str_đơn_hàng_đang_chờ_98eab9)
        )
        OrderStatus.CONFIRMED -> listOf(
            Color(0xFFE3F2FD), Color(0xFF1565C0),
            Icons.Outlined.CheckCircle, stringResource(R.string.str_đơn_hàng_đã_được_90a825)
        )
        OrderStatus.SHIPPING -> listOf(
            Color(0xFFE8F5E9), Color(0xFF2E7D32),
            Icons.Outlined.LocalShipping, stringResource(R.string.str_đơn_hàng_đang_được_58bdb9)
        )
        OrderStatus.DELIVERED -> listOf(
            Color(0xFFE8F5E9), Color(0xFF1B5E20),
            Icons.Outlined.TaskAlt, stringResource(R.string.str_đơn_hàng_đã_giao_48c173)
        )
        OrderStatus.CANCELLED -> listOf(
            Color(0xFFFFEBEE), Color(0xFFC62828),
            Icons.Outlined.Cancel, stringResource(R.string.str_đơn_hàng_đã_bị_d13626)
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = (bgColor as Color?)!!),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = (icon as ImageVector?)!!,
                contentDescription = null,
                tint = (textColor as Color?)!!,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = (title as String?)!!,
                color = textColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}

// ─── TRACKING STEPPER ───────────────────────────────────────────

@Composable
private fun TrackingStepper(currentStatus: OrderStatus) {
    val steps = listOf(
        OrderStatus.PENDING to stringResource(R.string.str_chờ_xác_nhận_c30a49),
        OrderStatus.CONFIRMED to stringResource(R.string.str_đã_xác_nhận_c05443),
        OrderStatus.SHIPPING to stringResource(R.string.orders_shipping),
        OrderStatus.DELIVERED to stringResource(R.string.orders_delivered)
    )

    val currentIndex = steps.indexOfFirst { it.first == currentStatus }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            steps.forEachIndexed { index, (status, label) ->
                val isCompleted = index <= currentIndex && currentStatus != OrderStatus.CANCELLED
                val isCurrent = index == currentIndex

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    isCurrent -> Purple700
                                    isCompleted -> Color(0xFF4CAF50)
                                    else -> Color(0xFFE0E0E0)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted && !isCurrent) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else if (isCurrent) {
                            Text(
                                "${index + 1}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                "${index + 1}",
                                color = Color(0xFF9E9E9E),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        label,
                        fontSize = 11.sp,
                        color = if (isCompleted) OnSurface else OnSurfaceVariant,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

// ─── ORDER INFO CARD ─────────────────────────────────────────────

@Composable
private fun OrderInfoCard(order: Order) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.str_thông_tin_đơn_hàng_93a5ec),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = OnSurface
            )

            InfoRowWithIcon(Icons.Outlined.Tag, stringResource(R.string.str_mã_đơn_e51707), "#${order.orderId.take(8).uppercase()}")

            HorizontalDivider(color = OnSurfaceVariant.copy(alpha = 0.1f))

            InfoRowWithIcon(Icons.Outlined.CalendarMonth, stringResource(R.string.str_ngày_đặt_b52e0f), dateFormat.format(Date(order.createdAt)))

            HorizontalDivider(color = OnSurfaceVariant.copy(alpha = 0.1f))

            InfoRowWithIcon(Icons.Outlined.Payments, stringResource(R.string.checkout_payment), order.paymentMethod)

            HorizontalDivider(color = OnSurfaceVariant.copy(alpha = 0.1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.checkout_shipping_address),
                        color = OnSurfaceVariant,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        order.shippingAddress,
                        color = OnSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRowWithIcon(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = OnSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = OnSurfaceVariant, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = OnSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

// ─── ORDER ITEM ROW ──────────────────────────────────────────────

@Composable
private fun OrderItemRow(item: com.example.aishoppingassistant.domain.model.OrderItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product image placeholder
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Purple50),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = Purple700,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.productName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OnSurface,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.category_products_price_format).format(item.price),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Purple700,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "  ×${item.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }

            Text(stringResource(R.string.category_products_price_format).format(item.price * item.quantity),
                style = MaterialTheme.typography.titleMedium,
                color = OnSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── PRICE SUMMARY CARD ──────────────────────────────────────────

@Composable
private fun PriceSummaryCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.str_tổng_thanh_toán_afe882),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = OnSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            PriceRow(stringResource(R.string.checkout_subtotal), stringResource(R.string.category_products_price_format).format(order.totalAmount))
            PriceRow(stringResource(R.string.checkout_shipping_fee), "Miễn phí")
            PriceRow(stringResource(R.string.cart_discount), "0đ")

            HorizontalDivider(
                color = OnSurfaceVariant.copy(alpha = 0.15f),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.str_thành_tiền_d1842d),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = OnSurface
                )
                Text(stringResource(R.string.category_products_price_format).format(order.totalAmount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Purple700
                )
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = OnSurfaceVariant, fontSize = 14.sp)
        Text(value, color = OnSurface, fontSize = 14.sp)
    }
}

// ─── REVIEW SECTION ──────────────────────────────────────────────

@Composable
private fun ReviewSection(
    rating: Float,
    comment: String,
    isSubmitting: Boolean,
    selectedImages: List<Uri>,
    onRatingChange: (Float) -> Unit,
    onCommentChange: (String) -> Unit,
    onAddImage: () -> Unit,
    onRemoveImage: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.str_đánh_giá_đơn_hàng_c06a87),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = OnSurface
            )

            Text(
                stringResource(R.string.str_bạn_cảm_thấy_sản_654ce6),
                fontSize = 13.sp,
                color = OnSurfaceVariant
            )

            // Star rating
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                for (i in 1..5) {
                    Icon(
                        imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = "$i sao",
                        tint = if (i <= rating) Color(0xFFFFB300) else Color(0xFFBDBDBD),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable(enabled = !isSubmitting) { onRatingChange(i.toFloat()) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            // Comment field
            OutlinedTextField(
                value = comment,
                onValueChange = onCommentChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.order_detail_review_placeholder), fontSize = 14.sp) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple700,
                    unfocusedBorderColor = OnSurfaceVariant.copy(alpha = 0.2f)
                ),
                maxLines = 4,
                enabled = !isSubmitting
            )

            // Image picker section
            Text(
                "Thêm ảnh (tối đa 3)",
                fontSize = 13.sp,
                color = OnSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thumbnail previews
                selectedImages.forEachIndexed { index, uri ->
                    Box(
                        modifier = Modifier.size(72.dp)
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Ảnh ${index + 1}",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, OnSurfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        // Remove button
                        IconButton(
                            onClick = { onRemoveImage(index) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .offset(x = 4.dp, y = (-4).dp)
                                .background(Color.White, RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Xóa ảnh",
                                tint = Color(0xFF616161),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Add image button
                if (selectedImages.size < 3) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Purple700.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable(enabled = !isSubmitting) { onAddImage() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Thêm ảnh",
                            tint = Purple700.copy(alpha = 0.6f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Submit button
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = rating > 0f && !isSubmitting,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple700)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    if (isSubmitting) stringResource(R.string.str_đang_gửi_4b075d) else stringResource(R.string.review_submit),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ─── NEED HELP CARD ──────────────────────────────────────────────

@Composable
private fun NeedHelpCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Purple50.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = Purple700,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        stringResource(R.string.str_cần_hỗ_trợ_16d6a5),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = OnSurface
                    )
                    Text(
                        stringResource(R.string.str_liên_hệ_với_chúng_7b5698),
                        fontSize = 12.sp,
                        color = OnSurfaceVariant
                    )
                }
            }
            TextButton(onClick = { /* TODO: open support */ }) {
                Text(stringResource(R.string.order_detail_help), color = Purple700, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


