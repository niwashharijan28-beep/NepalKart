package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogProduct
import com.example.data.ProductCatalog
import com.example.data.ShopCategory
import com.example.ui.components.ProductCard
import com.example.ui.components.categoryAccent
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryTint
import com.example.ui.theme.BrandBlue

@Composable
fun CategoriesScreen(
  selectedCategory: ShopCategory,
  wishlistedIds: Set<String>,
  onSelectCategory: (ShopCategory) -> Unit,
  onOpenSearch: (ShopCategory) -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (CatalogProduct, Boolean) -> Unit,
  onAddToCart: (CatalogProduct) -> Unit,
) {
  val categories = remember { ShopCategory.entries.filter { it != ShopCategory.ALL } }
  val activeCategory = if (selectedCategory == ShopCategory.ALL) ShopCategory.MOBILES else selectedCategory
  val products = remember(activeCategory) {
    ProductCatalog.products.filter { it.category == activeCategory }
  }
  val rows = remember(products) { products.chunked(2) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    // Top bar
    Surface(
      color = BrandBlue,
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "All Categories",
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
        )
        IconButton(
          onClick = { onOpenSearch(activeCategory) },
          modifier = Modifier.testTag("categories_search_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "Search in category",
            tint = Color.White,
          )
        }
      }
    }

    // Flipkart-style split sidebar + product panel
    Row(modifier = Modifier.fillMaxSize()) {
      LazyColumn(
        modifier = Modifier
          .width(92.dp)
          .fillMaxHeight()
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        contentPadding = PaddingValues(vertical = 8.dp),
      ) {
        items(categories) { category ->
          val selected = category == activeCategory
          val accent = categoryAccent(category)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
              .clickable { onSelectCategory(category) }
              .testTag("cat_sidebar_${category.key}"),
          ) {
            if (selected) {
              Box(
                modifier = Modifier
                  .width(4.dp)
                  .height(56.dp)
                  .align(Alignment.CenterStart)
                  .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                  .background(BrandBlue)
              )
            }
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (selected) accent else categoryTint(category)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = categoryIcon(category),
                  contentDescription = category.label,
                  tint = if (selected) Color.White else accent,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(modifier = Modifier.height(5.dp))
              Text(
                text = category.label,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Product panel
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Surface(
            color = categoryTint(activeCategory),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = activeCategory.label,
                  style = MaterialTheme.typography.titleLarge,
                  color = categoryAccent(activeCategory),
                )
                Text(
                  text = "${products.size} curated products • Nepal warranty",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF33415C),
                )
              }
              Icon(
                imageVector = categoryIcon(activeCategory),
                contentDescription = null,
                tint = categoryAccent(activeCategory),
                modifier = Modifier.size(32.dp),
              )
            }
          }
        }

        items(rows) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            pair.forEach { product ->
              ProductCard(
                product = product,
                isWishlisted = product.id in wishlistedIds,
                onClick = { onOpenProduct(product.id) },
                onToggleWishlist = { onToggleWishlist(product, product.id in wishlistedIds) },
                onAddToCart = { onAddToCart(product) },
                modifier = Modifier.weight(1f),
              )
            }
            if (pair.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}
