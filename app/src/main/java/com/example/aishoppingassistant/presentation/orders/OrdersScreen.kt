package com.example.aishoppingassistant.presentation.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.aishoppingassistant.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.OrderStatus
import com.example.aishoppingassistant.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// ── Local colors ──────────────────────────────────────────────────
private val AccentPurple = Color(0xFF6C5CE7)
private val SuccessGreen = Color(0xFF00B894)
private val ErrorRed = Color(0xFFFF6B6B)
private val WarningOrange = Color(0xFFFDCB6E)
private val InfoBlue = Color(0xFF74B9FF)
private val TextSecondary = Color(0xFF636E72)
private val CardBg = Color(0xFFFFFFFF)
private val BgLight = Color(0xFFF8F9FA)
private val BorderGray = Color(0xFFE8E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    onProductClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onOrderClick: (String) -> Unit = {},
    viewModel: OrderViewModel = hiltViewModel()
) {
    val orders by viewModel.orders.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()

    // Statistics
    val statCounts = remember(orders) {
        mapOf(
            "ALL" to orders.size,
            "PENDING" to orders.count { it.status == OrderStatus.PENDING },
            "CONFIRMED" to orders.count { it.status == OrderStatus.CONFIRMED },
            "SHIPPING" to orders.count { it.status == OrderStatus.SHIPPING },
            "DELIVERED" to orders.count { it.status == OrderStatus.DELIVERED },
            "CANCELLED" to orders.count { it.status == OrderStatus.CANCELLED }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            stringResource(R.string.orders_screen_title),
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            fontSize = 20.sp
                        )
                        Text(
                            stringResource(R.string.orders_screen_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.orders_screen_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BgLight)
        ) {
            // Filter chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.tabs.forEach { tab ->
                        val isSelected = tab == selectedTab
                        val chipColor = when (tab) {
                            "PENDING" -> WarningOrange
                            "CONFIRMED" -> InfoBlue
                            "SHIPPING" -> Color(0xFF7C4DFF)
                            "DELIVERED" -> SuccessGreen
                            "CANCELLED" -> ErrorRed
                            else -> AccentPurple
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            label = {
                                Text(
                                    when (tab) {
                                        "ALL" -> stringResource(R.string.order_status_all)
                                        "PENDING" -> stringResource(R.string.order_status_pending)
                                        "CONFIRMED" -> stringResource(R.string.order_status_confirmed)
                                        "SHIPPING" -> stringResource(R.string.order_status_shipping)
                                        "DELIVERED" -> stringResource(R.string.order_status_delivered)
                                        "CANCELLED" -> stringResource(R.string.order_status_cancelled)
                                        else -> tab
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = White,
                                selectedContainerColor = chipColor,
                                selectedLabelColor = Color.White,
                                labelColor = OnSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = BorderGray,
                                selectedBorderColor = chipColor,
                                enabled = true,
                                selected = isSelected
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }

                // Count badge
                Surface(
                    color = AccentPurple.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        stringResource(R.string.orders_screen_count, statCounts[selectedTab] ?: orders.size),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        color = AccentPurple,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Statistics summary cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(stringResource(R.string.order_status_pending), statCounts["PENDING"] ?: 0, WarningOrange)
                StatBadge(stringResource(R.string.order_status_confirmed), statCounts["CONFIRMED"] ?: 0, InfoBlue)
                StatBadge(stringResource(R.string.order_status_shipping), statCounts["SHIPPING"] ?: 0, Color(0xFF7C4DFF))
                StatBadge(stringResource(R.string.order_status_delivered), statCounts["DELIVERED"] ?: 0, SuccessGreen)
                StatBadge(stringResource(R.string.order_status_cancelled), statCounts["CANCELLED"] ?: 0, ErrorRed)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Orders table
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = OnSurfaceVariant.copy(alpha = 0.35f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                stringResource(R.string.orders_screen_no_orders),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = OnSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.orders_screen_no_orders_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                } else {
                    Column {
                        // Table header + rows wrapped in horizontal scroll
                        val scrollState = rememberScrollState()
                        val colOrder = 100.dp
                        val colCustomer = 140.dp
                        val colDate = 100.dp
                        val colStatus = 100.dp
                        val colTotal = 95.dp
                        val colAction = 56.dp

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(scrollState)
                        ) {
                            Column {
                                // Header
                                Row(
                                    modifier = Modifier
                                        .background(Color(0xFFF8F9FA), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(stringResource(R.string.orders_screen_column_order_id), Modifier.width(colOrder), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                    Text(stringResource(R.string.orders_screen_column_customer), Modifier.width(colCustomer), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                    Text(stringResource(R.string.orders_screen_column_date), Modifier.width(colDate), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                    Text(stringResource(R.string.orders_screen_column_status), Modifier.width(colStatus), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                    Text(stringResource(R.string.orders_screen_column_total), Modifier.width(colTotal), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.End)
                                    Text(stringResource(R.string.orders_screen_column_action), Modifier.width(colAction), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                                }

                                LazyColumn {
                                    items(orders, key = { it.orderId }) { order ->
                                        OrderRow(
                                            order = order,
                                            colOrder = colOrder,
                                            colCustomer = colCustomer,
                                            colDate = colDate,
                                            colStatus = colStatus,
                                            colTotal = colTotal,
                                            colAction = colAction,
                                            onClick = { onOrderClick(order.orderId) },
                                            onCancel = { viewModel.cancelOrder(order) }
                                        )
                                        HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 0.5.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, count: Int, color: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "$count",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = color.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun OrderRow(
    order: Order,
    colOrder: androidx.compose.ui.unit.Dp,
    colCustomer: androidx.compose.ui.unit.Dp,
    colDate: androidx.compose.ui.unit.Dp,
    colStatus: androidx.compose.ui.unit.Dp,
    colTotal: androidx.compose.ui.unit.Dp,
    colAction: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    onCancel: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }
    val customerName = order.shippingAddress.split(",").firstOrNull()?.trim() ?: "Customer"

    Row(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "#${order.orderId.take(8)}",
            Modifier.width(colOrder),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AccentPurple,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            customerName,
            Modifier.width(colCustomer),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            dateFormat.format(Date(order.createdAt)),
            Modifier.width(colDate),
            fontSize = 12.sp,
            color = TextSecondary,
            maxLines = 1
        )
        Box(modifier = Modifier.width(colStatus)) {
            StatusBadge(status = order.status)
        }
        Text(
            "$${String.format("%,.2f", order.totalAmount)}",
            Modifier.width(colTotal),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = AccentPurple,
            textAlign = TextAlign.End,
            maxLines = 1
        )
        Box(modifier = Modifier.width(colAction), contentAlignment = Alignment.Center) {
            IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Outlined.Visibility,
                    contentDescription = stringResource(R.string.orders_screen_view),
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(status: OrderStatus) {
    val (bgColor, textColor, label) = when (status) {
        OrderStatus.PENDING -> Triple(
            WarningOrange.copy(alpha = 0.12f),
            Color(0xFFD4A017),
            stringResource(R.string.order_status_pending)
        )
        OrderStatus.CONFIRMED -> Triple(
            InfoBlue.copy(alpha = 0.12f),
            Color(0xFF2E86DE),
            stringResource(R.string.order_status_confirmed)
        )
        OrderStatus.SHIPPING -> Triple(
            Color(0xFF7C4DFF).copy(alpha = 0.12f),
            Color(0xFF7C4DFF),
            stringResource(R.string.order_status_shipping)
        )
        OrderStatus.DELIVERED -> Triple(
            SuccessGreen.copy(alpha = 0.12f),
            SuccessGreen,
            stringResource(R.string.order_status_delivered)
        )
        OrderStatus.CANCELLED -> Triple(
            ErrorRed.copy(alpha = 0.12f),
            Color(0xFFC62828),
            stringResource(R.string.order_status_cancelled)
        )
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}
