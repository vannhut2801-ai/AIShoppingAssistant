package com.example.aishoppingassistant.presentation.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aishoppingassistant.R
import com.example.aishoppingassistant.ui.theme.*

data class CategoryCard(
    val name: String,
    val emoji: String,
    val color: Color
)

val categoryCards = listOf(
    CategoryCard("Fashion", "👗", PinkPastel),
    CategoryCard("Shoes", "👟", GreenPastel),
    CategoryCard("Electronics", "🎮", OrangePastel),
    CategoryCard("Beauty", "💄", PurplePastel),
    CategoryCard("Home & Living", "🏠", YellowPastel),
    CategoryCard("Sports", "⚽", GreenPastel.copy(alpha = 0.5f)),
    CategoryCard("Books", "📚", PinkPastel.copy(alpha = 0.5f)),
    CategoryCard("Toys", "🧸", OrangePastel.copy(alpha = 0.5f)),
    CategoryCard("Food", "🍕", YellowPastel.copy(alpha = 0.7f)),
    CategoryCard("Automotive", "🚗", GrayPastel),
    CategoryCard("Health", "💊", MintGreen.copy(alpha = 0.3f)),
    CategoryCard("All Products", "🛍️", Purple50)
)

@Composable
private fun CategoryName(name: String): String {
    return when (name) {
        "Fashion" -> stringResource(R.string.category_fashion)
        "Shoes" -> stringResource(R.string.category_shoes)
        "Electronics" -> stringResource(R.string.category_electronics)
        "Beauty" -> stringResource(R.string.category_beauty)
        "Home & Living" -> stringResource(R.string.category_home)
        "Sports" -> stringResource(R.string.category_sports)
        "Books" -> stringResource(R.string.category_books)
        "Toys" -> stringResource(R.string.category_toys)
        "Food" -> stringResource(R.string.category_food)
        "Automotive" -> stringResource(R.string.category_automotive)
        "Health" -> stringResource(R.string.category_health)
        "All Products" -> stringResource(R.string.category_all)
        else -> name
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    onCategoryClick: (String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.category_title),
                        fontWeight = FontWeight.Bold,
                        color = Purple700
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Purple700
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categoryCards) { cat ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cat.color),
                    modifier = Modifier
                        .aspectRatio(0.85f)
                        .clickable { onCategoryClick(cat.name) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(cat.emoji, fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            CategoryName(cat.name),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OnSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}
