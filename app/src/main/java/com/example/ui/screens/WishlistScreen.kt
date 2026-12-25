package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CatalogProduct
import com.example.data.ProductCatalog
import com.example.data.UiState
import com.example.data.WishlistItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCard
import com.example.ui.theme.BrandBlue

@Composable
fun WishlistScreen(
  wishlistState: UiState<List<WishlistItem>>,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onRemoveWishlist: (CatalogProduct) -> Unit,
  onAddToCart: (CatalogProduct) -> Unit,
) {
  BackHandler(onBack = onBack)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    Surface(color = BrandBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("wishlist_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(
          text = "My Wishlist",
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
        )
      }
    }

    when (wishlistState) {
      is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      is UiState.Error -> EmptyStateCard(
        title = "Could not load wishlist",
        subtitle = wishlistState.message,
        ctaLabel = "Back",
        onCtaClick = onBack,
      )
      is UiState.Success -> {
        val products = wishlistState.data.mapNotNull { ProductCatalog.findProduct(it.productId) }
        if (products.isEmpty()) {
          EmptyStateCard(
            title = "Your wishlist is empty",
            subtitle = "Tap the heart icon on any product to save it here for later.",
            ctaLabel = "Explore Deals",
            icon = Icons.Outlined.FavoriteBorder,
            onCtaClick = onBack,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          val rows = products.chunked(2)
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(rows) { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                pair.forEach { product ->
                  ProductCard(
                    product = product,
                    isWishlisted = true,
                    onClick = { onOpenProduct(product.id) },
                    onToggleWishlist = { onRemoveWishlist(product) },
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
    }
  }
}
