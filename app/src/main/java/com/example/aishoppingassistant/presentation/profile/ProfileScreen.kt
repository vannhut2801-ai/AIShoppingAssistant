package com.example.aishoppingassistant.presentation.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ProfileMenuItem(
    val title: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit = {},
    onNavigateToOrders: () -> Unit = {},
    onNavigateToWishlist: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToAdmin: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToSavedAddresses: () -> Unit = {},
    onNavigateToPaymentMethods: () -> Unit = {},
    onNavigateToPrivacy: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser

    var userName by remember { mutableStateOf(currentUser?.displayName ?: "") }
    var userEmail by remember { mutableStateOf(currentUser?.email ?: "") }
    var userAvatarUrl by remember { mutableStateOf(currentUser?.photoUrl?.toString() ?: "") }
    var orderCount by remember { mutableIntStateOf(0) }
    var wishlistCount by remember { mutableIntStateOf(0) }
    var reviewCount by remember { mutableIntStateOf(0) }
    var isUploading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val menuItems = listOf(
        ProfileMenuItem(stringResource(R.string.profile_my_orders), Icons.Outlined.Receipt),
        ProfileMenuItem(stringResource(R.string.profile_wishlist), Icons.Outlined.FavoriteBorder),
        ProfileMenuItem(stringResource(R.string.profile_saved_addresses), Icons.Outlined.LocationOn),
        ProfileMenuItem(stringResource(R.string.profile_payment_methods), Icons.Outlined.CreditCard),
        ProfileMenuItem(stringResource(R.string.profile_notifications), Icons.Outlined.Notifications),
        ProfileMenuItem(stringResource(R.string.profile_privacy), Icons.Outlined.Shield),
        ProfileMenuItem(stringResource(R.string.profile_help), Icons.Outlined.HelpOutline),
        ProfileMenuItem(stringResource(R.string.profile_about), Icons.Outlined.Info),
        ProfileMenuItem(stringResource(R.string.profile_logout), Icons.Outlined.Logout)
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            isUploading = true
            scope.launch {
                try {
                    val uid = currentUser?.uid ?: return@launch
                    val storageRef = FirebaseStorage.getInstance().reference
                        .child("avatars/$uid.jpg")
                    storageRef.putFile(selectedUri).await()
                    val downloadUrl = storageRef.downloadUrl.await().toString()

                    // Update FirebaseAuth profile
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setPhotoUri(Uri.parse(downloadUrl))
                        .build()
                    currentUser?.updateProfile(profileUpdates)?.await()

                    // Update Firestore
                    firestore.collection("users").document(uid)
                        .update("avatarUrl", downloadUrl).await()

                    userAvatarUrl = downloadUrl
                    Toast.makeText(context, context.getString(R.string.profile_avatar_updated), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, context.getString(R.string.profile_upload_failed, e.message ?: ""), Toast.LENGTH_SHORT).show()
                } finally {
                    isUploading = false
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val uid = currentUser?.uid
            if (uid != null) {
                val doc = firestore.collection("users").document(uid).get().await()
                if (doc.exists()) {
                    userName = doc.getString("name") ?: currentUser.displayName ?: ""
                    userEmail = doc.getString("email") ?: currentUser.email ?: ""
                    userAvatarUrl = doc.getString("avatarUrl") ?: currentUser.photoUrl?.toString() ?: ""
                    val ids = (doc.get("wishlistIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    wishlistCount = ids.size
                }
            }
        } catch (_: Exception) { }

        try {
            val uid = currentUser?.uid ?: ""
            if (uid.isNotEmpty()) {
                val ordersSnap = firestore.collection("orders")
                    .whereEqualTo("userId", uid)
                    .get()
                    .await()
                orderCount = ordersSnap.documents.size
            }
        } catch (_: Exception) { }

        try {
            val uid = currentUser?.uid ?: ""
            if (uid.isNotEmpty()) {
                val reviewsSnap = firestore.collection("reviews")
                    .whereEqualTo("userId", uid)
                    .get()
                    .await()
                reviewCount = reviewsSnap.documents.size
            }
        } catch (_: Exception) { }
    }

    val isAdmin = currentUser?.email == "admin@gmail.com"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.profile_title),
                        fontWeight = FontWeight.Bold,
                        color = Purple700
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Avatar + Name section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .clickable {
                                imagePickerLauncher.launch("image/*")
                            }
                    ) {
                        if (userAvatarUrl.isNotEmpty()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(userAvatarUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = stringResource(R.string.common_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                shape = CircleShape,
                                color = Purple50
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        if (userName.isNotEmpty()) userName.first().uppercase() else "?",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = Purple700
                                    )
                                }
                            }
                        }
                        if (isUploading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                color = Purple700,
                                strokeWidth = 3.dp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            userName.ifEmpty { "User" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onNavigateToEditProfile,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.profile_edit),
                                tint = Purple700,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        userEmail.ifEmpty { "email@example.com" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stats row
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Purple50)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(orderCount.toString(), stringResource(R.string.profile_stats_orders))
                        StatItem(wishlistCount.toString(), stringResource(R.string.profile_stats_wishlist))
                        StatItem(reviewCount.toString(), stringResource(R.string.profile_stats_reviews))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Settings list
            items(menuItems.size) { index ->
                val item = menuItems[index]
                ListItem(
                    headlineContent = {
                        Text(
                            item.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (index == menuItems.size - 1) Error else OnSurface
                        )
                    },
                    leadingContent = {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = if (index == menuItems.size - 1) Error else Purple700,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    trailingContent = {
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.clickable {
                        when (index) {
                            0 -> onNavigateToOrders()
                            1 -> onNavigateToWishlist()
                            2 -> onNavigateToSavedAddresses()
                            3 -> onNavigateToPaymentMethods()
                            4 -> onNavigateToNotifications()
                            5 -> onNavigateToPrivacy()
                            6 -> onNavigateToHelp()
                            7 -> onNavigateToAbout()
                            8 -> onLogout()
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
            }

            // Admin Panel entry (admin only)
            if (isAdmin) {
                item {
                    ListItem(
                        headlineContent = {
                            Text(stringResource(R.string.admin_title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Purple700)
                        },
                        leadingContent = {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Purple700, modifier = Modifier.size(24.dp))
                        },
                        trailingContent = {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        modifier = Modifier.clickable { onNavigateToAdmin() }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                }
            }
        }
    }
}

@Composable
private fun StatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            count,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Purple700
        )
        Text(label, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
    }
}
