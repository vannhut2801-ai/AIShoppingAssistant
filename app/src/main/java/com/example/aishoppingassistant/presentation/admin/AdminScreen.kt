package com.example.aishoppingassistant.presentation.admin

import android.graphics.Paint
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.*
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
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.aishoppingassistant.R
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.aishoppingassistant.ui.theme.OnSurface
import com.example.aishoppingassistant.ui.theme.OnSurfaceVariant
import com.example.aishoppingassistant.ui.theme.Purple700
import com.example.aishoppingassistant.ui.theme.White
import com.google.firebase.auth.FirebaseAuth
import com.example.aishoppingassistant.presentation.chat.ChatViewModel
import kotlin.math.min
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.res.stringResource

// ── Colors ─────────────────────────────────────────────────────────
private val SidebarBg = Color(0xFF0A0E27)
private val SidebarActive = Color(0xFF6C5CE7)
private val SidebarHover = Color(0xFF1A1F3A)
private val AccentPurple = Color(0xFF6C5CE7)
private val AccentPurpleLight = Color(0xFFA29BFE)
private val AccentPurpleSurface = Color(0xFFF0EEFF)
private val SuccessGreen = Color(0xFF00B894)
private val ErrorRed = Color(0xFFFF6B6B)
private val WarningOrange = Color(0xFFFDCB6E)
private val InfoBlue = Color(0xFF74B9FF)
private val TextSecondary = Color(0xFF636E72)
private val CardBg = Color(0xFFFFFFFF)
private val BgLight = Color(0xFFF8F9FA)

// ── Data classes ───────────────────────────────────────────────────
private data class StatCardData(
    val title: String,
    val value: String,
    val change: String,
    val isPositive: Boolean,
    val icon: ImageVector,
    val iconColor: Color
)

private data class SidebarItem(
    val id: String,
    val labelResId: Int,
    val icon: ImageVector
)

// ── Sidebar items ──────────────────────────────────────────────────
private val sidebarItems = listOf(
    SidebarItem("dashboard", R.string.admin_dashboard_title, Icons.Outlined.Dashboard),
    SidebarItem("orders", R.string.admin_orders, Icons.Outlined.ShoppingCart),
    SidebarItem("products", R.string.admin_products, Icons.Outlined.Inventory2),
    SidebarItem("categories", R.string.admin_categories_title, Icons.Outlined.Category),
    SidebarItem("customers", R.string.admin_customers, Icons.Outlined.People),
    SidebarItem("coupons", R.string.admin_coupons, Icons.Outlined.LocalOffer),
    SidebarItem("flash_sale", R.string.admin_flash_sale, Icons.Outlined.Bolt),
    SidebarItem("promo", R.string.admin_promo, Icons.Outlined.Campaign),
    SidebarItem("reviews", R.string.admin_reviews, Icons.Outlined.Star),
    SidebarItem("analytics", R.string.admin_analytics, Icons.Outlined.Analytics),
    SidebarItem("messages", R.string.admin_messages_title, Icons.Outlined.Email),
    SidebarItem("settings", R.string.admin_settings, Icons.Outlined.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onChatWithUser: (String) -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onSignOut: () -> Unit = {},
    viewModel: AdminViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf("dashboard") }
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val reviews by viewModel.reviews.collectAsState()
    val users by viewModel.users.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(260.dp),
                drawerContainerColor = SidebarBg,
                drawerContentColor = Color.White
            ) {
                AdminDrawerContent(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize().background(BgLight)) {
            AdminHeader(
                viewModel = viewModel,
                onMenuClick = { scope.launch { drawerState.open() } },
                onNavigateToEditProfile = onNavigateToEditProfile,
                onNavigateToProfile = onNavigateToProfile,
                onSignOut = onSignOut
            )
            when (selectedTab) {
                "dashboard" -> DashboardContent(products = products, orders = orders, users = users, viewModel = viewModel)
                "products" -> ProductsContent(viewModel = viewModel)
                "orders" -> OrdersContent(orders = orders, viewModel = viewModel)
                "categories" -> CategoriesContent(viewModel = viewModel)
                "customers" -> CustomersContent(viewModel = viewModel)
                "coupons" -> CouponsContent()
                "flash_sale" -> FlashSaleContent(viewModel = viewModel, products = products)
                "promo" -> PromoContent(viewModel = viewModel)
                "reviews" -> ReviewsContent(reviews = reviews, viewModel = viewModel)
                "analytics" -> AnalyticsContent(viewModel = viewModel)
                "messages" -> MessagesContent(onChatWithUser = onChatWithUser)
                "settings" -> SettingsContent(viewModel = viewModel)
                else -> PlaceholderContent(selectedTab)
            }
        }
    }
}

