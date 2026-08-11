package com.example.aishoppingassistant.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onProductClick: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val showFilter by viewModel.showFilter.collectAsState()
    val noResults by viewModel.noResults.collectAsState()
    val minPrice by viewModel.minPrice.collectAsState()
    val maxPrice by viewModel.maxPrice.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(SurfaceGray)) {
        // Search Bar Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onQueryChange(it) },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tìm kiếm sản phẩm...", fontSize = 14.sp) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple700,
                    unfocusedBorderColor = OnSurfaceVariant
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.onSearchSubmit(searchQuery) }),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onClearQuery() }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                }
            )
            IconButton(onClick = { viewModel.toggleFilter() }) {
                Icon(
                    Icons.Default.FilterList,
                    contentDescription = "Filter",
                    tint = if (showFilter) Purple700 else OnSurfaceVariant
                )
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Purple700, modifier = Modifier.size(32.dp))
            }
        }

        if (isSearching) {
            // Sort bar
            if (searchResults.isNotEmpty()) {
                SortBar(sortBy) { viewModel.onFilterChanged(minPrice, maxPrice, selectedCategory, it) }
            }

            if (noResults) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SearchOff, contentDescription = null,
                            modifier = Modifier.size(64.dp), tint = OnSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Không tìm thấy kết quả", color = OnSurface, fontSize = 16.sp)
                    }
                }
            } else {
                // Results Grid 2 columns
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(searchResults, key = { it.id }) { product ->
                        ProductGridCard(product, onClick = { onProductClick(product.id) })
                    }
                }
            }
        } else {
            // Idle state: Recent + Trending
            RecentAndTrendingSection(
                recentSearches = recentSearches,
                onRecentClick = { viewModel.onSearchSubmit(it) },
                onClearRecent = { viewModel.clearRecentSearches() },
                onTrendingClick = { viewModel.onSearchSubmit(it) }
            )
        }
    }

    // Filter Bottom Sheet
    if (showFilter) {
        FilterBottomSheet(
            minPrice = minPrice,
            maxPrice = maxPrice,
            selectedCategory = selectedCategory,
            selectedSort = sortBy,
            onApply = { min, max, cat, sort ->
                viewModel.onFilterChanged(min, max, cat, sort)
            },
            onDismiss = { viewModel.toggleFilter() }
        )
    }
}

@Composable
private fun SortBar(currentSort: SearchViewModel.SortBy, onSortChange: (SearchViewModel.SortBy) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Sắp xếp: ", fontSize = 13.sp, color = OnSurface)
        Box {
            Text(
                currentSort.labelVi,
                modifier = Modifier.clickable { expanded = true }.padding(4.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Purple700
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                SearchViewModel.SortBy.entries.forEach { sort ->
                    DropdownMenuItem(
                        text = { Text(sort.labelVi) },
                        onClick = { onSortChange(sort); expanded = false }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RecentAndTrendingSection(
    recentSearches: List<String>,
    onRecentClick: (String) -> Unit,
    onClearRecent: () -> Unit,
    onTrendingClick: (String) -> Unit
) {
    val trending = listOf("Áo sơ mi", "Đồng hồ", "Túi xách", "Giày sneaker")

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Recent searches
        if (recentSearches.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tìm kiếm gần đây", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onClearRecent) {
                    Text("Xóa tất cả", color = Purple700, fontSize = 13.sp)
                }
            }
            recentSearches.forEach { query ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRecentClick(query) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = OnSurfaceVariant)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(query, fontSize = 14.sp, color = OnSurface)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Trending
        Text("Xu hướng tìm kiếm", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            trending.forEach { term ->
                AssistChip(
                    onClick = { onTrendingClick(term) },
                    label = { Text("🔥 $term", fontSize = 13.sp) },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ProductGridCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(product.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    product.name,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    formatVND(product.price),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = RedBadge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    minPrice: String,
    maxPrice: String,
    selectedCategory: String,
    selectedSort: SearchViewModel.SortBy,
    onApply: (String, String, String, SearchViewModel.SortBy) -> Unit,
    onDismiss: () -> Unit
) {
    var localMin by remember(minPrice) { mutableStateOf(minPrice) }
    var localMax by remember(maxPrice) { mutableStateOf(maxPrice) }
    var localCategory by remember(selectedCategory) { mutableStateOf(selectedCategory) }
    var localSort by remember(selectedSort) { mutableStateOf(selectedSort) }
    var sortExpanded by remember { mutableStateOf(false) }

    val categories = listOf("", "Thời trang", "Giày dép", "Điện tử", "Sắc đẹp", "Thể thao")

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(modifier = Modifier.padding(16.dp).navigationBarsPadding()) {
            Text("Bộ lọc", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            // Price range
            Text("Khoảng giá", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = localMin,
                    onValueChange = { localMin = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Từ", fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = localMax,
                    onValueChange = { localMax = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Đến", fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Category
            Text("Danh mục", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { cat ->
                    val label = if (cat.isEmpty()) "Tất cả" else cat
                    FilterChip(
                        selected = localCategory == cat,
                        onClick = { localCategory = cat },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Sort
            Text("Sắp xếp", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Box {
                OutlinedTextField(
                    value = localSort.labelVi,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().clickable { sortExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                )
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                    SearchViewModel.SortBy.entries.forEach { sort ->
                        DropdownMenuItem(
                            text = { Text(sort.labelVi) },
                            onClick = { localSort = sort; sortExpanded = false }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onApply(localMin, localMax, localCategory, localSort) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple700)
            ) {
                Text("Áp dụng")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun formatVND(price: Double): String {
    return "%,.0f₫".format(price)
}
