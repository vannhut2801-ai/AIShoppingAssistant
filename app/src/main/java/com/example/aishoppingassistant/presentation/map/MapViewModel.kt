package com.example.aishoppingassistant.presentation.map

import com.example.aishoppingassistant.R
import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class StoreLocation(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double
)

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _stores = MutableStateFlow<List<StoreLocation>>(emptyList())
    val stores = _stores.asStateFlow()

    private val _selectedStore = MutableStateFlow<StoreLocation?>(null)
    val selectedStore = _selectedStore.asStateFlow()

    init {
        // Mock data - replace with API call
        _stores.value = listOf(
            StoreLocation("1", context.getString(R.string.store_district_1ận_1_e32e69), context.getString(R.string.store_addr_district_1ễn_huệ_q1_ad84e5), 10.7757, 106.7004, 1.2),
            StoreLocation("2", context.getString(R.string.store_district_1ận_7_2fc96d), context.getString(R.string.store_addr_district_7ễn_thị_thập_5f5ea2), 10.7342, 106.7206, 3.5),
            StoreLocation("3", context.getString(R.string.store_binh_thanhủ_đức_0967b8), context.getString(R.string.str_789_võ_văn_ngân_c48731), 10.8509, 106.7707, 7.8),
            StoreLocation("4", context.getString(R.string.store_binh_thanhình_thạnh_848a0a), context.getString(R.string.str_321_xô_viết_nghệ_f73e8d), 10.8017, 106.7103, 5.2)
        )
    }

    fun selectStore(store: StoreLocation) {
        _selectedStore.value = store
    }
}
