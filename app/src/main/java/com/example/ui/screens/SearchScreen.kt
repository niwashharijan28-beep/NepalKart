package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.CatalogProduct
import com.example.data.ProductCatalog
import com.example.data.ShopCategory
import com.example.data.SortOption
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCard
import com.example.ui.theme.BrandBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
  initialCategory: ShopCategory,
  initialDealsOnly: Boolean,
  recentSearches: List<String>,
  wishlistedIds: Set<String>,
  onRecordSearch: (String) -> Unit,
  filterProducts: (String, ShopCategory, SortOption, Double, Boolean) -> List<CatalogProduct>,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (CatalogProduct, Boolean) -> Unit,
  onAddToCart: (CatalogProduct) -> Unit,
) {
  BackHandler(onBack = onBack)

  var query by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(initialCategory) }
  var sortOption by remember { mutableStateOf(SortOption.FEATURED) }
  var minRating by remember { mutableDoubleStateOf(0.0) }
  var dealsOnly by remember { mutableStateOf(initialDealsOnly) }
  var showSortSheet by remember { mutableStateOf(false) }

  val results = remember(query, selectedCategory, sortOption, minRating, dealsOnly) {
    filterProducts(query, selectedCategory, sortOption, minRating, dealsOnly)
  }
  val rows = remember(results) { results.chunked(2) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    // Search header
    Surface(
      color = BrandBlue,
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color.White,
          )
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White,
          modifier = Modifier
            .weight(1f)
            .height(46.dp)
            .padding(end = 12.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = BrandBlue,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
              value = query,
              onValueChange = { query = it },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF121826)),
              cursorBrush = SolidColor(BrandBlue),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(onSearch = { onRecordSearch(query) }),
              decorationBox = { inner ->
                if (query.isEmpty()) {
                  Text(
                    text = "Search products, brands…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6B778C),
                  )
                }
                inner()
              },
              modifier = Modifier
                .weight(1f)
                .testTag("search_input"),
            )
            if (query.isNotEmpty()) {
              IconButton(
                onClick = { query = "" },
                modifier = Modifier.testTag("search_clear_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Clear search",
                  tint = Color(0xFF5A6577),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }

    // Filter / Sort Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 1.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        item {
          FilterChip(
            selected = sortOption != SortOption.FEATURED,
            onClick = { showSortSheet = true },
            label = { Text(sortOption.label) },
            leadingIcon = {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("sort_chip"),
          )
        }
        item {
          FilterChip(
            selected = dealsOnly,
            onClick = { dealsOnly = !dealsOnly },
            label = { Text("Hot Deals") },
            modifier = Modifier.testTag("deals_filter_chip"),
          )
        }
        item {
          FilterChip(
            selected = minRating >= 4.5,
            onClick = { minRating = if (minRating >= 4.5) 0.0 else 4.5 },
            label = { Text("4.5★ & up") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
              )
            },
            modifier = Modifier.testTag("rating_filter_chip"),
          )
        }
        items(ShopCategory.entries) { category ->
          FilterChip(
            selected = selectedCategory == category,
            onClick = { selectedCategory = category },
            label = { Text(category.label) },
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (query.isEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (recentSearches.isNotEmpty()) {
              Text(
                text = "Recent Searches",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                recentSearches.forEach { term ->
                  SuggestionChip(
                    onClick = { query = term },
                    label = { Text(term) },
                  )
                }
              }
            }
            Text(
              text = "Trending in Nepal",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              ProductCatalog.trendingSearches.forEach { term ->
                SuggestionChip(
                  onClick = {
                    query = term
                    onRecordSearch(term)
                  },
                  label = { Text(term) },
                )
              }
            }
          }
        }
      }

      item {
        Text(
          text = "${results.size} products found",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (results.isEmpty()) {
        item {
          EmptyStateCard(
            title = "No matching products",
            subtitle = "Try clearing filters or searching another keyword like phone, shoes, or tea.",
            ctaLabel = "Reset Filters",
            onCtaClick = {
              query = ""
              selectedCategory = ShopCategory.ALL
              minRating = 0.0
              dealsOnly = false
              sortOption = SortOption.FEATURED
            },
          )
        }
      } else {
        items(rows) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }

  if (showSortSheet) {
    ModalBottomSheet(
      onDismissRequest = { showSortSheet = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Text(
          text = "Sort By",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        )
        SortOption.entries.forEach { option ->
          ListItem(
            headlineContent = { Text(option.label) },
            trailingContent = {
              RadioButton(selected = sortOption == option, onClick = {
                sortOption = option
                showSortSheet = false
              })
            },
            modifier = Modifier.clickable {
              sortOption = option
              showSortSheet = false
            },
          )
        }
      }
    }
  }
}
