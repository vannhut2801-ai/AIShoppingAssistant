package com.example.aishoppingassistant.presentation.profile

import com.example.aishoppingassistant.R
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.aishoppingassistant.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.ui.res.stringResource

data class PaymentMethod(
    val id: String = "",
    val type: String = "",  // "COD", "CreditCard", "Momo", "ZaloPay"
    val cardNumber: String = "",
    val cardHolder: String = "",
    val expiryDate: String = "",
    val isDefault: Boolean = false
)

@Composable
private fun defaultPaymentMethods() = listOf(
    PaymentMethod(id = "cod", type = "COD", cardNumber = "", cardHolder = stringResource(R.string.payment_cod_desc), expiryDate = "", isDefault = false),
    PaymentMethod(id = "momo", type = "Momo", cardNumber = "", cardHolder = stringResource(R.string.payment_momo_desc), expiryDate = "", isDefault = false),
    PaymentMethod(id = "zalopay", type = "ZaloPay", cardNumber = "", cardHolder = stringResource(R.string.payment_zalopay_desc), expiryDate = "", isDefault = false)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser
    val scope = rememberCoroutineScope()

    var creditCards by remember { mutableStateOf<List<PaymentMethod>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<PaymentMethod?>(null) }

    suspend fun loadCards() {
        try {
            val uid = currentUser?.uid ?: return
            val snap = firestore.collection("users").document(uid)
                .collection("paymentMethods").get().await()
            creditCards = snap.documents.mapNotNull { doc ->
                doc.toObject(PaymentMethod::class.java)?.copy(id = doc.id)
            }
        } catch (_: Exception) { } finally { isLoading = false }
    }

    LaunchedEffect(Unit) { loadCards() }
    val defaultMethods = defaultPaymentMethods()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.payment_methods_screen_title), fontWeight = FontWeight.Bold, color = Purple700) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        editingCard = null
                        showAddDialog = true
                    }) {
                        Icon(Icons.Filled.Add, stringResource(R.string.payment_add_card), tint = Purple700)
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
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Purple700
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Default payment methods (COD, Momo, ZaloPay)
                        item {
                            Text(
                                stringResource(R.string.str_phương_thức_có_sẵn_44c52b),
                                style = MaterialTheme.typography.labelLarge,
                                color = Purple700,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        items(defaultMethods) { method ->
                            DefaultPaymentCard(method = method)
                        }

                        // Credit cards
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.str_thẻ_tín_dụng_ghi_56f907),
                                style = MaterialTheme.typography.labelLarge,
                                color = Purple700,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        if (creditCards.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Purple50)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Filled.CreditCardOff,
                                            contentDescription = null,
                                            tint = Purple200,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            stringResource(R.string.str_chưa_có_thẻ_nào_1f7755),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        items(creditCards, key = { it.id }) { card ->
                            val deleteOkMsg = stringResource(R.string.str_đã_xoá_thẻ_2d9403)
                            val deleteFailMsg = stringResource(R.string.str_xoá_thất_bại_a0836d)
                            CreditCardItem(
                                card = card,
                                onEdit = {
                                    editingCard = card
                                    showAddDialog = true
                                },
                                onDelete = {
                                    scope.launch {
                                        try {
                                            val uid = currentUser?.uid ?: return@launch
                                            firestore.collection("users").document(uid)
                                                .collection("paymentMethods").document(card.id)
                                                .delete().await()
                                            loadCards()
                                            Toast.makeText(context, deleteOkMsg, Toast.LENGTH_SHORT).show()
                                        } catch (_: Exception) {
                                            Toast.makeText(context, deleteFailMsg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val saveOkMsg = stringResource(R.string.str_đã_lưu_thẻ_a00411)
        val saveFailMsg = stringResource(R.string.str_lưu_thất_bại_3bc4e5)
        CreditCardDialog(
            existingCard = editingCard,
            onDismiss = { showAddDialog = false },
            onSave = { card ->
                scope.launch {
                    try {
                        val uid = currentUser?.uid ?: return@launch
                        val data = hashMapOf(
                            "type" to "CreditCard",
                            "cardNumber" to card.cardNumber,
                            "cardHolder" to card.cardHolder,
                            "expiryDate" to card.expiryDate,
                            "isDefault" to card.isDefault
                        )
                        if (editingCard != null) {
                            firestore.collection("users").document(uid)
                                .collection("paymentMethods").document(editingCard!!.id)
                                .set(data).await()
                        } else {
                            firestore.collection("users").document(uid)
                                .collection("paymentMethods").add(data).await()
                        }
                        showAddDialog = false
                        loadCards()
                        Toast.makeText(context, saveOkMsg, Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(context, saveFailMsg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
private fun DefaultPaymentCard(method: PaymentMethod) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when (method.type) {
                "COD" -> Icons.Filled.LocalShipping
                "Momo" -> Icons.Filled.AccountBalanceWallet
                "ZaloPay" -> Icons.Filled.AccountBalanceWallet
                else -> Icons.Filled.Payment
            }
            Icon(
                icon,
                contentDescription = null,
                tint = Purple700,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    method.type,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OnSurface
                )
                Text(
                    method.cardHolder,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = Success,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CreditCardItem(
    card: PaymentMethod,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Purple700)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CreditCard, contentDescription = null, tint = White, modifier = Modifier.size(28.dp))
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Edit, stringResource(R.string.common_edit), tint = White, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.str_xoá_d97032), tint = Error, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "**** **** **** ${card.cardNumber.takeLast(4)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(card.cardHolder, style = MaterialTheme.typography.bodySmall, color = White.copy(alpha = 0.8f))
                Text(card.expiryDate, style = MaterialTheme.typography.bodySmall, color = White.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun CreditCardDialog(
    existingCard: PaymentMethod?,
    onDismiss: () -> Unit,
    onSave: (PaymentMethod) -> Unit
) {
    var cardNumber by remember { mutableStateOf(existingCard?.cardNumber ?: "") }
    var cardHolder by remember { mutableStateOf(existingCard?.cardHolder ?: "") }
    var expiryDate by remember { mutableStateOf(existingCard?.expiryDate ?: "") }
    var isDefault by remember { mutableStateOf(existingCard?.isDefault ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (existingCard != null) stringResource(R.string.payment_edit_card) else "Thêm thẻ mới",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Purple700
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { if (it.length <= 19) cardNumber = it },
                    label = { Text(stringResource(R.string.payment_card_number_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = cardHolder,
                    onValueChange = { cardHolder = it },
                    label = { Text(stringResource(R.string.payment_card_holder_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text(stringResource(R.string.payment_expiry_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isDefault,
                        onCheckedChange = { isDefault = it },
                        colors = CheckboxDefaults.colors(checkedColor = Purple700)
                    )
                    Text(stringResource(R.string.payment_set_default), style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.saved_addresses_cancel_btn), color = OnSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (cardNumber.isNotBlank() && cardHolder.isNotBlank()) {
                                onSave(
                                    PaymentMethod(
                                        id = existingCard?.id ?: "",
                                        type = "CreditCard",
                                        cardNumber = cardNumber,
                                        cardHolder = cardHolder,
                                        expiryDate = expiryDate,
                                        isDefault = isDefault
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Purple700)
                    ) {
                        Text(stringResource(R.string.payment_save_btn))
                    }
                }
            }
        }
    }
}
