package com.example.aishoppingassistant.presentation.main

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.core.os.LocaleListCompat
import coil.compose.AsyncImage
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.navigation.Screen
import com.example.aishoppingassistant.presentation.auth.AuthActivity
import com.example.aishoppingassistant.presentation.auth.AuthState
import com.example.aishoppingassistant.presentation.auth.AuthViewModel
import com.example.aishoppingassistant.presentation.camera.CameraScanScreen
import com.example.aishoppingassistant.presentation.cart.CartScreen
import com.example.aishoppingassistant.presentation.categories.CategoryScreen
import com.example.aishoppingassistant.presentation.categories.CategoryProductsScreen
import com.example.aishoppingassistant.presentation.chat.ChatScreen
import com.example.aishoppingassistant.presentation.explore.ExploreScreen
import com.example.aishoppingassistant.presentation.chatbot.ChatBotScreen
import com.example.aishoppingassistant.presentation.checkout.CheckoutScreen
import com.example.aishoppingassistant.presentation.checkout.CheckoutViewModel
import com.example.aishoppingassistant.presentation.checkout.PaymentProcessingScreen
import com.example.aishoppingassistant.presentation.checkout.PaymentViewModel
import com.example.aishoppingassistant.presentation.coupon.CouponScreen
import com.example.aishoppingassistant.presentation.home.HomeScreen
import com.example.aishoppingassistant.presentation.home.HomeViewModel
import com.example.aishoppingassistant.presentation.search.SearchScreen
import com.example.aishoppingassistant.domain.model.CartItem
import com.example.aishoppingassistant.presentation.map.MapScreen
import com.example.aishoppingassistant.presentation.orders.OrderDetailScreen
import com.example.aishoppingassistant.presentation.orders.OrdersScreen
import com.example.aishoppingassistant.presentation.profile.EditProfileScreen
import com.example.aishoppingassistant.presentation.profile.ProfileScreen
import com.example.aishoppingassistant.presentation.profile.SavedAddressesScreen
import com.example.aishoppingassistant.presentation.profile.PaymentMethodsScreen
import com.example.aishoppingassistant.presentation.profile.PrivacyScreen
import com.example.aishoppingassistant.presentation.profile.HelpScreen
import com.example.aishoppingassistant.presentation.profile.AboutScreen
import com.example.aishoppingassistant.presentation.admin.AdminScreen
import com.example.aishoppingassistant.presentation.notification.NotificationScreen
import com.example.aishoppingassistant.presentation.wishlist.WishlistScreen
import com.example.aishoppingassistant.presentation.settings.SettingsScreen
import com.example.aishoppingassistant.presentation.productdetail.ProductDetailScreen
import com.example.aishoppingassistant.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val language = prefs.getString("language", "en") ?: "en"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
        super.onCreate(savedInstanceState)
        val darkMode = prefs.getBoolean("dark_mode", false)
        setContent {
            AIShoppingTheme(darkTheme = darkMode) {
                val authState by authViewModel.authState.collectAsState()
                var showCamera by remember { mutableStateOf(false) }

                LaunchedEffect(authState) {
                    if (authState is AuthState.Unauthenticated) {
                        startActivity(Intent(this@MainActivity, AuthActivity::class.java))
                        finish()
                    }
                }

                if (authState !is AuthState.Authenticated) {
                    Box(modifier = Modifier)
                    return@AIShoppingTheme
                }

                MainScreen(
                    onScanProduct = { showCamera = true },
                    onLogout = {
                        authViewModel.logout()
                    }
                )

                if (showCamera) {
                    CameraScanScreen(
                        onProductClick = { showCamera = false },
                        onBackClick = { showCamera = false }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onScanProduct: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var productDetailId by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showWishlist by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showOrderDetail by remember { mutableStateOf<String?>(null) }
    var showPaymentProcessing by remember { mutableStateOf(false) }
    var pendingOrderData by remember { mutableStateOf<Triple<List<CartItem>, String, String>?>(null) }
    var showCart by remember { mutableStateOf(false) }
    var showCheckout by remember { mutableStateOf(false) }
    var checkoutCartItems by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var showExplore by remember { mutableStateOf(false) }
    var showChatBot by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }
    var showSavedAddresses by remember { mutableStateOf(false) }
    var showPaymentMethods by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showMap by remember { mutableStateOf(false) }
    var showChat by remember { mutableStateOf(false) }
    var showCoupon by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showAllCategories by remember { mutableStateOf(false) }
    var showAllRecommendations by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    val adminViewModel: com.example.aishoppingassistant.presentation.admin.AdminViewModel = hiltViewModel()
    val isAdmin by adminViewModel.isAdminFlow.collectAsState()
    val paymentViewModel: PaymentViewModel = hiltViewModel()
    val context = LocalContext.current
    val userName = remember { FirebaseAuth.getInstance().currentUser?.displayName ?: "User" }

    // Get cart count for badge
    val homeViewModel: HomeViewModel = hiltViewModel()
    val cartCount by homeViewModel.cartCount.collectAsState()
    val allFeaturedProducts by homeViewModel.featuredProducts.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Tab 0: Home
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_home),
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Purple700,
                        selectedTextColor = Purple700,
                        unselectedIconColor = OnSurfaceVariant,
                        unselectedTextColor = OnSurfaceVariant,
                        indicatorColor = Purple50
                    )
                )
                // Tab 1: Explore
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == 1) Icons.Filled.Explore else Icons.Outlined.Explore,
                            contentDescription = "Explore"
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_explore),
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Purple700,
                        selectedTextColor = Purple700,
                        unselectedIconColor = OnSurfaceVariant,
                        unselectedTextColor = OnSurfaceVariant,
                        indicatorColor = Purple50
                    )
                )
                // Tab 2: Cart (with badge)
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = {
                        currentTab = 2
                        showCart = true
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = RedBadge,
                                        contentColor = White
                                    ) {
                                        Text("$cartCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentTab == 2) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                                contentDescription = "Cart"
                            )
                        }
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_cart),
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Purple700,
                        selectedTextColor = Purple700,
                        unselectedIconColor = OnSurfaceVariant,
                        unselectedTextColor = OnSurfaceVariant,
                        indicatorColor = Purple50
                    )
                )
                // Tab 3: Orders
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == 3) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong,
                            contentDescription = "Orders"
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_orders),
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 3) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Purple700,
                        selectedTextColor = Purple700,
                        unselectedIconColor = OnSurfaceVariant,
                        unselectedTextColor = OnSurfaceVariant,
                        indicatorColor = Purple50
                    )
                )
                // Tab 4: Profile
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { currentTab = 4 },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == 4) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile"
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_profile),
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == 4) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Purple700,
                        selectedTextColor = Purple700,
                        unselectedIconColor = OnSurfaceVariant,
                        unselectedTextColor = OnSurfaceVariant,
                        indicatorColor = Purple50
                    )
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    slideInHorizontally(
                        animationSpec = tween(300),
                        initialOffsetX = { fullWidth -> direction * fullWidth / 4 }
                    ) + fadeIn(animationSpec = tween(300)) togetherWith
                    slideOutHorizontally(
                        animationSpec = tween(300),
                        targetOffsetX = { fullWidth -> -direction * fullWidth / 4 }
                    ) + fadeOut(animationSpec = tween(150))
                },
                label = "TabContent"
            ) { tab ->
                when (tab) {
                    0 -> HomeScreen(
                        userName = userName,
                        onNavigateToChat = { showChatBot = true },
                        onNavigateToCategory = { query ->
                            currentTab = 1
                        },
                        onProductClick = { productId ->
                            productDetailId = productId
                        },
                        onScanProduct = onScanProduct,
                        onNearbyStores = {
                            showMap = true
                        },
                        onNavigateToOrders = { currentTab = 3 },
                        onNavigateToWishlist = {
                            showWishlist = true
                        },
                        onNavigateToSettings = {
                            showSettings = true
                        },
                        onNavigateToHelp = {
                            showHelp = true
                        },
                        onNavigateToCoupons = {
                            showCoupon = true
                        },
                        onSearchClick = { showSearch = true },
                        onViewAllCategories = { showAllCategories = true },
                        onViewAllRecommendations = { showAllRecommendations = true }
                    )
                    1 -> ExploreScreen(
                        onCategoryClick = { selectedCategory = it },
                        onProductClick = { productDetailId = it },
                        onSearchClick = { showSearch = true },
                        onCameraClick = { /* TODO: mở camera search */ }
                    )
                    2 -> Box(modifier = Modifier) // Cart handled via overlay
                    3 -> OrdersScreen(onProductClick = { }, onBackClick = { }, onOrderClick = { showOrderDetail = it })
                    4 -> ProfileScreen(
                        onLogout = onLogout,
                        onNavigateToOrders = { currentTab = 3 },
                        onNavigateToWishlist = { showWishlist = true },
                        onNavigateToSettings = { showSettings = true },
                        onNavigateToAdmin = { showAdmin = true },
                        onNavigateToNotifications = { showNotifications = true },
                        onNavigateToSavedAddresses = { showSavedAddresses = true },
                        onNavigateToPaymentMethods = { showPaymentMethods = true },
                        onNavigateToPrivacy = { showPrivacy = true },
                        onNavigateToHelp = { showHelp = true },
                        onNavigateToAbout = { showAbout = true },
                        onNavigateToEditProfile = { showEditProfile = true }
                    )
                }
            }
        }
    }

    // Product detail overlay
    if (productDetailId != null) {
        ProductDetailScreen(
            productId = productDetailId!!,
            onBackClick = { productDetailId = null },
            onChatClick = { showChat = true },
            onProductClick = { newId -> productDetailId = newId }
        )
    }

    // Category products overlay
    if (selectedCategory != null) {
        CategoryProductsScreen(
            category = selectedCategory!!,
            onProductClick = { productId ->
                selectedCategory = null
                productDetailId = productId
            },
            onBackClick = { selectedCategory = null }
        )
    }

    // Wishlist overlay
    if (showWishlist) {
        WishlistScreen(
            onBackClick = { showWishlist = false },
            onProductClick = { productId ->
                showWishlist = false
                productDetailId = productId
            }
        )
    }

    // Settings overlay
    if (showSettings) {
        SettingsScreen(
            onBackClick = { showSettings = false },
            onLogout = onLogout,
            onNavigateToPrivacy = { showPrivacy = true },
            onNavigateToHelp = { showHelp = true },
            onNavigateToAbout = { showAbout = true }
        )
    }

    // Order detail overlay
    if (showOrderDetail != null) {
        OrderDetailScreen(
            orderId = showOrderDetail!!,
            onBackClick = { showOrderDetail = null }
        )
    }

    // ChatBot overlay (FAB integration) — TopAppBar with back button
    if (showChatBot) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.main_ai_chat_title), fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = { showChatBot = false }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                ChatBotScreen(onBackClick = { showChatBot = false })
            }
        }
    }

    // Admin overlay (from Profile)
    if (showAdmin) {
        AdminScreen(
            onNavigateToProfile = {
                showAdmin = false
                currentTab = 4
            },
            onNavigateToEditProfile = {
                showAdmin = false
                showEditProfile = true
            },
            onSignOut = {
                showAdmin = false
                onLogout()
            }
        )
    }

    // Notifications overlay (from Profile)
    if (showNotifications) {
        NotificationScreen(
            onBackClick = { showNotifications = false },
            onOrderClick = { orderId ->
                showNotifications = false
                showOrderDetail = orderId
            }
        )
    }

    // Saved Addresses overlay (from Profile)
    if (showSavedAddresses) {
        SavedAddressesScreen(
            onBackClick = { showSavedAddresses = false }
        )
    }

    // Payment Methods overlay (from Profile)
    if (showPaymentMethods) {
        PaymentMethodsScreen(
            onBackClick = { showPaymentMethods = false }
        )
    }

    // Privacy overlay (from Profile)
    if (showPrivacy) {
        PrivacyScreen(
            onBackClick = { showPrivacy = false }
        )
    }

    // Help overlay (from Profile)
    if (showHelp) {
        HelpScreen(
            onBackClick = { showHelp = false }
        )
    }

    // About overlay (from Profile)
    if (showAbout) {
        AboutScreen(
            onBackClick = { showAbout = false }
        )
    }

    // Map overlay (from Nearby Stores)
    if (showMap) {
        MapScreen(
            onBackClick = { showMap = false }
        )
    }

    // Edit Profile overlay (from Profile)
    if (showEditProfile) {
        EditProfileScreen(
            onBackClick = { showEditProfile = false }
        )
    }

    // Chat overlay (from ProductDetail)
    if (showChat) {
        ChatScreen(
            userId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
            isAdmin = false,
            onBackClick = { showChat = false }
        )
    }

    // Coupon overlay (from HomeScreen Deals quick tool)
    if (showCoupon) {
        CouponScreen(
            userId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
            onBack = { showCoupon = false }
        )
    }

    // Search overlay (from HomeScreen)
    if (showSearch) {
        SearchScreen(
            onProductClick = { productId ->
                showSearch = false
                productDetailId = productId
            },
            onBackClick = { showSearch = false }
        )
    }

    // All Categories overlay (from HomeScreen "Xem tất cả" in Danh mục)
    if (showAllCategories) {
        CategoryScreen(
            onCategoryClick = { category ->
                showAllCategories = false
                selectedCategory = category
            },
            onBackClick = { showAllCategories = false }
        )
    }

    // All Recommendations overlay (from HomeScreen "Xem tất cả" in Dành riêng cho bạn)
    if (showAllRecommendations) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(R.string.home_featured_for_you),
                            fontWeight = FontWeight.Bold,
                            color = Purple700
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { showAllRecommendations = false }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Purple700
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = White
                    )
                )
            },
            containerColor = Background
        ) { padding ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(allFeaturedProducts, key = { it.id }) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAllRecommendations = false
                                productDetailId = product.id
                            },
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = White)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            ) {
                                AsyncImage(
                                    model = product.imageUrls.firstOrNull() ?: product.imageUrl,
                                    contentDescription = product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (product.discountPercent > 0) {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFFF6D00)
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
                            }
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        stringResource(R.string.category_products_price_format).format(product.price),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Purple700
                                    )
                                    if (product.oldPrice > product.price) {
                                        Text(
                                            stringResource(R.string.category_products_price_format).format(product.oldPrice),
                                            style = MaterialTheme.typography.labelSmall,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Cart overlay
    if (showCart) {
        CartScreen(
            onCheckoutClick = {
                showCart = false
                showCheckout = true
            },
            onProductClick = { productId ->
                showCart = false
                productDetailId = productId
            },
            onBack = { showCart = false }
        )
    }

    // Checkout overlay
    if (showCheckout) {
        val checkoutViewModel: CheckoutViewModel = hiltViewModel()
        CheckoutScreen(
            onPlaceOrder = {
                showCheckout = false
                currentTab = 3
            },
            onBack = {
                showCheckout = false
                showCart = true
            },
            onEditCart = {
                showCheckout = false
                showCart = true
            },
            onStartPayment = { method ->
                // MoMo / ZaloPay -> mở màn hình chọn & thực hiện thanh toán thật
                paymentViewModel.reset()
                showCheckout = false
                showPaymentProcessing = true
            }
        )
    }

    // Payment processing overlay (real payment: COD / MoMo / ZaloPay)
    if (showPaymentProcessing) {
        val checkoutViewModel: CheckoutViewModel = hiltViewModel()
        val checkoutTotal by checkoutViewModel.total.collectAsState()
        PaymentProcessingScreen(
            totalAmount = checkoutTotal.toLong(),
            viewModel = paymentViewModel,
            onPaymentComplete = { method, orderId ->
                showPaymentProcessing = false
                val items = checkoutViewModel.cartItems.value
                val address = checkoutViewModel.selectedAddress.value
                val fullAddress = if (address != null) {
                    "${address.street}, ${address.district}, ${address.city}"
                } else {
                    ""
                }
                checkoutViewModel.placeOrderWithData(items, fullAddress, method, orderId)
                currentTab = 3
            },
            onBack = {
                showPaymentProcessing = false
                showCheckout = true
            }
        )
    }
}
