package com.example.aishoppingassistant.presentation.coupon

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.domain.model.Coupon
import com.example.aishoppingassistant.domain.model.DiscountType
import com.example.aishoppingassistant.domain.model.UserCoupon
import com.example.aishoppingassistant.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponScreen(
    userId: String,
    onBack: () -> Unit
) {
    val viewModel: CouponUserViewModel = hiltViewModel()
    val availableCoupons by viewModel.availableCoupons.collectAsState()
    val userCoupons by viewModel.userCoupons.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()

    LaunchedEffect(userId) {
        viewModel.loadCoupons(userId)
    }

    LaunchedEffect(message) {
        message?.let {
            kotlinx.coroutines.delay(2000)
            viewModel.clearMessage()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.coupon_available),
        stringResource(R.string.coupon_saved)
    )
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.coupon_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Purple700, titleContentColor = White)
            )
        },
        snackbarHost = {
            if (message != null) {
                Snackbar(modifier = Modifier.padding(16.dp)) {
                    Text(message!!)
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Purple700,
                contentColor = White
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Purple700)
                }
            } else {
                when (selectedTab) {
                    0 -> AvailableCouponsTab(
                        coupons = availableCoupons,
                        userCoupons = userCoupons,
                        dateFormat = dateFormat,
                        onClaim = { viewModel.claimCoupon(userId, it) }
                    )
                    1 -> SavedCouponsTab(
                        coupons = availableCoupons,
                        userCoupons = userCoupons,
                        dateFormat = dateFormat
                    )
                }
            }
        }
    }
}

@Composable
private fun AvailableCouponsTab(
    coupons: List<Coupon>,
    userCoupons: List<UserCoupon>,
    dateFormat: SimpleDateFormat,
    onClaim: (String) -> Unit
) {
    val claimedIds = remember(userCoupons) { userCoupons.map { it.couponId }.toSet() }

    if (coupons.isEmpty()) {
        EmptyState(stringResource(R.string.coupon_no_coupons))
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(coupons) { coupon ->
                CouponCard(
                    coupon = coupon,
                    dateFormat = dateFormat,
                    isClaimed = coupon.id in claimedIds,
                    onAction = { onClaim(coupon.id) }
                )
            }
        }
    }
}

@Composable
private fun SavedCouponsTab(
    coupons: List<Coupon>,
    userCoupons: List<UserCoupon>,
    dateFormat: SimpleDateFormat
) {
    if (userCoupons.isEmpty()) {
        EmptyState(stringResource(R.string.coupon_no_coupons))
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(userCoupons) { uc ->
                val coupon = coupons.find { it.id == uc.couponId }
                val now = System.currentTimeMillis()
                val status: String
                val statusColor: Color
                when {
                    uc.isUsed -> { status = "Đã dùng"; statusColor = OnSurfaceVariant }
                    coupon != null && coupon.expiryDate < now -> { status = stringResource(R.string.coupon_expired); statusColor = Error }
                    else -> { status = "Còn hạn"; statusColor = Success }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceGray),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
                                .background(Purple700.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.ConfirmationNumber, null, tint = Purple700, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(uc.couponCode, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            coupon?.let {
                                Text(it.description, color = OnSurfaceVariant, fontSize = 12.sp)
                                Text(
                                    "HSD: ${dateFormat.format(Date(it.expiryDate))}",
                                    fontSize = 11.sp, color = OnSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                status,
                                Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouponCard(
    coupon: Coupon,
    dateFormat: SimpleDateFormat,
    isClaimed: Boolean,
    onAction: () -> Unit
) {
    val gradientColors = when (coupon.discountType) {
        DiscountType.PERCENTAGE -> listOf(Purple700, Purple200)
        DiscountType.FIXED -> listOf(Info, MintGreen)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Discount banner
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(gradientColors))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = when (coupon.discountType) {
                                DiscountType.PERCENTAGE -> "${coupon.discountValue.toInt()}% OFF"
                                DiscountType.FIXED -> "${coupon.discountValue.toInt()} ₫"
                            },
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(coupon.code, fontSize = 13.sp, color = White.copy(alpha = 0.9f), fontWeight = FontWeight.Medium)
                    }
                    Icon(
                        Icons.Filled.CardGiftcard,
                        null,
                        tint = White.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(coupon.description, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, null, modifier = Modifier.size(14.dp), tint = OnSurfaceVariant)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (coupon.expiryDate > 0) "HSD: ${dateFormat.format(Date(coupon.expiryDate))}" else "Không thời hạn",
                            fontSize = 12.sp, color = OnSurfaceVariant
                        )
                    }
                    if (coupon.minOrderValue > 0) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            stringResource(R.string.coupon_min_order, coupon.minOrderValue.toInt()),
                            fontSize = 11.sp, color = OnSurfaceVariant
                        )
                    }
                }

                val isExpired = coupon.expiryDate < System.currentTimeMillis()
                val isOutOfStock = coupon.usedCount >= coupon.usageLimit

                Button(
                    onClick = onAction,
                    enabled = !isClaimed && !isExpired && !isOutOfStock,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isClaimed) Success else Purple700,
                        disabledContainerColor = SurfaceGray,
                        disabledContentColor = OnSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        if (isClaimed) Icons.Filled.Check else Icons.Filled.Add,
                        null, modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        when {
                            isClaimed -> stringResource(R.string.coupon_claimed)
                            isExpired -> stringResource(R.string.coupon_expired)
                            isOutOfStock -> "Hết lượt"
                            else -> stringResource(R.string.coupon_claim)
                        },
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.ConfirmationNumber,
                null,
                tint = OnSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(message, color = OnSurfaceVariant, fontSize = 15.sp, textAlign = TextAlign.Center)
        }
    }
}