// ── Drawer Content ─────────────────────────────────────────────────
@Composable
private fun AdminDrawerContent(selectedTab: String, onTabSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(SidebarBg)
    ) {
        // Logo + scrollable nav area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp)
        ) {
            // Logo
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.ShoppingBag,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    stringResource(R.string.admin_logo_brand),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    stringResource(R.string.admin_logo_assistant),
                    color = AccentPurpleLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Nav items - all same height
            sidebarItems.forEach { item ->
                val isActive = selectedTab == item.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isActive) SidebarActive else Color.Transparent)
                        .clickable { onTabSelected(item.id) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        tint = if (isActive) Color.White else Color(0xFF8E93A8),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        stringResource(item.labelResId),
                        color = if (isActive) Color.White else Color(0xFF8E93A8),
                        fontSize = 14.sp,
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AI Assistant Widget
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F3A)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(AccentPurpleLight.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.SmartToy,
                                contentDescription = null,
                                tint = InfoBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.admin_ai_assistant), color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.admin_ask_ai_desc),
                        color = Color(0xFF8E93A8),
                        fontSize = 11.sp,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { },
                        modifier = Modifier.fillMaxWidth().height(32.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(stringResource(R.string.admin_btn_ask_ai), fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // User profile - fixed at bottom
        Surface(color = Color(0xFF0D1230)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.admin_profile_admin), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("admin@shop.com", color = Color(0xFF8E93A8), fontSize = 11.sp)
                }
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF8E93A8))
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// HEADER
// ═══════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminHeader(
    viewModel: AdminViewModel,
    onMenuClick: () -> Unit,
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val unreadCount by viewModel.unreadCount.collectAsState()
    val notificationList by viewModel.notificationList.collectAsState()
    val adminUser by viewModel.currentAdminUser.collectAsState()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hamburger menu button
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Filled.Menu, null, tint = Color(0xFF333333))
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Title
            Text(
                text = stringResource(R.string.admin_dashboard_title),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF333333),
                modifier = Modifier.weight(1f)
            )

            // ── Notification Bell ────────────────────────
            var showNotifDropdown by remember { mutableStateOf(false) }
            Box {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(containerColor = ErrorRed) {
                                Text(
                                    text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                ) {
                    IconButton(onClick = { showNotifDropdown = true }) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = stringResource(R.string.admin_notifications_title),
                            tint = Color(0xFF555555)
                        )
                    }
                }

                // Notification Dropdown
                DropdownMenu(
                    expanded = showNotifDropdown,
                    onDismissRequest = { showNotifDropdown = false },
                    modifier = Modifier.width(320.dp)
                ) {
                    Text(
                        text = stringResource(R.string.admin_notifications_title),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF333333)
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE0E0E0))

                    if (notificationList.isEmpty()) {
                        Text(
                            text = stringResource(R.string.admin_header_no_notif),
                            modifier = Modifier.padding(16.dp),
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    } else {
                        val recentFive = notificationList.take(5)
                        recentFive.forEach { notif ->
                            NotificationItem(
                                notification = notif,
                                onMarkRead = { viewModel.markNotificationAsRead(notif.id) }
                            )
                            if (notif != recentFive.last()) {
                                HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF0F0F0))
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE0E0E0))
                    TextButton(
                        onClick = {
                            showNotifDropdown = false
                            onMenuClick() // will close and re-open via tab switch
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.admin_header_view_all_notif),
                            color = AccentPurple,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // ── Avatar + Admin Dropdown ──────────────────
            var showAvatarDropdown by remember { mutableStateOf(false) }
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showAvatarDropdown = true }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatarUrl = adminUser?.avatarUrl.orEmpty()
                    if (avatarUrl.isNotEmpty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        val initial = adminUser?.name?.firstOrNull()?.uppercase() ?: "A"
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AccentPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                initial,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            adminUser?.name ?: stringResource(R.string.admin_user_admin),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFF333333)
                        )
                        Text(
                            stringResource(R.string.admin_role_super_admin),
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Avatar Dropdown Menu
                DropdownMenu(
                    expanded = showAvatarDropdown,
                    onDismissRequest = { showAvatarDropdown = false },
                    modifier = Modifier.width(220.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.admin_header_profile)) },
                        onClick = {
                            showAvatarDropdown = false
                            onNavigateToProfile()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Person,
                                null,
                                tint = Color(0xFF555555),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.admin_header_edit_info)) },
                        onClick = {
                            showAvatarDropdown = false
                            onNavigateToEditProfile()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Edit,
                                null,
                                tint = Color(0xFF555555),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE0E0E0))
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit_profile_change_password)) },
                        onClick = {
                            showAvatarDropdown = false
                            viewModel.sendAdminPasswordReset()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Lock,
                                null,
                                tint = Color(0xFF555555),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE0E0E0))
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(R.string.admin_header_sign_out),
                                color = ErrorRed
                            )
                        },
                        onClick = {
                            showAvatarDropdown = false
                            onSignOut()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.ExitToApp,
                                null,
                                tint = ErrorRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

// ── Notification Item (inside dropdown) ───────────────────────────
@Composable
private fun NotificationItem(
    notification: com.example.aishoppingassistant.domain.model.AppNotification,
    onMarkRead: () -> Unit
) {
    val ctx = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (!notification.isRead) AccentPurpleSurface else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon based on type
        val notifIcon = when (notification.type) {
            "order" -> Icons.Outlined.ShoppingCart
            "review" -> Icons.Outlined.Star
            "message" -> Icons.Outlined.Email
            else -> Icons.Outlined.Notifications
        }
        Icon(
            notifIcon,
            null,
            tint = if (notification.isRead) TextSecondary else AccentPurple,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                notification.title,
                fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color(0xFF333333),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                notification.message,
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                relativeTime(ctx, notification.createdAt),
                fontSize = 10.sp,
                color = TextSecondary
            )
        }
        if (!notification.isRead) {
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onMarkRead,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    Icons.Outlined.Done,
                    contentDescription = stringResource(R.string.admin_header_mark_read),
                    tint = AccentPurple,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// ── Relative Time Helper ──────────────────────────────────────────
private fun relativeTime(context: android.content.Context, timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60_000 -> context.getString(R.string.admin_str_just_now)
        diff < 3_600_000 -> context.getString(R.string.admin_str_minutes_ago, (diff / 60_000).toInt())
        diff < 86_400_000 -> context.getString(R.string.admin_str_hours_ago, (diff / 3_600_000).toInt())
        diff < 604_800_000 -> context.getString(R.string.admin_str_days_ago, (diff / 86_400_000).toInt())
        else -> context.getString(R.string.admin_str_weeks_ago, (diff / 604_800_000).toInt())
    }
}

// ── VND Formatting Helper ──────────────────────────────────────────
private fun formatVnd(amount: Double): String {
    var n = amount.toLong()
    if (n == 0L) return "0đ"
    val parts = mutableListOf<String>()
    while (n > 0) {
        parts.add((n % 1000).toString())
        n /= 1000
    }
    parts.reverse()
    for (i in 1 until parts.size) {
        parts[i] = parts[i].padStart(3, '0')
    }
    return parts.joinToString(".") + "đ"
}

// ── Date Formatting Helper ─────────────────────────────────────────
private fun formatDate(timestamp: Long): String {
    if (timestamp <= 0) return "—"
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

// ═══════════════════════════════════════════════════════════════════
// DASHBOARD CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun DashboardContent(
    products: List<com.example.aishoppingassistant.domain.model.Product>,
    orders: List<com.example.aishoppingassistant.domain.model.Order>,
    users: List<com.example.aishoppingassistant.domain.model.User>,
    viewModel: AdminViewModel
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(users, orders, products) {
        viewModel.computeDashboardStats()
    }

    val revenue by viewModel.revenue.collectAsState()
    val orderCount by viewModel.orderCount.collectAsState()
    val customerCount by viewModel.customerCount.collectAsState()
    val productCount by viewModel.productCount.collectAsState()
    val revenueGrowth by viewModel.revenueGrowth.collectAsState()
    val orderGrowth by viewModel.orderGrowth.collectAsState()
    val customerGrowth by viewModel.customerGrowth.collectAsState()
    val productGrowth by viewModel.productGrowth.collectAsState()
    val dashboardDateRange by viewModel.dashboardDateRange.collectAsState()
    val dailyRevenue by viewModel.dailyRevenue.collectAsState()
    val orderStatusStats by viewModel.orderStatusStats.collectAsState()
    val topSellingProducts by viewModel.topSellingProducts.collectAsState()

    val context = LocalContext.current

    // Helper: format growth percentage, show "Mới" when NaN (no prior data)
    fun formatGrowth(g: Float): String {
        if (g.isNaN()) return "Mới"
        val sign = if (g >= 0) "+" else ""
        return "$sign${String.format("%.1f", g)}%"
    }
    fun growthColor(g: Float): Color = when {
        g.isNaN() -> InfoBlue
        g >= 0 -> SuccessGreen
        else -> ErrorRed
    }
    fun growthIcon(g: Float): ImageVector = when {
        g.isNaN() -> Icons.Filled.NewReleases
        g >= 0 -> Icons.Filled.TrendingUp
        else -> Icons.Filled.TrendingDown
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.admin_dashboard_title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            stringResource(R.string.admin_welcome_message),
            color = TextSecondary,
            fontSize = 13.sp,
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Date filter - dynamic
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CalendarMonth, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(dashboardDateRange.ifBlank { "7 ngày qua" }, color = TextSecondary, fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))

        // ── Stat Cards: 2x2 grid ──
        val stats = listOf(
            StatCardData(stringResource(R.string.admin_stat_revenue), formatVnd(revenue),
                formatGrowth(revenueGrowth), revenueGrowth >= 0 || revenueGrowth.isNaN(),
                growthIcon(revenueGrowth), growthColor(revenueGrowth)),
            StatCardData(stringResource(R.string.admin_stat_orders), "$orderCount",
                formatGrowth(orderGrowth), orderGrowth >= 0 || orderGrowth.isNaN(),
                growthIcon(orderGrowth), growthColor(orderGrowth)),
            StatCardData(stringResource(R.string.admin_stat_customers), "$customerCount",
                formatGrowth(customerGrowth), customerGrowth >= 0 || customerGrowth.isNaN(),
                growthIcon(customerGrowth), growthColor(customerGrowth)),
            StatCardData(stringResource(R.string.admin_stat_products), "$productCount",
                formatGrowth(productGrowth), productGrowth >= 0 || productGrowth.isNaN(),
                growthIcon(productGrowth), growthColor(productGrowth))
        )

        // Row 1: Total Sales | Total Products
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(stats[0], modifier = Modifier.weight(1f))
            StatCard(stats[1], modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Row 2: Total Stock | Categories
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(stats[2], modifier = Modifier.weight(1f))
            StatCard(stats[3], modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Sales Overview Chart (full width) ──
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.admin_sales_overview), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(stringResource(R.string.admin_this_week), color = TextSecondary, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(formatVnd(revenue), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
                Spacer(modifier = Modifier.height(12.dp))
                if (dailyRevenue.values.all { it == 0.0 }) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chưa có dữ liệu", color = TextSecondary, fontSize = 14.sp)
                    }
                } else {
                    BarChart(
                        dailyData = dailyRevenue,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Orders by Status ──
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_orders_by_status), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(12.dp))

                if (orderStatusStats.all { it.count == 0 }) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chưa có đơn hàng", color = TextSecondary, fontSize = 13.sp)
                    }
                } else {
                    // Header
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF8F9FA), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .fillMaxWidth()
                    ) {
                        Text("Trạng thái", Modifier.weight(1.2f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        Text("Số lượng", Modifier.weight(0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        Text("Tổng tiền", Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.End)
                    }
                    orderStatusStats.forEach { stat ->
                        val colors = when (stat.status) {
                            com.example.aishoppingassistant.domain.model.OrderStatus.PENDING -> WarningOrange
                            com.example.aishoppingassistant.domain.model.OrderStatus.CONFIRMED -> InfoBlue
                            com.example.aishoppingassistant.domain.model.OrderStatus.SHIPPING -> Color(0xFF7C4DFF)
                            com.example.aishoppingassistant.domain.model.OrderStatus.DELIVERED -> SuccessGreen
                            com.example.aishoppingassistant.domain.model.OrderStatus.CANCELLED -> ErrorRed
                        }
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1.2f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = colors.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        stat.status.label,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors
                                    )
                                }
                            }
                            Text("${stat.count}", Modifier.weight(0.8f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(
                                formatVnd(stat.totalAmount),
                                Modifier.weight(1f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = AccentPurple,
                                textAlign = TextAlign.End
                            )
                        }
                        if (stat != orderStatusStats.last()) {
                            HorizontalDivider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Recent Orders Table (horizontally scrollable) ──
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.admin_recent_orders), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(stringResource(R.string.admin_view_all_orders), color = AccentPurple, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Horizontally scrollable table
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Column {
                        // Header
                        Row(
                            modifier = Modifier
                                .background(Color(0xFFF8F9FA), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(stringResource(R.string.admin_col_order_id), Modifier.width(100.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_customer), Modifier.width(110.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_date), Modifier.width(90.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_status), Modifier.width(90.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_total), Modifier.width(80.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_action), Modifier.width(80.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        }

                        orders.take(5).forEach { order ->
                            val dateStr = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.ENGLISH).format(java.util.Date(order.createdAt))
                            val statusDisplay = when (order.status) {
                                com.example.aishoppingassistant.domain.model.OrderStatus.PENDING -> stringResource(R.string.admin_status_pending)
                                com.example.aishoppingassistant.domain.model.OrderStatus.CONFIRMED -> stringResource(R.string.admin_status_confirmed)
                                com.example.aishoppingassistant.domain.model.OrderStatus.SHIPPING -> stringResource(R.string.admin_status_shipping)
                                com.example.aishoppingassistant.domain.model.OrderStatus.DELIVERED -> stringResource(R.string.admin_status_delivered)
                                com.example.aishoppingassistant.domain.model.OrderStatus.CANCELLED -> stringResource(R.string.admin_status_cancelled)
                            }
                            val statusColor = when (order.status) {
                                com.example.aishoppingassistant.domain.model.OrderStatus.PENDING -> WarningOrange
                                com.example.aishoppingassistant.domain.model.OrderStatus.CONFIRMED -> InfoBlue
                                com.example.aishoppingassistant.domain.model.OrderStatus.SHIPPING -> Color(0xFF7C4DFF)
                                com.example.aishoppingassistant.domain.model.OrderStatus.DELIVERED -> SuccessGreen
                                com.example.aishoppingassistant.domain.model.OrderStatus.CANCELLED -> ErrorRed
                            }
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${order.orderId.take(8)}", Modifier.width(100.dp), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text(order.userId.take(12), Modifier.width(110.dp), fontSize = 12.sp)
                                Text(dateStr, Modifier.width(90.dp), fontSize = 12.sp, color = TextSecondary)
                                Box(modifier = Modifier.width(90.dp)) {
                                    Surface(
                                        color = statusColor.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            statusDisplay,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = statusColor
                                        )
                                    }
                                }
                                Text(
                                    formatVnd(order.totalAmount),
                                    Modifier.width(80.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AccentPurple
                                )
                                Row(modifier = Modifier.width(80.dp)) {
                                    IconButton(onClick = { }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Outlined.Visibility, null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                                    }
                                    IconButton(onClick = { }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Outlined.Edit, null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Top Selling Products ──
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Sản phẩm bán chạy", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(12.dp))

                if (topSellingProducts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chưa có dữ liệu", color = TextSecondary, fontSize = 13.sp)
                    }
                } else {
                    // Header
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF8F9FA), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .fillMaxWidth()
                    ) {
                        Text("Sản phẩm", Modifier.weight(1.5f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        Text("Đã bán", Modifier.weight(0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.Center)
                        Text("Doanh thu", Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.End)
                    }

                    topSellingProducts.forEachIndexed { index, product ->
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1.5f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Rank badge
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (index) {
                                                0 -> Color(0xFFFFD700)
                                                1 -> Color(0xFFC0C0C0)
                                                2 -> Color(0xFFCD7F32)
                                                else -> Color(0xFFE0E0E0)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (index < 3) Color.White else TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    product.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "${product.soldCount}",
                                Modifier.weight(0.8f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                formatVnd(product.revenue),
                                Modifier.weight(1f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = AccentPurple,
                                textAlign = TextAlign.End
                            )
                        }
                        if (index < topSellingProducts.size - 1) {
                            HorizontalDivider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════
// BAR CHART — Compose Canvas bar chart for daily revenue
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun BarChart(
    dailyData: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    val textColor = TextSecondary
    val barColor = AccentPurple
    val gridColor = Color(0xFFEEEEEE)
    val maxVal = dailyData.values.maxOrNull()?.let { if (it == 0.0) 1.0 else it } ?: 1.0

    val dayLabels = dailyData.keys.toList()

    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        val w = size.width
        val h = size.height
        val leftPad = 40f
        val rightPad = 16f
        val topPad = 12f
        val bottomPad = 28f
        val chartW = w - leftPad - rightPad
        val chartH = h - topPad - bottomPad

        val pointCount = dayLabels.size
        val barSpacing = chartW / pointCount
        val barW = barSpacing * 0.55f

        // Y-axis grid lines + labels
        val gridSteps = 4
        for (i in 0..gridSteps) {
            val y = topPad + chartH * (1f - i.toFloat() / gridSteps)
            val value = maxVal * i / gridSteps
            // Grid line
            drawLine(
                color = gridColor,
                start = Offset(leftPad, y),
                end = Offset(w - rightPad, y),
                strokeWidth = 1f
            )
            // Y label (short format)
            val label = when {
                value >= 1_000_000 -> "${(value / 1_000_000).toInt()}M"
                value >= 1_000 -> "${(value / 1_000).toInt()}K"
                else -> "${value.toInt()}"
            }
            drawContext.canvas.nativeCanvas.drawText(
                label,
                leftPad - 6f,
                y + 4f,
                android.graphics.Paint().apply {
                    this.color = android.graphics.Color.parseColor("#636E72")
                    this.textSize = 22f
                    this.textAlign = android.graphics.Paint.Align.RIGHT
                    this.isAntiAlias = true
                }
            )
        }

        // Bars + X labels
        dayLabels.forEachIndexed { i, day ->
            val valRaw = dailyData[day] ?: 0.0
            val barHeight = (valRaw / maxVal * chartH).toFloat()
            val x = leftPad + barSpacing * i + (barSpacing - barW) / 2f
            val y = topPad + chartH - barHeight

            // Bar
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barW, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
            )

            // X label (abbreviated day name)
            val xLabel = day.replace("Thứ ", "T").replace("Chủ nhật", "CN")
            drawContext.canvas.nativeCanvas.drawText(
                xLabel,
                x + barW / 2f,
                h - 4f,
                android.graphics.Paint().apply {
                    this.color = android.graphics.Color.parseColor("#636E72")
                    this.textSize = 22f
                    this.textAlign = android.graphics.Paint.Align.CENTER
                    this.isAntiAlias = true
                }
            )

            // Value on top of bar
            val valLabel = when {
                valRaw >= 1_000_000 -> "${(valRaw / 1_000_000 * 10).toInt() / 10f}M"
                valRaw >= 1_000 -> "${(valRaw / 1_000).toInt()}K"
                else -> "${valRaw.toInt()}"
            }
            if (valRaw > 0) {
                drawContext.canvas.nativeCanvas.drawText(
                    valLabel,
                    x + barW / 2f,
                    y - 2f,
                    android.graphics.Paint().apply {
                        this.color = android.graphics.Color.parseColor("#6C5CE7")
                        this.textSize = 20f
                        this.textAlign = android.graphics.Paint.Align.CENTER
                        this.isAntiAlias = true
                    }
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// PRODUCTS CONTENT — Professional product management page
// ═══════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductsContent(viewModel: AdminViewModel) {
    val name by viewModel.name.collectAsState()
    val description by viewModel.description.collectAsState()
    val price by viewModel.price.collectAsState()
    val originalPrice by viewModel.originalPrice.collectAsState()
    val discountPrice by viewModel.discountPrice.collectAsState()
    val category by viewModel.category.collectAsState()
    val brand by viewModel.brand.collectAsState()
    val stockCount by viewModel.stockCount.collectAsState()
    val barcode by viewModel.barcode.collectAsState()
    val imageUrls by viewModel.imageUrls.collectAsState()
    val selectedImageUris by viewModel.selectedImageUris.collectAsState()
    val editingProductId by viewModel.editingProductId.collectAsState()
    val products by viewModel.products.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()
    val context = LocalContext.current
    val pageSize = 10
    var currentPage by remember { mutableStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf<com.example.aishoppingassistant.domain.model.Product?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addImageUris(uris)
        }
    }

    LaunchedEffect(message) {
        if (message != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearMessage()
        }
    }

    val paginatedProducts = remember(products, currentPage) {
        val from = currentPage * pageSize
        val to = min(from + pageSize, products.size)
        products.subList(from, to)
    }
    val totalPages = if (products.isEmpty()) 1 else (products.size + pageSize - 1) / pageSize

    // Reset page when products list changes drastically
    LaunchedEffect(products.size) {
        if (currentPage >= totalPages) {
            currentPage = (totalPages - 1).coerceAtLeast(0)
        }
    }

    // Delete confirmation dialog
    showDeleteDialog?.let { product ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text(stringResource(R.string.admin_btn_confirm_delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_btn_confirm_delete_msg, product.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProduct(product.id)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)
                ) { Text(stringResource(R.string.admin_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text(stringResource(R.string.admin_cancel))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // ═══ Title Section ═══
        Text(
            text = stringResource(R.string.admin_products_management),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.admin_products_subtitle),
            fontSize = 13.sp,
            color = Color(0xFF6B7280)
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE5E7EB))
        Spacer(modifier = Modifier.height(24.dp))

        // ═══ Message ═══
        if (message != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (message!!.contains(stringResource(R.string.common_error))) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = message!!,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                    color = if (message!!.contains(stringResource(R.string.common_error))) Color(0xFFC62828) else Color(0xFF2E7D32)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // ═══ Form Card ═══
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (editingProductId != null) stringResource(R.string.admin_edit_product) else stringResource(R.string.admin_add_new_product),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Two-column layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left column: Tên SP, Mô tả, Giá gốc, Giá KM, Tồn kho
                    Column(modifier = Modifier.weight(1f)) {
                        // Product Name
                        Text(stringResource(R.string.admin_field_product_name), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { viewModel.updateName(it) },
                            placeholder = { Text(stringResource(R.string.admin_field_product_name), fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = name.isBlank(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB),
                                errorBorderColor = ErrorRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Description
                        Text(stringResource(R.string.admin_field_description), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { viewModel.updateDescription(it) },
                            placeholder = { Text(stringResource(R.string.admin_field_description), fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Original Price
                        Text(stringResource(R.string.admin_field_original_price), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = originalPrice,
                            onValueChange = { viewModel.updateOriginalPrice(it) },
                            placeholder = { Text("0", fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = originalPrice.isNotBlank() && (originalPrice.toDoubleOrNull() ?: 0.0) <= 0,
                            suffix = { Text("đ", color = Color(0xFF6B7280), fontSize = 14.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB),
                                errorBorderColor = ErrorRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Discount Price
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.admin_field_discount_price), fontSize = 13.sp, color = Color(0xFF374151))
                            Text(stringResource(R.string.admin_field_discount_price_hint), fontSize = 11.sp, color = Color(0xFF9CA3AF))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = discountPrice,
                            onValueChange = { viewModel.updateDiscountPrice(it) },
                            placeholder = { Text("0", fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            suffix = { Text("đ", color = Color(0xFF6B7280), fontSize = 14.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Stock
                        Text(stringResource(R.string.admin_field_stock), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = stockCount,
                            onValueChange = { viewModel.updateStockCount(it) },
                            placeholder = { Text("0", fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    // Right column: Danh mục, Thương hiệu, Mã vạch
                    Column(modifier = Modifier.weight(1f)) {
                        // Category
                        Text(stringResource(R.string.admin_field_category_form), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = category,
                            onValueChange = { viewModel.updateCategory(it) },
                            placeholder = { Text(stringResource(R.string.admin_field_category_form), fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Brand
                        Text(stringResource(R.string.admin_field_brand), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = brand,
                            onValueChange = { viewModel.updateBrand(it) },
                            placeholder = { Text(stringResource(R.string.admin_field_brand), fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Barcode
                        Text(stringResource(R.string.admin_field_barcode_optional), fontSize = 13.sp, color = Color(0xFF374151))
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { viewModel.updateBarcode(it) },
                            placeholder = { Text(stringResource(R.string.admin_field_barcode_optional), fontSize = 14.sp, color = Color(0xFF9CA3AF)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple700,
                                unfocusedBorderColor = Color(0xFFD1D5DB)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Image Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = Purple700),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.admin_btn_choose_image), fontSize = 14.sp)
                    }

                    val totalImages = imageUrls.size + selectedImageUris.size
                    if (totalImages > 0) {
                        Text("$totalImages ${stringResource(R.string.admin_image_selected)}", color = Purple700, fontSize = 13.sp)
                    }
                }

                // Existing image URLs
                if (imageUrls.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.admin_existing_images), fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(imageUrls.size) { index ->
                            Box {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(imageUrls[index]).crossfade(true).build(),
                                    contentDescription = "Image ${index + 1}",
                                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { viewModel.removeImageUrl(index) },
                                    modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                                        .background(ErrorRed.copy(alpha = 0.8f), CircleShape)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                // Newly selected image URIs
                if (selectedImageUris.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.admin_new_images), fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedImageUris.size) { index ->
                            Box {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(selectedImageUris[index]).crossfade(true).build(),
                                    contentDescription = "New Image ${index + 1}",
                                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { viewModel.removeImageUri(index) },
                                    modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                                        .background(ErrorRed.copy(alpha = 0.8f), CircleShape)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val imageBytesList = selectedImageUris.mapNotNull { uri ->
                                try { context.contentResolver.openInputStream(uri)?.readBytes() } catch (_: Exception) { null }
                            }
                            if (editingProductId != null) {
                                viewModel.updateProduct(imageBytesList.ifEmpty { null })
                            } else {
                                viewModel.addProduct(imageBytesList.ifEmpty { null })
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading && name.isNotBlank() && originalPrice.isNotBlank() && (originalPrice.toDoubleOrNull() ?: 0.0) > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            disabledContainerColor = Color(0xFFD1D5DB)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (editingProductId != null) stringResource(R.string.admin_btn_update) else stringResource(R.string.admin_btn_add_product),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (editingProductId != null) {
                        OutlinedButton(
                            onClick = { viewModel.resetForm() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple700),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Text(stringResource(R.string.admin_btn_cancel), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ═══ Product List ═══
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.admin_product_list_count, products.size),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE5E7EB))
        Spacer(modifier = Modifier.height(12.dp))

        if (products.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BgLight),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.Inventory, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.admin_no_products_yet), fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_products_subtitle), fontSize = 13.sp, color = Color(0xFF9CA3AF))
                    }
                }
            }
        } else {
            // Table
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.widthIn(min = 700.dp).fillMaxWidth()) {
                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF9FAFB))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.admin_col_no), modifier = Modifier.width(40.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_image), modifier = Modifier.width(48.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_name), modifier = Modifier.width(120.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_original_price), modifier = Modifier.width(76.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_discount_price), modifier = Modifier.width(76.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_stock), modifier = Modifier.width(55.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_category), modifier = Modifier.width(65.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_status), modifier = Modifier.width(72.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                        Text(stringResource(R.string.admin_col_action), modifier = Modifier.width(68.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280), textAlign = TextAlign.Center)
                    }

                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFE5E7EB))

                    // Table Rows
                    paginatedProducts.forEachIndexed { index, product ->
                        val rowIndex = currentPage * pageSize + index + 1
                        val isInStock = product.stockCount > 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // STT
                            Text("$rowIndex", modifier = Modifier.width(40.dp), fontSize = 13.sp, color = Color(0xFF6B7280))

                            // Image
                            Box(modifier = Modifier.width(48.dp)) {
                                if (product.imageUrls.isNotEmpty() || product.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(product.imageUrls.firstOrNull() ?: product.imageUrl)
                                            .crossfade(true).build(),
                                        contentDescription = product.name,
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFFF3F0FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Image, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }

                            // Name
                            Text(
                                text = product.name,
                                modifier = Modifier.width(120.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Original Price (strikethrough if discount exists)
                            val hasDiscount = product.discountPrice != null && product.discountPrice > 0
                            val displayOrigPrice = if (product.originalPrice > 0) product.originalPrice else product.price
                            Text(
                                text = formatVnd(displayOrigPrice),
                                modifier = Modifier.width(76.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (hasDiscount) Color(0xFF9CA3AF) else Purple700,
                                textDecoration = if (hasDiscount) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Discount Price
                            Text(
                                text = if (hasDiscount) formatVnd(product.discountPrice!!) else "-",
                                modifier = Modifier.width(76.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (hasDiscount) ErrorRed else Color(0xFF9CA3AF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Stock
                            Text(
                                text = "${product.stockCount}",
                                modifier = Modifier.width(55.dp),
                                fontSize = 13.sp,
                                color = if (isInStock) Color(0xFF374151) else ErrorRed
                            )

                            // Category
                            Text(
                                text = product.category,
                                modifier = Modifier.width(65.dp),
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Status Badge
                            Box(modifier = Modifier.width(72.dp)) {
                                Surface(
                                    color = if (isInStock) Color(0xFFE6FFED) else Color(0xFFFFF1F0),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (isInStock) stringResource(R.string.admin_status_in_stock) else stringResource(R.string.admin_out_of_stock),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isInStock) Color(0xFF389E0D) else Color(0xFFCF1322)
                                    )
                                }
                            }

                            // Actions
                            Row(
                                modifier = Modifier.width(68.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                IconButton(
                                    onClick = { viewModel.selectProductForEdit(product) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, stringResource(R.string.admin_btn_edit), tint = Purple700, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { showDeleteDialog = product },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Outlined.Delete, stringResource(R.string.admin_delete), tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        if (index < paginatedProducts.size - 1) {
                            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF3F4F6))
                        }
                    }

                    // Pagination
                    if (totalPages > 1) {
                        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE5E7EB))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { if (currentPage > 0) currentPage-- },
                                enabled = currentPage > 0
                            ) {
                                Icon(Icons.Outlined.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.common_previous), fontSize = 13.sp)
                            }
                            Text(
                                stringResource(R.string.admin_pagination_page, currentPage + 1, totalPages),
                                fontSize = 13.sp,
                                color = Color(0xFF6B7280)
                            )
                            TextButton(
                                onClick = { if (currentPage < totalPages - 1) currentPage++ },
                                enabled = currentPage < totalPages - 1
                            ) {
                                Text(stringResource(R.string.common_next), fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Outlined.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    } // end widthIn Column
                } // end horizontalScroll Box
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════
// ORDERS CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun OrdersContent(orders: List<com.example.aishoppingassistant.domain.model.Order>, viewModel: com.example.aishoppingassistant.presentation.admin.AdminViewModel) {
    var selectedStatus by remember { mutableStateOf("All") }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showDetailDialog by remember { mutableStateOf(false) }
    var editingOrder by remember { mutableStateOf<com.example.aishoppingassistant.domain.model.Order?>(null) }
    val searchQuery by viewModel.orderSearchQuery.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val allStatuses = listOf("All", "PENDING", "CONFIRMED", "SHIPPING", "DELIVERED", "CANCELLED")
    val statusDisplayNames = mapOf(
        "All" to stringResource(R.string.admin_order_all),
        "PENDING" to stringResource(R.string.admin_order_pending),
        "CONFIRMED" to stringResource(R.string.admin_order_confirmed),
        "SHIPPING" to stringResource(R.string.admin_order_shipping),
        "DELIVERED" to stringResource(R.string.admin_order_delivered),
        "CANCELLED" to stringResource(R.string.admin_status_cancelled)
    )

    // Filter by status
    val statusFiltered = if (selectedStatus == "All") orders
        else orders.filter { it.status.name == selectedStatus }

    // Filter by search query
    val filteredOrders = if (searchQuery.isBlank()) statusFiltered
        else statusFiltered.filter { order ->
            order.orderId.contains(searchQuery, ignoreCase = true) ||
            order.userId.contains(searchQuery, ignoreCase = true) ||
            (order.shippingAddress.contains(searchQuery, ignoreCase = true))
        }

    // CSV export launcher
    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            exportOrdersToCsv(orders, it, context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Title row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stringResource(R.string.admin_orders_title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.admin_orders_subtitle), color = TextSecondary, fontSize = 13.sp)
            }
            Button(
                onClick = { csvLauncher.launch("orders_report.csv") },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Filled.FileDownload, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.admin_btn_export_report), fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search + Filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateOrderSearch(it) },
                placeholder = { Text(stringResource(R.string.admin_search_orders), color = TextSecondary) },
                modifier = Modifier.weight(1f).height(42.dp),
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = AccentPurple,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            )

            // Count badge
            Surface(
                color = AccentPurple.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    stringResource(R.string.admin_orders_count, filteredOrders.size),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    color = AccentPurple,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Status filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allStatuses.forEach { status ->
                val isSelected = selectedStatus == status
                val chipColor = when (status) {
                    "PENDING" -> WarningOrange
                    "CONFIRMED" -> InfoBlue
                    "SHIPPING" -> Color(0xFF7C4DFF)
                    "DELIVERED" -> SuccessGreen
                    "CANCELLED" -> ErrorRed
                    else -> AccentPurple
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedStatus = status },
                    label = { Text(statusDisplayNames[status] ?: status, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        selectedContainerColor = chipColor,
                        selectedLabelColor = Color.White,
                        labelColor = OnSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = Color(0xFFE0E0E0),
                        selectedBorderColor = chipColor,
                        enabled = true,
                        selected = isSelected
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Orders table
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column {
                // Table header + rows wrapped in horizontal scroll
                val scrollState = rememberScrollState()
                val colOrder = 115.dp
                val colCustomer = 145.dp
                val colDate = 100.dp
                val colStatus = 100.dp
                val colTotal = 95.dp
                val colAction = 64.dp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                ) {
                    Column {
                        // Header
                        Row(
                            modifier = Modifier
                                .background(Color(0xFFF8F9FA), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.admin_col_order_id), Modifier.width(colOrder), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_customer), Modifier.width(colCustomer), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_date), Modifier.width(colDate), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_status), Modifier.width(colStatus), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Text(stringResource(R.string.admin_col_total), Modifier.width(colTotal), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.End)
                            Text(stringResource(R.string.admin_col_action), Modifier.width(colAction), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                        }

                        if (filteredOrders.isEmpty()) {
                            Box(
                                modifier = Modifier.width(colOrder + colCustomer + colDate + colStatus + colTotal + colAction + 32.dp).padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Outlined.ReceiptLong, null, tint = TextSecondary.copy(alpha = 0.4f), modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text(stringResource(R.string.admin_no_orders), color = TextSecondary, fontSize = 14.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(stringResource(R.string.admin_no_orders_desc), color = TextSecondary.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                        } else {
                            filteredOrders.forEach { order ->
                                val dateStr = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.ENGLISH).format(java.util.Date(order.createdAt))
                                Row(
                                    modifier = Modifier
                                        .clickable { editingOrder = order; showDetailDialog = true }
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#${order.orderId.take(8)}", Modifier.width(colOrder), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AccentPurple, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(order.userId.take(12), Modifier.width(colCustomer), fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(dateStr, Modifier.width(colDate), fontSize = 12.sp, color = TextSecondary, maxLines = 1)
                                    Box(modifier = Modifier.width(colStatus)) {
                                        AdminStatusBadge(order.status.name)
                                    }
                                    Text(
                                        "$${String.format("%.2f", order.totalAmount)}",
                                        Modifier.width(colTotal),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentPurple,
                                        textAlign = TextAlign.End
                                    )
                                    Box(modifier = Modifier.width(colAction), contentAlignment = Alignment.Center) {
                                        IconButton(onClick = { editingOrder = order; showStatusDialog = true }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Outlined.Visibility, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }

        // Order Detail Dialog
        if (showDetailDialog && editingOrder != null) {
            val order = editingOrder!!
            val dateStr = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(order.createdAt))
            AlertDialog(
                onDismissRequest = { showDetailDialog = false; editingOrder = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${stringResource(R.string.str_order_hash)} #${order.orderId.take(8)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        // Status
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${stringResource(R.string.str_status)}: ", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            AdminStatusBadge(order.status.name)
                        }
                        Spacer(Modifier.height(8.dp))

                        // Customer
                        Text("${stringResource(R.string.str_customer)}: ${order.userId}", fontSize = 13.sp, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))

                        // Address
                        Text("${stringResource(R.string.str_shipping_address_label)}: ${order.shippingAddress}", fontSize = 13.sp, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))

                        // Date
                        Text("${stringResource(R.string.str_date_label)}: $dateStr", fontSize = 13.sp, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))

                        // Total
                        Text("${stringResource(R.string.str_total_label)}: $${String.format("%.2f", order.totalAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentPurple)
                        Spacer(Modifier.height(12.dp))

                        // Items
                        Text("${stringResource(R.string.admin_order_items)}:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        if (order.items.isNotEmpty()) {
                            order.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${item.productName} x${item.quantity}", fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Text("$${String.format("%.2f", item.price * item.quantity)}", fontSize = 12.sp, color = TextSecondary)
                                }
                            }
                        } else {
                            Text("Không có chi tiết sản phẩm", fontSize = 12.sp, color = TextSecondary.copy(alpha = 0.6f))
                        }

                        Spacer(Modifier.height(12.dp))

                        // Change Status
                        Text("${stringResource(R.string.admin_update_status)}:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        val allOrderStatuses = listOf("PENDING", "CONFIRMED", "SHIPPING", "DELIVERED", "CANCELLED")
                        allOrderStatuses.forEach { status ->
                            val isCurrent = status == order.status.name
                            val statusColor = when (status) {
                                "PENDING" -> WarningOrange
                                "CONFIRMED" -> InfoBlue
                                "SHIPPING" -> Color(0xFF7C4DFF)
                                "DELIVERED" -> SuccessGreen
                                "CANCELLED" -> ErrorRed
                                else -> Color.Gray
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isCurrent) {
                                        viewModel.updateOrderStatus(
                                            order.orderId,
                                            com.example.aishoppingassistant.domain.model.OrderStatus.valueOf(status)
                                        )
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isCurrent,
                                    onClick = {
                                        if (!isCurrent) {
                                            viewModel.updateOrderStatus(
                                                order.orderId,
                                                com.example.aishoppingassistant.domain.model.OrderStatus.valueOf(status)
                                            )
                                        }
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = statusColor),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    statusDisplayNames[status] ?: status,
                                    fontSize = 12.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) statusColor else OnSurfaceVariant
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDetailDialog = false; editingOrder = null }) {
                        Text(stringResource(R.string.admin_close))
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = CardBg
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun AdminStatusBadge(status: String) {
    val (bgColor, textColor, displayText) = when (status) {
        "PENDING" -> Triple(WarningOrange.copy(alpha = 0.12f), WarningOrange, stringResource(R.string.admin_order_pending))
        "CONFIRMED" -> Triple(InfoBlue.copy(alpha = 0.12f), InfoBlue, stringResource(R.string.admin_order_confirmed))
        "SHIPPING" -> Triple(Color(0xFF7C4DFF).copy(alpha = 0.12f), Color(0xFF7C4DFF), stringResource(R.string.admin_order_shipping))
        "DELIVERED" -> Triple(SuccessGreen.copy(alpha = 0.12f), SuccessGreen, stringResource(R.string.admin_order_delivered))
        "CANCELLED" -> Triple(ErrorRed.copy(alpha = 0.12f), Color(0xFFC62828), stringResource(R.string.admin_status_cancelled))
        else -> Triple(Color(0xFFF5F5F5), Color.Gray, status)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            displayText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// PLACEHOLDER
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun PlaceholderContent(tab: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.Construction,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = AccentPurpleLight
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                stringResource(R.string.admin_coming_soon, tab),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// COMPONENTS
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun StatCard(data: StatCardData, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    data.title,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(data.iconColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(data.icon, null, tint = data.iconColor, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                data.value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    if (data.isPositive) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                    null,
                    tint = if (data.isPositive) SuccessGreen else ErrorRed,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    stringResource(R.string.admin_vs_last_week, data.change),
                    fontSize = 10.sp,
                    color = if (data.isPositive) SuccessGreen else ErrorRed,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ── Simple Line Chart ──
@Composable
private fun LineChart(modifier: Modifier = Modifier) {
    val data = listOf(1200.0, 2800.0, 2100.0, 4200.0, 3500.0, 5000.0, 4200.0)
    val maxVal = data.max()
    val lineColor = AccentPurple

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val stepX = width / (data.size - 1)

        // Grid lines
        for (i in 0..4) {
            val y = height * i / 4
            drawLine(
                color = Color(0xFFEEEEEE),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
        }

        // Area fill
        val path = Path().apply {
            moveTo(0f, height)
            data.forEachIndexed { i, v ->
                val x = i * stepX
                val y = height - (v / maxVal * height).toFloat()
                lineTo(x, y)
            }
            lineTo(width, height)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.2f), Color.Transparent)
            )
        )

        // Line
        val linePath = Path()
        data.forEachIndexed { i, v ->
            val x = i * stepX
            val y = height - (v / maxVal * height).toFloat()
            if (i == 0) linePath.moveTo(x, y)
            else linePath.lineTo(x, y)
        }
        drawPath(linePath, lineColor, style = Stroke(width = 2.5f))

        // Dots
        data.forEachIndexed { i, v ->
            val x = i * stepX
            val y = height - (v / maxVal * height).toFloat()
            drawCircle(Color.White, 4f, Offset(x, y))
            drawCircle(lineColor, 3f, Offset(x, y))
        }
    }
}

// ── Donut Chart ──
@Composable
private fun DonutChart(modifier: Modifier = Modifier) {
    val segments = listOf(
        25f to Color(0xFFFFD32A),  // Pending
        31f to WarningOrange,       // Processing
        24f to InfoBlue,            // Shipped
        15f to SuccessGreen,        // Delivered
        5f to ErrorRed              // Cancelled
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidth = 28f
        val radius = (min(size.width, size.height) / 2) - strokeWidth / 2
        val center = Offset(size.width / 2, size.height / 2)
        var startAngle = -90f

        segments.forEach { (pct, color) ->
            val sweep = pct * 3.6f
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// CATEGORIES CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun CategoriesContent(viewModel: AdminViewModel) {
    val categories by viewModel.categories.collectAsState()
    val products by viewModel.products.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<com.example.aishoppingassistant.domain.model.Category?>(null) }
    var newCategoryName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.loadCategories() }

    // Count products per category
    val productCountByCategory = products.groupBy { it.category }.mapValues { it.value.size }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stringResource(R.string.admin_categories_title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.admin_categories_manage_desc), color = TextSecondary, fontSize = 13.sp)
            }
            IconButton(onClick = { newCategoryName = ""; showAddDialog = true }) {
                Icon(Icons.Filled.AddCircle, null, tint = AccentPurple, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                StatCardData(stringResource(R.string.admin_stat_total_categories), "${categories.size}", "", false, Icons.Filled.Category, AccentPurple),
                Modifier.weight(1f)
            )
            StatCard(
                StatCardData(stringResource(R.string.admin_stat_total_products), "${products.size}", "", false, Icons.Filled.Inventory2, InfoBlue),
                Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (categories.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.admin_no_categories), color = TextSecondary, fontSize = 14.sp)
            }
        }

        categories.forEach { category ->
            val count = productCountByCategory[category.name] ?: 0
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(AccentPurple.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            category.icon,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(category.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(
                            "$count ${stringResource(R.string.admin_products_lower)}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = {
                        editingCategory = category
                        newCategoryName = category.name
                        showAddDialog = true
                    }) {
                        Icon(Icons.Outlined.Edit, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { viewModel.deleteCategory(category.id) }) {
                        Icon(Icons.Outlined.Delete, null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }

    // Add/Edit Dialog
    if (showAddDialog) {
        val isEditing = editingCategory != null
        AlertDialog(
            onDismissRequest = { showAddDialog = false; editingCategory = null },
            title = { Text(if (isEditing) stringResource(R.string.admin_edit_category) else stringResource(R.string.admin_add_category), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text(stringResource(R.string.admin_category_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCategoryName.isNotBlank()) {
                        if (isEditing) {
                            viewModel.updateCategory(editingCategory!!.id, newCategoryName, "category")
                        } else {
                            viewModel.addCategory(newCategoryName, "category")
                        }
                        showAddDialog = false
                        editingCategory = null
                    }
                }) {
                    Text(stringResource(R.string.admin_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; editingCategory = null }) {
                    Text(stringResource(R.string.admin_cancel))
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = CardBg
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// CUSTOMERS CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun CustomersContent(viewModel: AdminViewModel) {
    val users by viewModel.users.collectAsState()
    val searchQuery by viewModel.customerSearchQuery.collectAsState()
    val filterRole by viewModel.customerFilterRole.collectAsState()
    val currentPage by viewModel.customerCurrentPage.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val showRoleDialog by viewModel.showRoleDialog.collectAsState()
    val showDetailDialog by viewModel.showDetailDialog.collectAsState()
    val showLockDialog by viewModel.showLockDialog.collectAsState()
    val message by viewModel.message.collectAsState()
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }

    val now = System.currentTimeMillis()
    val weekAgo = now - 7 * 24 * 60 * 60 * 1000L
    val twoWeeksAgo = now - 14 * 24 * 60 * 60 * 1000L

    val total = users.size
    val activeUsers = users.count { it.lastLoginAt > 0L && it.lastLoginAt >= weekAgo }
    val lastWeekActive = users.count { it.lastLoginAt in twoWeeksAgo until weekAgo }
    val admins = users.count { it.role == "admin" }
    val customers = users.count { it.role == "customer" }

    // Week-over-week change
    fun computeWoW(thisWeek: Int, lastWeek: Int): Pair<String, Boolean> {
        if (lastWeek == 0) return if (thisWeek > 0) " +100%" to true else " 0%" to true
        val pct = ((thisWeek - lastWeek).toFloat() / lastWeek * 100).toInt()
        return if (pct >= 0) " +$pct%" to true else " $pct%" to false
    }

    val (totalChange, totalUp) = computeWoW(total, users.count { it.createdAt in twoWeeksAgo until weekAgo })
    val (activeChange, activeUp) = computeWoW(activeUsers, lastWeekActive)

    // Filter & search
    val filtered = users.filter { user ->
        val matchesSearch = searchQuery.isBlank() ||
            user.name.contains(searchQuery, ignoreCase = true) ||
            user.email.contains(searchQuery, ignoreCase = true) ||
            user.phone.contains(searchQuery, ignoreCase = true)
        val matchesFilter = filterRole == "all" || user.role == filterRole
        matchesSearch && matchesFilter
    }.sortedByDescending { it.createdAt }

    val pageSize = 10
    val totalPages = ((filtered.size - 1) / pageSize + 1).coerceAtLeast(1)
    val safePage = currentPage.coerceIn(1, totalPages)
    val pagedUsers = filtered.drop((safePage - 1) * pageSize).take(pageSize)

    // Reset page if out of bounds
    LaunchedEffect(filtered.size, totalPages) {
        if (currentPage > totalPages) viewModel.setCustomerPage(totalPages)
    }

    // Toast message
    val context = LocalContext.current
    LaunchedEffect(message) {
        message?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(stringResource(R.string.admin_customers), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.admin_customers_manage_desc), color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(16.dp))

        // ── Stat Cards (2x2) ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                StatCardData(
                    stringResource(R.string.admin_stat_total), "$total",
                    stringResource(R.string.admin_stat_vs_last_week) + totalChange, totalUp,
                    Icons.Filled.People, AccentPurple
                ), Modifier.weight(1f)
            )
            StatCard(
                StatCardData(
                    stringResource(R.string.admin_stat_active), "$activeUsers",
                    stringResource(R.string.admin_stat_vs_last_week) + activeChange, activeUp,
                    Icons.Filled.TrendingUp, SuccessGreen
                ), Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                StatCardData(
                    "Admins", "$admins",
                    "", false,
                    Icons.Filled.Shield, InfoBlue
                ), Modifier.weight(1f)
            )
            StatCard(
                StatCardData(
                    "Customers", "$customers",
                    "", false,
                    Icons.Filled.Group, WarningOrange
                ), Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Search + Filters ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setCustomerSearchQuery(it) },
                modifier = Modifier.weight(1f).height(48.dp),
                placeholder = { Text(stringResource(R.string.admin_customers_search_hint), fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentPurple,
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )
            FilterChip(
                selected = filterRole == "all",
                onClick = { viewModel.setCustomerFilterRole("all") },
                label = { Text(stringResource(R.string.admin_customers_filter_all), fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AccentPurple,
                    selectedLabelColor = White
                )
            )
            FilterChip(
                selected = filterRole == "admin",
                onClick = { viewModel.setCustomerFilterRole("admin") },
                label = { Text(stringResource(R.string.admin_customers_filter_admin), fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AccentPurple,
                    selectedLabelColor = White
                )
            )
            FilterChip(
                selected = filterRole == "customer",
                onClick = { viewModel.setCustomerFilterRole("customer") },
                label = { Text(stringResource(R.string.admin_customers_filter_customer), fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AccentPurple,
                    selectedLabelColor = White
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ── Table / Empty State ──
        if (pagedUsers.isEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.PeopleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = TextSecondary.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.admin_customers_empty_title),
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.admin_customers_empty_desc),
                        fontSize = 13.sp, color = TextSecondary.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Column(modifier = Modifier.widthIn(min = 900.dp)) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.admin_customers_col_stt), Modifier.width(32.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, textAlign = TextAlign.Center)
                            Text("", Modifier.width(40.dp)) // Avatar spacer
                            Text(stringResource(R.string.admin_customers_col_name), Modifier.width(110.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_customers_col_email), Modifier.width(170.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_customers_col_phone), Modifier.width(100.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_customers_col_role), Modifier.width(70.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_customers_col_joined), Modifier.width(90.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_customers_col_status), Modifier.width(70.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Text(stringResource(R.string.admin_customers_col_actions), Modifier.width(160.dp), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        }

                        // Table Rows
                        pagedUsers.forEachIndexed { index, user ->
                            val globalIndex = (safePage - 1) * pageSize + index + 1
                            val isMe = user.id == currentUserId
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // STT
                                Text(
                                    "$globalIndex",
                                    Modifier.width(32.dp),
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                // Avatar
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(AccentPurple.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (user.avatarUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(user.avatarUrl).crossfade(true).build(),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Text(
                                            (user.name.ifBlank { user.email }).first().uppercase(),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentPurple
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                // Name
                                Text(
                                    user.name.ifBlank { user.email.substringBefore("@") },
                                    Modifier.width(110.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                // Email
                                Text(
                                    user.email,
                                    Modifier.width(170.dp),
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                // Phone
                                Text(
                                    user.phone.ifBlank { "—" },
                                    Modifier.width(100.dp),
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                                // Role badge
                                Box(modifier = Modifier.width(70.dp)) {
                                    val roleColor = if (user.role == "admin") AccentPurple else SuccessGreen
                                    val roleLabel = if (user.role == "admin")
                                        stringResource(R.string.admin_customers_role_admin)
                                    else
                                        stringResource(R.string.admin_customers_role_customer)
                                    Surface(
                                        color = roleColor.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            roleLabel,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = roleColor
                                        )
                                    }
                                }
                                // Joined
                                Text(
                                    formatDate(user.createdAt),
                                    Modifier.width(90.dp),
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                // Status
                                Box(modifier = Modifier.width(70.dp)) {
                                    if (!user.isActive) {
                                        Surface(
                                            color = ErrorRed.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                stringResource(R.string.admin_customers_locked),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ErrorRed
                                            )
                                        }
                                    } else {
                                        Surface(
                                            color = SuccessGreen.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                stringResource(R.string.admin_customers_status_active),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SuccessGreen
                                            )
                                        }
                                    }
                                }
                                // Actions
                                if (!isMe) {
                                    Row(modifier = Modifier.width(160.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        // Detail button
                                        IconButton(
                                            onClick = {
                                                viewModel.selectCustomer(user)
                                                viewModel.showDetailDialog()
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Filled.Info, null, Modifier.size(16.dp), tint = InfoBlue)
                                        }
                                        // Role toggle
                                        IconButton(
                                            onClick = {
                                                viewModel.selectCustomer(user)
                                                viewModel.showRoleDialog()
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                if (user.role == "admin") Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                                null,
                                                Modifier.size(16.dp),
                                                tint = if (user.role == "admin") WarningOrange else AccentPurple
                                            )
                                        }
                                        // Lock/Unlock toggle
                                        IconButton(
                                            onClick = {
                                                viewModel.selectCustomer(user)
                                                viewModel.showLockDialog()
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                if (user.isActive) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                                null,
                                                Modifier.size(16.dp),
                                                tint = if (user.isActive) ErrorRed else SuccessGreen
                                            )
                                        }
                                    }
                                } else {
                                    Text("—", Modifier.width(160.dp), fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center)
                                }
                            }
                            if (index < pagedUsers.lastIndex) {
                                HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }

            // ── Pagination ──
            if (totalPages > 1) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (safePage > 1) viewModel.setCustomerPage(safePage - 1) },
                        enabled = safePage > 1,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.ChevronLeft, null, Modifier.size(18.dp))
                    }
                    Text(
                        stringResource(R.string.admin_customers_page_of, safePage, totalPages),
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    IconButton(
                        onClick = { if (safePage < totalPages) viewModel.setCustomerPage(safePage + 1) },
                        enabled = safePage < totalPages,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.ChevronRight, null, Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    // ── Role Change Dialog ──
    if (showRoleDialog && selectedCustomer != null) {
        val user = selectedCustomer!!
        val newRole = if (user.role == "admin") "customer" else "admin"
        val roleLabel = if (newRole == "admin") stringResource(R.string.admin_customers_role_admin) else stringResource(R.string.admin_customers_role_customer)

        AlertDialog(
            onDismissRequest = { viewModel.hideRoleDialog(); viewModel.clearSelectedCustomer() },
            title = { Text(stringResource(R.string.admin_customers_dialog_role_title)) },
            text = { Text(stringResource(R.string.admin_customers_dialog_role_msg, user.name.ifBlank { user.email })) },
            confirmButton = {
                TextButton(onClick = {
                    if (newRole == "admin") viewModel.promoteToAdmin(user.id)
                    else viewModel.demoteToCustomer(user.id)
                    viewModel.hideRoleDialog()
                    viewModel.clearSelectedCustomer()
                }) { Text(stringResource(R.string.admin_customers_dialog_confirm), color = AccentPurple) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideRoleDialog(); viewModel.clearSelectedCustomer() }) {
                    Text(stringResource(R.string.admin_cancel), color = TextSecondary)
                }
            }
        )
    }

    // ── Detail Dialog ──
    if (showDetailDialog && selectedCustomer != null) {
        val user = selectedCustomer!!
        AlertDialog(
            onDismissRequest = { viewModel.hideDetailDialog(); viewModel.clearSelectedCustomer() },
            title = { Text(stringResource(R.string.admin_customers_dialog_detail_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row { Text("ID: ", fontWeight = FontWeight.SemiBold); Text(user.id, color = TextSecondary, fontSize = 12.sp) }
                    Row { Text("Tên: ", fontWeight = FontWeight.SemiBold); Text(user.name.ifBlank { "—" }) }
                    Row { Text("Email: ", fontWeight = FontWeight.SemiBold); Text(user.email.ifBlank { "—" }) }
                    Row { Text("SĐT: ", fontWeight = FontWeight.SemiBold); Text(user.phone.ifBlank { "—" }) }
                    Row { Text("Vai trò: ", fontWeight = FontWeight.SemiBold); Text(if (user.role == "admin") stringResource(R.string.admin_customers_role_admin) else stringResource(R.string.admin_customers_role_customer)) }
                    Row { Text("Ngày đăng ký: ", fontWeight = FontWeight.SemiBold); Text(formatDate(user.createdAt)) }
                    Row { Text("Trạng thái: ", fontWeight = FontWeight.SemiBold); Text(if (user.isActive) stringResource(R.string.admin_customers_status_active) else stringResource(R.string.admin_customers_locked)) }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.hideDetailDialog(); viewModel.clearSelectedCustomer() }) {
                    Text(stringResource(R.string.admin_close), color = AccentPurple)
                }
            }
        )
    }

    // ── Lock/Unlock Dialog ──
    if (showLockDialog && selectedCustomer != null) {
        val user = selectedCustomer!!
        val newActive = !user.isActive
        AlertDialog(
            onDismissRequest = { viewModel.hideLockDialog(); viewModel.clearSelectedCustomer() },
            title = { Text(stringResource(R.string.admin_customers_dialog_lock_title)) },
            text = {
                Text(
                    if (newActive) stringResource(R.string.admin_customers_dialog_unlock_msg, user.name.ifBlank { user.email })
                    else stringResource(R.string.admin_customers_dialog_lock_msg, user.name.ifBlank { user.email })
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.toggleUserActive(user.id, newActive)
                    viewModel.hideLockDialog()
                    viewModel.clearSelectedCustomer()
                }) { Text(stringResource(R.string.admin_customers_dialog_confirm), color = if (newActive) SuccessGreen else ErrorRed) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideLockDialog(); viewModel.clearSelectedCustomer() }) {
                    Text(stringResource(R.string.admin_cancel), color = TextSecondary)
                }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// COUPONS CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun CouponsContent() {
    val viewModel: CouponViewModel = hiltViewModel()
    val coupons by viewModel.coupons.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()
    val editingCoupon by viewModel.editingCoupon.collectAsState()
    val showForm = editingCoupon != null || viewModel.formCode.collectAsState().value.isNotEmpty() || false
    var showAddForm by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    LaunchedEffect(message) {
        message?.let {
            kotlinx.coroutines.delay(2000)
            viewModel.clearMessage()
        }
    }

    val activeCount = coupons.count { it.isActive }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        // Toast message
        if (message != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(message!!, modifier = Modifier.padding(12.dp), fontSize = 13.sp, color = SuccessGreen)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stringResource(R.string.admin_coupons_title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.admin_coupons_manage_desc), color = TextSecondary, fontSize = 13.sp)
            }
            Button(
                onClick = { viewModel.startAdd(); showAddForm = true },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.admin_btn_new_coupon), fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(StatCardData(stringResource(R.string.admin_coupons_active_count), "$activeCount", "", true, Icons.Filled.LocalOffer, SuccessGreen), Modifier.weight(1f))
            StatCard(StatCardData(stringResource(R.string.admin_stat_total_redeemed), "${coupons.size}", "+0", true, Icons.Filled.ConfirmationNumber, AccentPurple), Modifier.weight(1f))
        }

        // Add/Edit form dialog
        if (showAddForm) {
            CouponFormDialog(
                viewModel = viewModel,
                onDismiss = { showAddForm = false; viewModel.resetEditing() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentPurple)
            }
        } else if (coupons.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.admin_coupon_no_coupons), color = TextSecondary, fontSize = 14.sp)
            }
        }

        coupons.forEach { c ->
            val statusColor = if (c.isActive) SuccessGreen else ErrorRed
            val discountLabel = when (c.discountType) {
                com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE -> "${c.discountValue}% OFF"
                com.example.aishoppingassistant.domain.model.DiscountType.FIXED -> "${c.discountValue} ₫"
            }
            val expiryStr = if (c.expiryDate > 0) dateFormat.format(Date(c.expiryDate)) else "N/A"

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                            .background(
                                if (c.discountType == com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE)
                                    AccentPurple.copy(alpha = 0.1f) else InfoBlue.copy(alpha = 0.1f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (c.discountType == com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE)
                                Icons.Filled.Discount else Icons.Filled.CardGiftcard,
                            null,
                            tint = if (c.discountType == com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE)
                                AccentPurple else InfoBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.code, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "${discountLabel} · ${c.usedCount}/${c.usageLimit} used",
                            color = TextSecondary, fontSize = 12.sp
                        )
                        if (c.description.isNotBlank()) {
                            Text(c.description, color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = c.isActive,
                                onCheckedChange = { viewModel.toggleActive(c) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = SuccessGreen
                                ),
                                modifier = Modifier.height(24.dp)
                            )
                            Text(
                                if (c.isActive) stringResource(R.string.admin_coupons_active_count) else "Inactive",
                                fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = statusColor
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.admin_coupon_expiry, expiryStr),
                            fontSize = 11.sp, color = TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { viewModel.startEdit(c); showAddForm = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Edit, null, modifier = Modifier.size(14.dp), tint = AccentPurple)
                            }
                            IconButton(
                                onClick = { viewModel.deleteCoupon(c.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Delete, null, modifier = Modifier.size(14.dp), tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun CouponFormDialog(
    viewModel: CouponViewModel,
    onDismiss: () -> Unit
) {
    val code by viewModel.formCode.collectAsState()
    val desc by viewModel.formDescription.collectAsState()
    val discountType by viewModel.formDiscountType.collectAsState()
    val discountValue by viewModel.formDiscountValue.collectAsState()
    val minOrder by viewModel.formMinOrderValue.collectAsState()
    val maxDiscount by viewModel.formMaxDiscount.collectAsState()
    val expiryDate by viewModel.formExpiryDate.collectAsState()
    val usageLimit by viewModel.formUsageLimit.collectAsState()
    val editingCoupon by viewModel.editingCoupon.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (editingCoupon != null) "Edit Coupon" else stringResource(R.string.admin_btn_new_coupon),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = code, onValueChange = { viewModel.setFormField("code", it) },
                    label = { Text("Coupon Code") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = desc, onValueChange = { viewModel.setFormField("description", it) },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                // Discount Type dropdown
                Text("Discount Type", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = discountType == com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE,
                        onClick = { viewModel.setFormDiscountType(com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE) },
                        label = { Text("Percentage (%)") }
                    )
                    FilterChip(
                        selected = discountType == com.example.aishoppingassistant.domain.model.DiscountType.FIXED,
                        onClick = { viewModel.setFormDiscountType(com.example.aishoppingassistant.domain.model.DiscountType.FIXED) },
                        label = { Text("Fixed (₫)") }
                    )
                }

                OutlinedTextField(
                    value = discountValue, onValueChange = { viewModel.setFormField("discountValue", it) },
                    label = { Text(if (discountType == com.example.aishoppingassistant.domain.model.DiscountType.PERCENTAGE) "Discount %" else "Discount ₫") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = minOrder, onValueChange = { viewModel.setFormField("minOrderValue", it) },
                    label = { Text("Min Order Value (₫)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = maxDiscount, onValueChange = { viewModel.setFormField("maxDiscount", it) },
                    label = { Text("Max Discount (₫, optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = expiryDate, onValueChange = { viewModel.setFormField("expiryDate", it) },
                    label = { Text("Expiry (Unix timestamp)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = usageLimit, onValueChange = { viewModel.setFormField("usageLimit", it) },
                    label = { Text("Usage Limit") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.saveCoupon(); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text(if (editingCoupon != null) "Update" else "Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ═══════════════════════════════════════════════════════════════════
// REVIEWS CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun ReviewsContent(
    reviews: List<com.example.aishoppingassistant.domain.model.Review>,
    viewModel: AdminViewModel
) {
    val avgRating = if (reviews.isNotEmpty()) reviews.map { it.rating.toDouble() }.average() else 0.0
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    var dialogReviewId by remember { mutableStateOf<String?>(null) }
    var replyText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(stringResource(R.string.admin_reviews), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.admin_reviews_manage_desc), color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(StatCardData(stringResource(R.string.admin_stat_avg_rating), String.format("%.1f", avgRating), "", reviews.isNotEmpty(), Icons.Filled.Star, WarningOrange), Modifier.weight(1f))
            StatCard(StatCardData(stringResource(R.string.admin_stat_total), "${reviews.size}", "", reviews.isNotEmpty(), Icons.Filled.RateReview, AccentPurple), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (reviews.isEmpty()) {
            Text(
                stringResource(R.string.admin_no_reviews),
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                textAlign = TextAlign.Center,
                color = TextSecondary
            )
        } else {
            reviews.forEach { r ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(AccentPurple.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) { Text(r.userId.take(1).uppercase(), color = AccentPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(r.userId, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(r.productId, fontSize = 11.sp, color = TextSecondary)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row {
                                    repeat(5) { i ->
                                        Icon(
                                            if (i < r.rating.toInt()) Icons.Filled.Star else Icons.Outlined.Star,
                                            null,
                                            tint = if (i < r.rating.toInt()) WarningOrange else Color(0xFFDDDDDD),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(r.comment, fontSize = 13.sp, color = Color(0xFF444444))
                        if (r.reply.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = AccentPurple.copy(alpha = 0.05f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Admin: ",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentPurple
                                    )
                                    Text(
                                        text = r.reply,
                                        fontSize = 12.sp,
                                        color = Color(0xFF333333)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                dateFormat.format(Date(r.createdAt)),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                TextButton(
                                    onClick = {
                                        dialogReviewId = r.reviewId
                                        replyText = r.reply
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        if (r.reply.isNotEmpty()) stringResource(R.string.admin_replied) else stringResource(R.string.admin_btn_reply),
                                        fontSize = 11.sp,
                                        color = if (r.reply.isNotEmpty()) Color(0xFF666666) else AccentPurple
                                    )
                                }
                                TextButton(onClick = { viewModel.toggleReviewHidden(r.reviewId, !r.isHidden) }, contentPadding = PaddingValues(0.dp)) {
                                    Text(
                                        if (r.isHidden) stringResource(R.string.admin_btn_show) else stringResource(R.string.admin_btn_hide),
                                        fontSize = 11.sp,
                                        color = if (r.isHidden) SuccessGreen else ErrorRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }

    // Reply Dialog
    if (dialogReviewId != null) {
        AlertDialog(
            onDismissRequest = { dialogReviewId = null },
            title = { Text(stringResource(R.string.admin_reply_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text(stringResource(R.string.admin_reply_hint)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                    maxLines = 5
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = dialogReviewId!!
                        val reply = replyText.trim()
                        if (reply.isNotEmpty()) {
                            viewModel.submitReply(id, reply)
                            dialogReviewId = null
                        }
                    },
                    enabled = replyText.trim().isNotEmpty()
                ) {
                    Text(stringResource(R.string.admin_btn_send))
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogReviewId = null }) {
                    Text(stringResource(R.string.admin_btn_cancel))
                }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// ANALYTICS CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun AnalyticsContent(viewModel: AdminViewModel) {
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val monthlyRevenue by viewModel.monthlyRevenue.collectAsState()
    val monthlyGrowth by viewModel.monthlyGrowth.collectAsState()
    val analyticsFilter by viewModel.analyticsFilter.collectAsState()
    val totalRevenue by viewModel.analyticsTotalRevenue.collectAsState()
    val totalOrders by viewModel.analyticsTotalOrders.collectAsState()
    val inventoryValue by viewModel.analyticsInventoryValue.collectAsState()
    val topCategory by viewModel.analyticsTopCategory.collectAsState()
    val revenueChange by viewModel.analyticsRevenueChange.collectAsState()
    val ordersChange by viewModel.analyticsOrdersChange.collectAsState()
    val categoryRevenue by viewModel.analyticsCategoryRevenue.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(orders, analyticsFilter) {
        viewModel.computeAnalytics()
    }

    val filterLabel = when (analyticsFilter) {
        "today" -> "Hôm nay"
        "week" -> "Tuần này"
        "month" -> "Tháng này"
        "year" -> "Năm này"
        else -> "Tất cả"
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        // ── Header Row ────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.admin_analytics), fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Export button
                IconButton(
                    onClick = {
                        scope.launch {
                            try {
                                val csv = viewModel.exportAnalyticsCsv()
                                val dir = java.io.File(
                                    android.os.Environment.getExternalStoragePublicDirectory(
                                        android.os.Environment.DIRECTORY_DOWNLOADS
                                    ), "AIShoppingAssistant"
                                )
                                dir.mkdirs()
                                val file = java.io.File(dir, "bao_cao_${System.currentTimeMillis()}.csv")
                                file.writeText(csv, Charsets.UTF_8)
                                Toast.makeText(context, "Đã xuất: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Lỗi xuất: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.FileDownload, "Xuất CSV", tint = AccentPurple, modifier = Modifier.size(18.dp))
                }
                // Refresh button
                IconButton(
                    onClick = { viewModel.refreshAnalytics() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Refresh, "Làm mới", tint = AccentPurple, modifier = Modifier.size(18.dp))
                }
                // Filter dropdown
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(filterLabel, fontSize = 12.sp)
                        Icon(Icons.Filled.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        val filters = listOf(
                            "today" to "Hôm nay", "week" to "Tuần này",
                            "month" to "Tháng này", "year" to "Năm này", "all" to "Tất cả"
                        )
                        filters.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    viewModel.updateAnalyticsFilter(key)
                                    viewModel.computeAnalytics()
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
        Text(stringResource(R.string.admin_analytics_desc), color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(12.dp))

        // ── KPI Cards (2×2 grid) ──────────────────────
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    StatCardData(
                        stringResource(R.string.admin_stat_revenue), formatVnd(totalRevenue),
                        if (revenueChange.isNaN()) "Mới" else "${if (revenueChange >= 0) "+" else ""}${String.format("%.1f", revenueChange)}%",
                        revenueChange.isNaN() || revenueChange >= 0,
                        Icons.Filled.TrendingUp, AccentPurple
                    ), Modifier.weight(1f)
                )
                StatCard(
                    StatCardData(
                        stringResource(R.string.admin_stat_orders), "$totalOrders",
                        if (ordersChange.isNaN()) "Mới" else "${if (ordersChange >= 0) "+" else ""}${String.format("%.1f", ordersChange)}%",
                        ordersChange.isNaN() || ordersChange >= 0,
                        Icons.Filled.ShoppingCart, InfoBlue
                    ), Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    StatCardData(
                        stringResource(R.string.admin_stat_inventory_value), formatVnd(inventoryValue),
                        "", false, Icons.Filled.AccountBalanceWallet, AccentPurple
                    ), Modifier.weight(1f)
                )
                StatCard(
                    StatCardData(
                        stringResource(R.string.admin_stat_top_category), topCategory,
                        "", false, Icons.Filled.EmojiEvents, WarningOrange
                    ), Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Monthly Revenue Canvas Bar Chart ───────────
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_monthly_revenue), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))

                val revenueEntries = monthlyRevenue.entries.toList()
                if (revenueEntries.isEmpty() || revenueEntries.all { it.value == 0.0 }) {
                    Text(stringResource(R.string.admin_no_data), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 24.dp))
                } else {
                    val maxRev = revenueEntries.maxOfOrNull { it.value } ?: 1.0
                    val topValue = maxRev * 1.15
                    val leftPad = 45f
                    val rightPad = 16f
                    val topPad = 16f
                    val bottomPad = 32f
                    Canvas(
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val chartW = w - leftPad - rightPad
                        val chartH = h - topPad - bottomPad
                        val barCount = revenueEntries.size
                        val barGap = chartW / barCount * 0.3f
                        val barWidth = (chartW - barGap) / barCount

                        // Y-axis labels (4 ticks)
                        val labelPaint = android.graphics.Paint().apply {
                            color = 0xFF636E72.toInt()
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.RIGHT
                            isAntiAlias = true
                        }
                        for (i in 0..3) {
                            val valAt = (topValue * i / 3)
                            val y = topPad + chartH * (1f - i / 3f)
                            drawLine(Color(0xFFE0E0E0), Offset(leftPad, y), Offset(w - rightPad, y), strokeWidth = 1f)
                            drawContext.canvas.nativeCanvas.drawText(
                                if (valAt >= 1_000_000) "${(valAt / 1_000_000).toInt()}tr"
                                else "${(valAt / 1000).toInt()}k",
                                leftPad - 6f, y + 8f, labelPaint
                            )
                        }

                        // Bars
                        revenueEntries.forEachIndexed { idx, (label, rev) ->
                            val barH = if (topValue > 0) (rev / topValue * chartH).toFloat().coerceAtLeast(0f) else 0f
                            val x = leftPad + idx * (barWidth + barGap / (barCount - 1).coerceAtLeast(1))
                            val barLeft = x + barGap / (barCount).coerceAtLeast(1) / 2f
                            val barTop = topPad + chartH - barH

                            // Gradient bar
                            drawRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFF6B21A8), Color(0xFFA855F7))),
                                topLeft = Offset(barLeft, barTop),
                                size = Size(barWidth, barH)
                            )

                            // X-axis label
                            val xLabelPaint = android.graphics.Paint().apply {
                                color = 0xFF636E72.toInt()
                                textSize = 22f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isAntiAlias = true
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                label, barLeft + barWidth / 2f, h - 4f, xLabelPaint
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Revenue by Category ────────────────────────
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_revenue_by_category), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))

                val catEntries = categoryRevenue.entries.sortedByDescending { it.value }
                if (catEntries.isEmpty()) {
                    Text(stringResource(R.string.admin_no_data), color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 24.dp))
                } else {
                    val maxCatRev = catEntries.first().value
                    val totalCatRev = catEntries.sumOf { it.value }
                    catEntries.take(7).forEach { (cat, rev) ->
                        val pct = if (totalCatRev > 0) (rev / totalCatRev * 100) else 0.0
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cat, Modifier.width(90.dp), fontSize = 12.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(8.dp))
                            Box(Modifier.weight(1f).height(22.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFEEEEEE))) {
                                Box(
                                    Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction = (rev / maxCatRev).toFloat().coerceIn(0.02f, 1f))
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFF6B21A8), Color(0xFFA855F7))))
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "${formatVnd(rev)} (${String.format("%.0f", pct)}%)",
                                fontSize = 11.sp, fontWeight = FontWeight.Medium,
                                color = AccentPurple, modifier = Modifier.width(110.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════
// MESSAGES CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun MessagesContent(onChatWithUser: (String) -> Unit) {
    val chatViewModel: ChatViewModel = hiltViewModel()
    val allMessages by chatViewModel.messages.collectAsState()

    LaunchedEffect(Unit) {
        chatViewModel.loadAllChats()
    }

    // Group messages by userId, take the latest message per user
    val userChats = remember(allMessages) {
        allMessages
            .groupBy { it.userId }
            .mapValues { (_, msgs) -> msgs.maxByOrNull { it.timestamp } }
            .filterValues { it != null }
            .map { (userId, lastMsg) -> userId to lastMsg!! }
            .sortedByDescending { (_, msg) -> msg.timestamp }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.admin_messages_title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (userChats.isNotEmpty()) {
                Text("${userChats.size} ${stringResource(R.string.str_customers)}", color = OnSurfaceVariant, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (userChats.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(R.string.str_chưa_có_tin_nhắn_5acc85),
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            userChats.forEach { (userId, lastMsg) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onChatWithUser(userId) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Purple700.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                userId.take(1).uppercase(),
                                color = Purple700,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${stringResource(R.string.str_customer)} ${userId.take(8)}...",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    formatChatTime(lastMsg.timestamp),
                                    fontSize = 11.sp,
                                    color = OnSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                lastMsg.message,
                                fontSize = 13.sp,
                                color = OnSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun formatChatTime(timestamp: Long): String {
    if (timestamp == 0L) return ""
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60_000 -> stringResource(R.string.str_vừa_xong_23933c)
        diff < 3_600_000 -> "${diff / 60_000} ${stringResource(R.string.str_minutes_ago)}"
        diff < 86_400_000 -> "${diff / 3_600_000} ${stringResource(R.string.str_hours_ago)}"
        else -> {
            val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// SETTINGS CONTENT
// ═══════════════════════════════════════════════════════════════════
@Composable
private fun SettingsContent(viewModel: AdminViewModel) {
    val shopInfo by viewModel.shopInfo.collectAsState()
    val adminSettings by viewModel.adminSettings.collectAsState()
    var shopName by remember(shopInfo.shopName) { mutableStateOf(shopInfo.shopName) }
    var shopSlogan by remember(shopInfo.shopSlogan) { mutableStateOf(shopInfo.shopSlogan) }
    var shopAddress by remember(shopInfo.shopAddress) { mutableStateOf(shopInfo.shopAddress) }
    var shopPhone by remember(shopInfo.shopPhone) { mutableStateOf(shopInfo.shopPhone) }
    var shopEmail by remember(shopInfo.shopEmail) { mutableStateOf(shopInfo.shopEmail) }
    var shopDescription by remember(shopInfo.shopDescription) { mutableStateOf(shopInfo.shopDescription) }
    var currency by remember { mutableStateOf("VND") }
    var darkMode by remember { mutableStateOf(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) }
    var selectedLanguage by remember { mutableStateOf("vi") }
    var pushNotifications by remember { mutableStateOf(true) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var lastSyncTime by remember { mutableStateOf<String?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadAdminSettings()
        viewModel.loadShopInfo()
        val prefs = context
            .getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
        currency = prefs.getString("currency", "VND") ?: "VND"
        selectedLanguage = prefs.getString("language", "vi") ?: "vi"
        pushNotifications = prefs.getBoolean("push_notifications", true)
        lastSyncTime = prefs.getString("last_sync_time", null)
    }

    // Use adminSettings for toggles
    val lowStockAlert = adminSettings.lowStockAlert
    val emailNotifications = adminSettings.emailNotifications
    val autoConfirmOrders = adminSettings.autoConfirmOrders

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(stringResource(R.string.admin_settings), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.admin_settings_desc), color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(16.dp))

        // Shop Info
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_shop_info), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = shopName, onValueChange = { shopName = it },
                    label = { Text(stringResource(R.string.admin_settings_shop_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = shopSlogan, onValueChange = { shopSlogan = it },
                    label = { Text(stringResource(R.string.admin_settings_shop_slogan)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = shopAddress, onValueChange = { shopAddress = it },
                    label = { Text(stringResource(R.string.admin_settings_shop_address)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = shopPhone, onValueChange = { shopPhone = it },
                    label = { Text(stringResource(R.string.admin_settings_shop_phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = shopEmail, onValueChange = { shopEmail = it },
                    label = { Text(stringResource(R.string.admin_settings_shop_email)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = shopDescription, onValueChange = { shopDescription = it },
                    label = { Text(stringResource(R.string.admin_settings_shop_description)) },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    maxLines = 3,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(8.dp))
                // Currency dropdown
                var currencyExpanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedTextField(
                        value = currency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.admin_settings_currency)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        trailingIcon = {
                            IconButton(onClick = { currencyExpanded = true }) {
                                Icon(Icons.Filled.KeyboardArrowDown, null)
                            }
                        }
                    )
                    DropdownMenu(expanded = currencyExpanded, onDismissRequest = { currencyExpanded = false }) {
                        listOf("VND", "USD", "EUR", "JPY", "KRW").forEach { cur ->
                            DropdownMenuItem(
                                text = { Text(cur) },
                                onClick = {
                                    currency = cur
                                    currencyExpanded = false
                                    context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
                                        .edit().putString("currency", cur).apply()
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Notifications
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_notifications), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_low_stock_alerts), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_low_stock_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    Switch(
                        checked = lowStockAlert,
                        onCheckedChange = { viewModel.updateAdminSetting { it.copy(lowStockAlert = !it.lowStockAlert) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPurple)
                    )
                }
                HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_email_notifications), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_email_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    Switch(
                        checked = emailNotifications,
                        onCheckedChange = { viewModel.updateAdminSetting { it.copy(emailNotifications = !it.emailNotifications) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPurple)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Order Settings
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_order_settings), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_auto_confirm), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_auto_confirm_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    Switch(
                        checked = autoConfirmOrders,
                        onCheckedChange = { viewModel.updateAdminSetting { it.copy(autoConfirmOrders = !it.autoConfirmOrders) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPurple)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── App Configuration ──
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_app_config), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))

                // Dark Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_dark_mode), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_dark_mode_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    Switch(
                        checked = darkMode,
                        onCheckedChange = { enabled ->
                            darkMode = enabled
                            AppCompatDelegate.setDefaultNightMode(
                                if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                            )
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPurple)
                    )
                }

                HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(vertical = 8.dp))

                // Language
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.admin_settings_language), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    var langExpanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { langExpanded = true },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (selectedLanguage == "vi") "Tiếng Việt" else "English", fontSize = 12.sp)
                            Icon(Icons.Filled.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = langExpanded, onDismissRequest = { langExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Tiếng Việt") },
                                onClick = {
                                    selectedLanguage = "vi"
                                    langExpanded = false
                                    context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
                                        .edit().putString("language", "vi").apply()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("English") },
                                onClick = {
                                    selectedLanguage = "en"
                                    langExpanded = false
                                    context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
                                        .edit().putString("language", "en").apply()
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(vertical = 8.dp))

                // Push Notifications
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_push_notifications), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_push_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    Switch(
                        checked = pushNotifications,
                        onCheckedChange = { enabled ->
                            pushNotifications = enabled
                            context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
                                .edit().putBoolean("push_notifications", enabled).apply()
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AccentPurple)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── Data ──
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_data), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))

                // Sync Data
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.admin_settings_sync_data), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        if (lastSyncTime != null) {
                            Text(
                                "${stringResource(R.string.admin_settings_last_sync)}: $lastSyncTime",
                                color = TextSecondary, fontSize = 12.sp
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.loadShopInfo()
                            viewModel.loadAdminSettings()
                            viewModel.loadUsers()
                            val now = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date())
                            lastSyncTime = now
                            context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
                                .edit().putString("last_sync_time", now).apply()
                            Toast.makeText(context, context.getString(R.string.admin_settings_synced), Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(stringResource(R.string.admin_settings_sync_btn), fontSize = 12.sp)
                    }
                }

                HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(vertical = 8.dp))

                // Clear Cache
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_clear_cache), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_clear_cache_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { showClearCacheDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarningOrange)
                    ) {
                        Text(stringResource(R.string.admin_settings_clear_cache_btn), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── Danger Zone ──
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_danger_zone), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = ErrorRed)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.admin_settings_reset_data), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(stringResource(R.string.admin_settings_reset_desc), color = TextSecondary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f))
                    ) {
                        Text(stringResource(R.string.admin_settings_reset_btn), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── App Info ──
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.admin_settings_about), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.admin_settings_version), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text("1.0", color = TextSecondary, fontSize = 14.sp)
                }
                HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.admin_settings_terms), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Icon(Icons.Filled.KeyboardArrowRight, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                HorizontalDivider(color = Color(0xFFF5F5F5), modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.admin_settings_privacy), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Icon(Icons.Filled.KeyboardArrowRight, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save button
        Button(
            onClick = {
                viewModel.saveShopInfo(
                    com.example.aishoppingassistant.domain.model.ShopInfo(
                        shopName = shopName,
                        shopSlogan = shopSlogan,
                        shopAddress = shopAddress,
                        shopPhone = shopPhone,
                        shopEmail = shopEmail,
                        shopDescription = shopDescription
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(stringResource(R.string.admin_settings_save_changes), fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    // Reset Data Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.admin_settings_reset_data), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_settings_reset_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetData {  }
                    showResetDialog = false
                }) {
                    Text(stringResource(R.string.admin_settings_reset_btn), color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.admin_cancel))
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = CardBg
        )
    }

    // Clear Cache Confirmation Dialog
    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text(stringResource(R.string.admin_settings_clear_cache), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_settings_clear_cache_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    context.cacheDir.deleteRecursively()
                    context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)
                        .edit().putString("last_sync_time", null).apply()
                    lastSyncTime = null
                    showClearCacheDialog = false
                    Toast.makeText(context, context.getString(R.string.admin_settings_cache_cleared), Toast.LENGTH_SHORT).show()
                }) {
                    Text(stringResource(R.string.admin_settings_clear_cache_btn), color = WarningOrange)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text(stringResource(R.string.admin_cancel))
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = CardBg
        )
    }
}


private fun exportOrdersToCsv(
    orders: List<com.example.aishoppingassistant.domain.model.Order>,
    uri: android.net.Uri,
    context: android.content.Context
) {
    try {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            val writer = java.io.OutputStreamWriter(outputStream)
            writer.write("Order ID,Customer,Date,Status,Total\n")
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            orders.forEach { order ->
                val date = dateFormat.format(java.util.Date(order.createdAt))
                writer.write("\"${order.orderId}\",\"${order.userId}\",\"$date\",\"${order.status.name}\",\"${order.totalAmount}\"\n")
            }
            writer.flush()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

// ═══════════════ FLASH SALE ADMIN CONTENT ═══════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashSaleContent(
    viewModel: AdminViewModel,
    products: List<com.example.aishoppingassistant.domain.model.Product>
) {
    val flashSales by viewModel.flashSales.collectAsState()
    val isLoading by viewModel.flashSaleLoading.collectAsState()
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<com.example.aishoppingassistant.domain.model.Product?>(null) }
    var salePrice by remember { mutableStateOf("") }
    var discountPercent by remember { mutableStateOf("") }
    var stockCount by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(java.util.Calendar.getInstance()) }
    var endDate by remember { mutableStateOf(java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_MONTH, 3) }) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf<String?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val datePickerStateStart = rememberDatePickerState(initialSelectedDateMillis = startDate.timeInMillis)
    val datePickerStateEnd = rememberDatePickerState(initialSelectedDateMillis = endDate.timeInMillis)
    val sdf = remember { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()) }

    LaunchedEffect(Unit) { viewModel.loadFlashSales() }

    Column(modifier = Modifier.fillMaxSize().background(BgLight)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.admin_flash_sale),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Button(
                onClick = {
                    selectedProduct = null
                    salePrice = ""
                    discountPercent = ""
                    stockCount = ""
                    startDate = java.util.Calendar.getInstance()
                    endDate = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_MONTH, 3) }
                    showAddDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, null, tint = White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.admin_flash_sale_add_product), color = White)
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentPurple)
            }
        } else if (flashSales.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    stringResource(R.string.admin_flash_sale_no_products),
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(flashSales, key = { it.id }) { sale ->
                    FlashSaleItemCard(
                        sale = sale,
                        sdf = sdf,
                        onToggleActive = { viewModel.toggleFlashSaleActive(sale.id, !sale.isActive) },
                        onDelete = { showDeleteConfirm = sale.id }
                    )
                }
            }
        }
    }

    // Add Dialog
    if (showAddDialog) {
        val isFormValid = selectedProduct != null &&
                salePrice.toDoubleOrNull()?.let { it > 0 } == true &&
                (discountPercent.toIntOrNull()?.let { it in 0..99 } == true) &&
                (stockCount.toIntOrNull()?.let { it > 0 } == true)

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.admin_flash_sale_dialog_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Select product dropdown – ExposedDropdownMenuBox (Material3 canonical)
                    Text(stringResource(R.string.admin_flash_sale_select_product), fontWeight = FontWeight.Medium)
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedProduct?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            placeholder = { Text(stringResource(R.string.admin_flash_sale_select_product)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            if (products.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.admin_flash_sale_no_products), color = TextSecondary) },
                                    onClick = { dropdownExpanded = false }
                                )
                            } else {
                                products.forEach { product ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (product.imageUrl.isNotBlank()) {
                                                    AsyncImage(
                                                        model = ImageRequest.Builder(context)
                                                            .data(product.imageUrl)
                                                            .crossfade(true)
                                                            .build(),
                                                        contentDescription = product.name,
                                                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                }
                                                Column {
                                                    Text(
                                                        product.name,
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        "%,.0f\u0111".format(product.price),
                                                        fontSize = 12.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            selectedProduct = product
                                            salePrice = product.price.toString()
                                            discountPercent =
                                                if (product.originalPrice > 0 && product.price < product.originalPrice) {
                                                    ((1 - product.price / product.originalPrice) * 100).toInt().toString()
                                                } else "20"
                                            stockCount = product.stockCount.toString()
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Sale price
                    OutlinedTextField(
                        value = salePrice,
                        onValueChange = { salePrice = it },
                        label = { Text(stringResource(R.string.admin_flash_sale_sale_price)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                    )

                    // Original price (readOnly, auto-filled from product)
                    if (selectedProduct != null) {
                        OutlinedTextField(
                            value = if (selectedProduct?.originalPrice ?: 0.0 > 0)
                                "%,.0f\u0111".format(selectedProduct?.originalPrice)
                            else "%,.0f\u0111".format(selectedProduct?.price ?: 0.0),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.admin_flash_sale_original_price)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Discount percent
                    OutlinedTextField(
                        value = discountPercent,
                        onValueChange = { discountPercent = it },
                        label = { Text(stringResource(R.string.admin_flash_sale_discount_percent)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )

                    // Stock count
                    OutlinedTextField(
                        value = stockCount,
                        onValueChange = { stockCount = it },
                        label = { Text(stringResource(R.string.admin_flash_sale_stock)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )

                    // Start date
                    Text(stringResource(R.string.admin_flash_sale_start_time), fontWeight = FontWeight.Medium)
                    OutlinedButton(
                        onClick = { showStartDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(sdf.format(startDate.time))
                    }

                    // End date
                    Text(stringResource(R.string.admin_flash_sale_end_time), fontWeight = FontWeight.Medium)
                    OutlinedButton(
                        onClick = { showEndDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(sdf.format(endDate.time))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val product = selectedProduct ?: return@Button
                        val origPrice = product.originalPrice.let { if (it > 0) it else product.price }
                        val sale = com.example.aishoppingassistant.domain.model.FlashSale(
                            productId = product.id,
                            productName = product.name,
                            productImage = product.imageUrl,
                            originalPrice = origPrice,
                            salePrice = salePrice.toDoubleOrNull() ?: product.price,
                            discountPercent = discountPercent.toIntOrNull() ?: 20,
                            stockCount = stockCount.toIntOrNull() ?: product.stockCount,
                            soldCount = 0,
                            startTime = startDate.timeInMillis,
                            endTime = endDate.timeInMillis,
                            isActive = true,
                            createdAt = System.currentTimeMillis()
                        )
                        viewModel.addFlashSale(sale)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                    enabled = isFormValid
                ) {
                    Text(stringResource(R.string.admin_flash_sale_add_product))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(stringResource(R.string.admin_cancel), color = TextSecondary)
                }
            }
        )
    }

    // Date picker dialogs
    if (showStartDatePicker) {
        val dateDialogStateStart = rememberDatePickerState(initialSelectedDateMillis = startDate.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateDialogStateStart.selectedDateMillis?.let { millis ->
                        val cal = java.util.Calendar.getInstance()
                        cal.timeInMillis = millis
                        cal.set(java.util.Calendar.HOUR_OF_DAY, startDate.get(java.util.Calendar.HOUR_OF_DAY))
                        cal.set(java.util.Calendar.MINUTE, startDate.get(java.util.Calendar.MINUTE))
                        startDate = cal
                    }
                    showStartDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text(stringResource(R.string.admin_cancel)) }
            }
        ) {
            DatePicker(state = dateDialogStateStart)
        }
    }

    if (showEndDatePicker) {
        val dateDialogStateEnd = rememberDatePickerState(initialSelectedDateMillis = endDate.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateDialogStateEnd.selectedDateMillis?.let { millis ->
                        val cal = java.util.Calendar.getInstance()
                        cal.timeInMillis = millis
                        cal.set(java.util.Calendar.HOUR_OF_DAY, 23)
                        cal.set(java.util.Calendar.MINUTE, 59)
                        endDate = cal
                    }
                    showEndDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text(stringResource(R.string.admin_cancel)) }
            }
        ) {
            DatePicker(state = dateDialogStateEnd)
        }
    }

    // Delete confirmation
    showDeleteConfirm?.let { saleId ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text(stringResource(R.string.common_confirm)) },
            text = { Text(stringResource(R.string.admin_flash_sale_delete_confirm)) },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteFlashSale(saleId); showDeleteConfirm = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text(stringResource(R.string.admin_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text(stringResource(R.string.admin_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun FlashSaleItemCard(
    sale: com.example.aishoppingassistant.domain.model.FlashSale,
    sdf: java.text.SimpleDateFormat,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = sale.productImage,
                contentDescription = sale.productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(sale.productName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "%,.0f\u0111".format(sale.salePrice),
                        color = ErrorRed, fontWeight = FontWeight.Bold, fontSize = 14.sp
                    )
                    if (sale.originalPrice > sale.salePrice) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "%,.0f\u0111".format(sale.originalPrice),
                            color = TextSecondary, textDecoration = TextDecoration.LineThrough, fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(4.dp), color = ErrorRed.copy(alpha = 0.1f)) {
                        Text(
                            "-${sale.discountPercent}%",
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            color = ErrorRed, fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "${sdf.format(java.util.Date(sale.startTime))} \u2192 ${sdf.format(java.util.Date(sale.endTime))}",
                    fontSize = 11.sp, color = TextSecondary
                )
                Text(
                    stringResource(R.string.admin_flash_sale_sold, sale.soldCount),
                    fontSize = 11.sp,
                    color = if (sale.isActive) SuccessGreen else TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = sale.isActive,
                    onCheckedChange = { onToggleActive() },
                    colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = SuccessGreen)
                )
                Spacer(Modifier.height(4.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// ═══════════════ PROMO BANNER CONTENT ═══════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PromoContent(viewModel: AdminViewModel) {
    val banners by viewModel.banners.collectAsState()
    val isLoading by viewModel.bannerLoading.collectAsState()
    val message by viewModel.message.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<com.example.aishoppingassistant.domain.model.PromoBanner?>(null) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogSubtitle by remember { mutableStateOf("") }
    var dialogImageUrl by remember { mutableStateOf("") }
    var dialogBgColor by remember { mutableStateOf("") }
    var dialogLinkType by remember { mutableStateOf("none") }
    var dialogLinkValue by remember { mutableStateOf("") }
    var dialogOrder by remember { mutableStateOf("0") }
    var linkTypeExpanded by remember { mutableStateOf(false) }

    val linkTypes = listOf("none", "product", "category", "url")

    LaunchedEffect(message) {
        message?.let {
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Quản lý Banner",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    editingBanner = null
                    dialogTitle = ""
                    dialogSubtitle = ""
                    dialogImageUrl = ""
                    dialogBgColor = ""
                    dialogLinkType = "none"
                    dialogLinkValue = ""
                    dialogOrder = "0"
                    showDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Purple700)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Thêm banner")
            }
        }

        Spacer(Modifier.height(20.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Purple700)
            }
        } else if (banners.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Chưa có banner nào. Nhấn \"Thêm banner\" để tạo mới.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(banners, key = { it.id }) { banner ->
                    BannerListItem(
                        banner = banner,
                        onEdit = {
                            editingBanner = banner
                            dialogTitle = banner.title
                            dialogSubtitle = banner.subtitle
                            dialogImageUrl = banner.imageUrl
                            dialogBgColor = banner.backgroundColor
                            dialogLinkType = banner.linkType.ifBlank { "none" }
                            dialogLinkValue = banner.linkValue
                            dialogOrder = banner.order.toString()
                            showDialog = true
                        },
                        onDelete = { viewModel.deleteBanner(banner.id) },
                        onToggleActive = { viewModel.toggleBannerActive(banner.id, !banner.isActive) }
                    )
                }
            }
        }
    }

    // Add/Edit Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingBanner != null) "Sửa Banner" else "Thêm Banner") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = dialogTitle,
                        onValueChange = { dialogTitle = it },
                        label = { Text("Tiêu đề") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dialogSubtitle,
                        onValueChange = { dialogSubtitle = it },
                        label = { Text("Phụ đề") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dialogImageUrl,
                        onValueChange = { dialogImageUrl = it },
                        label = { Text("URL ảnh (tùy chọn)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dialogBgColor,
                        onValueChange = { dialogBgColor = it },
                        label = { Text("Màu nền (hex, tùy chọn)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("#6C5CE7") }
                    )

                    // Link Type Dropdown
                    ExposedDropdownMenuBox(
                        expanded = linkTypeExpanded,
                        onExpandedChange = { linkTypeExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = dialogLinkType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Loại liên kết") },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = linkTypeExpanded) }
                        )
                        ExposedDropdownMenu(
                            expanded = linkTypeExpanded,
                            onDismissRequest = { linkTypeExpanded = false }
                        ) {
                            linkTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        dialogLinkType = type
                                        linkTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = dialogLinkValue,
                        onValueChange = { dialogLinkValue = it },
                        label = { Text("Giá trị liên kết") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text(
                                when {
                                    dialogLinkType == "product" -> "productId"
                                    dialogLinkType == "category" -> "categoryId"
                                    dialogLinkType == "url" -> "https://..."
                                    else -> ""
                                }
                            )
                        }
                    )
                    OutlinedTextField(
                        value = dialogOrder,
                        onValueChange = { dialogOrder = it },
                        label = { Text("Thứ tự") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val banner = com.example.aishoppingassistant.domain.model.PromoBanner(
                            id = editingBanner?.id ?: "",
                            title = dialogTitle,
                            subtitle = dialogSubtitle,
                            imageUrl = dialogImageUrl,
                            backgroundColor = dialogBgColor,
                            linkType = dialogLinkType,
                            linkValue = dialogLinkValue,
                            order = dialogOrder.toIntOrNull() ?: 0,
                            isActive = editingBanner?.isActive ?: true,
                            createdAt = editingBanner?.createdAt ?: System.currentTimeMillis()
                        )
                        if (editingBanner != null) {
                            viewModel.updateBanner(banner)
                        } else {
                            viewModel.addBanner(banner)
                        }
                        showDialog = false
                    },
                    enabled = dialogTitle.isNotBlank() && dialogSubtitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple700)
                ) {
                    Text(if (editingBanner != null) "Cập nhật" else "Thêm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun BannerListItem(
    banner: com.example.aishoppingassistant.domain.model.PromoBanner,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleActive: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Banner preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Purple700, Color(0xFF9B59B6), Purple700)
                        )
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            banner.title,
                            color = White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            banner.subtitle,
                            color = White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Info + Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Thứ tự: ${banner.order}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        if (banner.linkType.isNotBlank() && banner.linkType != "none")
                            "Link: ${banner.linkType} -> ${banner.linkValue}"
                        else "Không có liên kết",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (banner.isActive) "Active" else "Inactive",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (banner.isActive) SuccessGreen else Color.Gray
                    )
                    Switch(
                        checked = banner.isActive,
                        onCheckedChange = { onToggleActive() },
                        colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = SuccessGreen)
                    )
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, null, tint = Purple700, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
