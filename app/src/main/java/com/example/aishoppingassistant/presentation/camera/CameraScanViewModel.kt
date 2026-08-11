package com.example.aishoppingassistant.presentation.camera

import com.example.aishoppingassistant.R
import android.graphics.Bitmap
import android.util.Log
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.BuildConfig
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.repository.ProductRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

data class ProductAnalysis(
    val name: String = "",
    val category: String = "",
    val brand: String = "",
    val keywords: List<String> = emptyList()
)

@HiltViewModel
class CameraScanViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _capturedImage = MutableStateFlow<Bitmap?>(null)
    val capturedImage: StateFlow<Bitmap?> = _capturedImage.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Product>>(emptyList())
    val searchResults: StateFlow<List<Product>> = _searchResults.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    fun captureImage(bitmap: Bitmap) {
        _capturedImage.value = bitmap
        _error.value = null
        _searchResults.value = emptyList()
    }

    fun retake() {
        _capturedImage.value = null
        _searchResults.value = emptyList()
        _error.value = null
    }

    fun clearResults() {
        _searchResults.value = emptyList()
        _error.value = null
    }

    fun analyzeImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _error.value = null
            try {
                val analysis = withContext(Dispatchers.IO) {
                    analyzeWithGemini(bitmap)
                }
                if (analysis.name.isBlank() && analysis.brand.isBlank() && analysis.keywords.isEmpty()) {
                    _error.value = context.getString(R.string.str_không_thể_nhận_diện_20f310)
                    _isAnalyzing.value = false
                    return@launch
                }
                runSearch(analysis)
            } catch (e: Exception) {
                Log.e("CameraScanViewModel", "analyzeImage error", e)
                _error.value = "${context.getString(R.string.str_image_analysis_error)}: ${e.message ?: context.getString(R.string.str_unknown)}"
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    private suspend fun analyzeWithGemini(bitmap: Bitmap): ProductAnalysis {
        val prompt = """
            Analyze this product image and return a JSON object with:
            "name": "product name (in Vietnamese)",
            "category": "product category (e.g., Điện thoại, Thời trang, Mỹ phẩm, Đồ gia dụng, Sách)",
            "brand": "brand name (if visible, otherwise empty string)",
            "keywords": ["keyword1", "keyword2", "keyword3"]
            Respond with JSON only.
        """.trimIndent()

        val response = generativeModel.generateContent(
            content {
                image(bitmap)
                text(prompt)
            }
        )

        val rawText = response.text ?: return ProductAnalysis()
        val jsonText = rawText
            .replace("```json", "")
            .replace("```", "")
            .trim()

        return try {
            val json = JSONObject(jsonText)
            val keywordsArray = json.optJSONArray("keywords")
            val keywords = mutableListOf<String>()
            if (keywordsArray != null) {
                for (i in 0 until keywordsArray.length()) {
                    keywords.add(keywordsArray.optString(i, ""))
                }
            }
            ProductAnalysis(
                name = json.optString("name", ""),
                category = json.optString("category", ""),
                brand = json.optString("brand", ""),
                keywords = keywords.filter { it.isNotBlank() }
            )
        } catch (e: Exception) {
            Log.e("CameraScanViewModel", "JSON parse error: $jsonText", e)
            ProductAnalysis()
        }
    }

    private fun runSearch(analysis: ProductAnalysis) {
        val query = buildSearchQuery(analysis)
        productRepository.searchProducts(query)
            .onEach { products ->
                _searchResults.value = products
                if (products.isEmpty()) {
                    _error.value = context.getString(R.string.str_không_tìm_thấy_sản_5bc1a8)
                }
            }
            .catch { e ->
                _error.value = "${context.getString(R.string.str_search_error)}: ${e.message ?: context.getString(R.string.str_unknown)}"
            }
            .launchIn(viewModelScope)
    }

    private fun buildSearchQuery(analysis: ProductAnalysis): String {
        val parts = mutableListOf<String>()
        if (analysis.name.isNotBlank()) parts.add(analysis.name)
        if (analysis.brand.isNotBlank()) parts.add(analysis.brand)
        parts.addAll(analysis.keywords.take(2))
        val query = parts.joinToString(" ").trim()
        return if (query.isBlank()) analysis.category else query
    }
}
