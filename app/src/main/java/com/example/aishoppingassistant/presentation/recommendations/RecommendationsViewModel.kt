package com.example.aishoppingassistant.presentation.recommendations

import com.example.aishoppingassistant.R
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.usecase.GetRecommendationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getRecommendationsUseCase: GetRecommendationsUseCase
) : ViewModel() {

    private val _recommendations = MutableStateFlow<String?>(null)
    val recommendations = _recommendations.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun loadRecommendations(category: String = context.getString(R.string.str_phổ_biến_73d874)) {
        viewModelScope.launch {
            _isLoading.value = true
            getRecommendationsUseCase(category)
                .onSuccess { _recommendations.value = it.reply }
                .onFailure { _recommendations.value = context.getString(R.string.str_không_thể_tải_gợi_b69c95) }
            _isLoading.value = false
        }
    }
}
