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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.aishoppingassistant.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.ui.res.stringResource

data class SavedAddress(
    val id: String = "",
    val label: String = "",
    val fullName: String = "",
    val phone: String = "",
    val street: String = "",
    val city: String = "",
    val district: String = "",
    val isDefault: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedAddressesScreen(
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser
    val scope = rememberCoroutineScope()

    var addresses by remember { mutableStateOf<List<SavedAddress>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<SavedAddress?>(null) }

    suspend fun loadAddresses() {
        try {
            val uid = currentUser?.uid ?: return
            val snap = firestore.collection("users").document(uid)
                .collection("addresses").get().await()
            addresses = snap.documents.mapNotNull { doc ->
                doc.toObject(SavedAddress::class.java)?.copy(id = doc.id)
            }
        } catch (_: Exception) { } finally { isLoading = false }
    }

    LaunchedEffect(Unit) { loadAddresses() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.saved_addresses_screen_title), fontWeight = FontWeight.Bold, color = Purple700) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        editingAddress = null
                        showAddDialog = true
                    }) {
                        Icon(Icons.Filled.Add, stringResource(R.string.addresses_add), tint = Purple700)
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
                addresses.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.LocationOff,
                            contentDescription = null,
                            tint = Purple200,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            stringResource(R.string.str_chưa_có_địa_chỉ_c4a48a),
                            style = MaterialTheme.typography.bodyLarge,
                            color = OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(addresses, key = { it.id }) { address ->
                            val deleteOkMsg = stringResource(R.string.str_đã_xoá_địa_chỉ_c9af5e)
                            val deleteFailMsg = stringResource(R.string.str_xoá_thất_bại_a0836d)
                            AddressCard(
                                address = address,
                                onEdit = {
                                    editingAddress = address
                                    showAddDialog = true
                                },
                                onDelete = {
                                    scope.launch {
                                        try {
                                            val uid = currentUser?.uid ?: return@launch
                                            firestore.collection("users").document(uid)
                                                .collection("addresses").document(address.id)
                                                .delete().await()
                                            loadAddresses()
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
        val saveOkMsg = stringResource(R.string.str_đã_lưu_địa_chỉ_b91a7e)
        val saveFailMsg = stringResource(R.string.str_lưu_thất_bại_3bc4e5)
        AddressDialog(
            existingAddress = editingAddress,
            onDismiss = { showAddDialog = false },
            onSave = { address ->
                scope.launch {
                    try {
                        val uid = currentUser?.uid ?: return@launch
                        val data = hashMapOf(
                            "label" to address.label,
                            "fullName" to address.fullName,
                            "phone" to address.phone,
                            "street" to address.street,
                            "city" to address.city,
                            "district" to address.district,
                            "isDefault" to address.isDefault
                        )
                        if (editingAddress != null) {
                            firestore.collection("users").document(uid)
                                .collection("addresses").document(editingAddress!!.id)
                                .set(data).await()
                        } else {
                            firestore.collection("users").document(uid)
                                .collection("addresses").add(data).await()
                        }
                        showAddDialog = false
                        loadAddresses()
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
private fun AddressCard(
    address: SavedAddress,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Purple700,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        address.label.ifEmpty { stringResource(R.string.saved_addresses_address) },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                    if (address.isDefault) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Purple50
                        ) {
                            Text(stringResource(R.string.checkout_default_label),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Purple700
                            )
                        }
                    }
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Edit, stringResource(R.string.common_edit), tint = Purple700, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.str_xoá_d97032), tint = Error, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                address.fullName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OnSurface
            )
            Text(
                address.phone,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
            Text(
                "${address.street}, ${address.district}, ${address.city}",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddressDialog(
    existingAddress: SavedAddress?,
    onDismiss: () -> Unit,
    onSave: (SavedAddress) -> Unit
) {
    var label by remember { mutableStateOf(existingAddress?.label ?: "") }
    var fullName by remember { mutableStateOf(existingAddress?.fullName ?: "") }
    var phone by remember { mutableStateOf(existingAddress?.phone ?: "") }
    var street by remember { mutableStateOf(existingAddress?.street ?: "") }
    var city by remember { mutableStateOf(existingAddress?.city ?: "") }
    var district by remember { mutableStateOf(existingAddress?.district ?: "") }
    var isDefault by remember { mutableStateOf(existingAddress?.isDefault ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    if (existingAddress != null) stringResource(R.string.addresses_edit) else stringResource(R.string.checkout_add_address_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Purple700
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.saved_addresses_label_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(stringResource(R.string.saved_addresses_full_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.saved_addresses_phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text(stringResource(R.string.saved_addresses_address)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text(stringResource(R.string.saved_addresses_district)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text(stringResource(R.string.saved_addresses_city_province)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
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
                    Text(stringResource(R.string.saved_addresses_set_default), style = MaterialTheme.typography.bodyMedium)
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
                            if (fullName.isNotBlank() && phone.isNotBlank() && street.isNotBlank()) {
                                onSave(
                                    SavedAddress(
                                        id = existingAddress?.id ?: "",
                                        label = label,
                                        fullName = fullName,
                                        phone = phone,
                                        street = street,
                                        city = city,
                                        district = district,
                                        isDefault = isDefault
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Purple700)
                    ) {
                        Text(stringResource(R.string.saved_addresses_save_btn))
                    }
                }
            }
        }
    }
}
