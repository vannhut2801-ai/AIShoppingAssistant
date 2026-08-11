package com.example.aishoppingassistant.presentation.checkout

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aishoppingassistant.ui.theme.Purple700
import java.util.UUID

@Composable
fun PaymentProcessingScreen(
    totalAmount: Long,
    viewModel: PaymentViewModel = hiltViewModel(),
    onPaymentComplete: (paymentMethod: String, orderId: String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var orderId by remember { mutableStateOf("ORD-" + UUID.randomUUID().toString().take(8).uppercase()) }
    var selectedMethod by remember { mutableStateOf<String?>(null) }

    // Đã thanh toán thành công (COD hoặc WebView hoàn tất) -> báo lên MainActivity
    if (uiState is PaymentViewModel.PaymentUiState.Success) {
        LaunchedEffect(Unit) {
            onPaymentComplete(selectedMethod ?: "COD", orderId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.Black
                )
            }
            Text(
                text = "Thanh toán",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatVnd(totalAmount),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Purple700
            )
        }

        when (val state = uiState) {
            is PaymentViewModel.PaymentUiState.Idle -> {
                PaymentMethodSelector(
                    totalAmount = totalAmount,
                    selectedMethod = selectedMethod,
                    onSelect = { method ->
                        selectedMethod = method
                        viewModel.startPayment(method, totalAmount, orderId)
                    }
                )
            }

            is PaymentViewModel.PaymentUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Purple700)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Đang tạo thanh toán...",
                            fontSize = 15.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            is PaymentViewModel.PaymentUiState.WebView -> {
                PaymentWebView(
                    url = state.url,
                    completionMarker = state.completionMarker,
                    onFinished = { viewModel.onWebViewFinished() }
                )
            }

            is PaymentViewModel.PaymentUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Không thể tạo thanh toán",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = state.message,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                viewModel.reset()
                                selectedMethod?.let { viewModel.startPayment(it, totalAmount, orderId) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Purple700)
                        ) {
                            Text("Thử lại")
                        }
                    }
                }
            }

            is PaymentViewModel.PaymentUiState.Success -> {
                // đã xử lý phía trên
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Purple700)
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodSelector(
    totalAmount: Long,
    selectedMethod: String?,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Chọn phương thức thanh toán",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = "Tổng thanh toán: ${formatVnd(totalAmount)}",
            fontSize = 14.sp,
            color = Color.Gray
        )

        PaymentOptionCard(
            icon = Icons.Filled.LocalShipping,
            title = "Thanh toán khi nhận hàng (COD)",
            subtitle = "Trả tiền mặt khi nhận hàng",
            method = "COD",
            selected = selectedMethod == "COD",
            onClick = onSelect
        )
        PaymentOptionCard(
            icon = Icons.Filled.Payments,
            title = "MoMo",
            subtitle = "Ví MoMo - Quét mã / thanh toán nhanh",
            method = "MoMo",
            selected = selectedMethod == "MoMo",
            onClick = onSelect
        )
        PaymentOptionCard(
            icon = Icons.Filled.QrCode,
            title = "ZaloPay",
            subtitle = "Ví ZaloPay - Thanh toán qua cổng ZaloPay",
            method = "ZaloPay",
            selected = selectedMethod == "ZaloPay",
            onClick = onSelect
        )
    }
}

@Composable
private fun PaymentOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    method: String,
    selected: Boolean,
    onClick: (String) -> Unit
) {
    val cardBg = if (selected) Color(0xFFF3E8FF) else Color.White
    val cardBorder = if (selected) Color(0xFF6B21A8) else Color(0xFFE0E0E0)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(method) }
            .border(1.dp, cardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Purple700,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.Circle,
                contentDescription = null,
                tint = if (selected) Color(0xFF6B21A8) else Color(0xFFE0E0E0),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PaymentWebView(
    url: String,
    completionMarker: String,
    onFinished: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            val target = request.url.toString()
                            if (target.contains(completionMarker, ignoreCase = true) ||
                                target.contains("resultCode=0", ignoreCase = true)
                            ) {
                                onFinished()
                                return true
                            }
                            return super.shouldOverrideUrlLoading(view, request)
                        }

                        override fun onPageStarted(
                            view: WebView,
                            url: String?,
                            favicon: android.graphics.Bitmap?
                        ) {
                            super.onPageStarted(view, url, favicon)
                            val target = url.orEmpty()
                            if (target.contains(completionMarker, ignoreCase = true) ||
                                target.contains("resultCode=0", ignoreCase = true)
                            ) {
                                onFinished()
                            }
                        }
                    }
                    loadUrl(url)
                }
            }
        )
        Button(
            onClick = onFinished,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple700)
        ) {
            Text("Tôi đã thanh toán xong")
        }
    }
}

private fun formatVnd(amount: Long): String {
    return "%,d ₫".format(java.util.Locale.US, amount).replace(",", ".")
}

