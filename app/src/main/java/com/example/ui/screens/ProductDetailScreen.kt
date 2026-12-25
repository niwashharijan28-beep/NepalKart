package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogProduct
import com.example.data.ProductCatalog
import com.example.data.ProductReview
import com.example.ui.components.AssuredBadge
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.components.RatingBadge
import com.example.ui.components.formatNpr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.NepalCrimson
import com.example.ui.theme.OrangeAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
  product: CatalogProduct,
  selectedCity: String,
  isWishlisted: Boolean,
  reviews: List<ProductReview>,
  authorName: String,
  onSelectCity: (String) -> Unit,
  onBack: () -> Unit,
  onToggleWishlist: () -> Unit,
  onAddToCart: (String) -> Unit,
  onBuyNow: (String) -> Unit,
  onOpenCart: () -> Unit,
  onSubmitReview: (Int, String, String, String, (Boolean) -> Unit) -> Unit,
  onDeleteReview: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  var selectedVariant by remember(product.id) {
    mutableStateOf(product.variants.firstOrNull().orEmpty())
  }
  var showCityPicker by remember { mutableStateOf(false) }
  var showReviewDialog by remember { mutableStateOf(false) }
  val coinsEarned = remember(product.priceNpr) { (product.priceNpr / 100L * 2L).coerceIn(5L, 500L) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top app bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 4.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
          Text(
            text = product.brand,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row {
            IconButton(
              onClick = onToggleWishlist,
              modifier = Modifier.testTag("detail_wishlist_button"),
            ) {
              Icon(
                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = "Wishlist",
                tint = if (isWishlisted) NepalCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(onClick = onOpenCart, modifier = Modifier.testTag("detail_cart_button")) {
              Icon(Icons.Filled.ShoppingCart, contentDescription = "Open cart")
            }
          }
        }
      }

      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(bottom = 24.dp),
      ) {
        // Studio Hero
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1.2f),
          ) {
            ProductStudioArtwork(
              category = product.category,
              iconKey = product.iconKey,
              brand = product.brand,
              modifier = Modifier.fillMaxSize(),
              iconSize = 96.dp,
            )
            Surface(
              color = if (product.isFlashDeal) NepalCrimson else BrandBlue,
              shape = RoundedCornerShape(bottomEnd = 12.dp),
              modifier = Modifier.align(Alignment.TopStart),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                if (product.isFlashDeal) {
                  Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = FestiveGold,
                    modifier = Modifier.size(14.dp),
                  )
                }
                Text(
                  text = product.tag,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }
          }
        }

        // Core Info Card
        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = product.brand.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = BrandBlue,
                )
                if (product.assured) AssuredBadge()
              }

              Text(
                text = product.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )

              RatingBadge(rating = product.rating, count = product.ratingCount)

              Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = formatNpr(product.priceNpr),
                  style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (product.mrpNpr > product.priceNpr) {
                  Text(
                    text = formatNpr(product.mrpNpr),
                    style = MaterialTheme.typography.bodyLarge.copy(
                      textDecoration = TextDecoration.LineThrough,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = "${product.discountPercent}% off",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DealGreen,
                  )
                }
              }

              Surface(
                color = Color(0xFFFFF8D6),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "★",
                    color = Color(0xFFC49000),
                    fontSize = 16.sp,
                  )
                  Text(
                    text = "Earn $coinsEarned NepalKart SuperCoins on this order",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF3E2D00),
                  )
                }
              }

              Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        // Variants
        if (product.variants.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = "Select Variant",
                  style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  product.variants.forEach { variant ->
                    FilterChip(
                      selected = selectedVariant == variant,
                      onClick = { selectedVariant = variant },
                      label = { Text(variant) },
                    )
                  }
                }
              }
            }
          }
        }

        // Delivery Info
        item {
          Spacer(modifier = Modifier.height(10.dp))
          Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocalShipping,
                    contentDescription = null,
                    tint = BrandBlue,
                  )
                  Column {
                    Text(
                      text = "Delivery to $selectedCity",
                      style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                      text = ProductCatalog.deliveryWindowForCity(selectedCity),
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = DealGreen,
                    )
                  }
                }
                TextButton(onClick = { showCityPicker = true }) {
                  Text("Change")
                }
              }
              HorizontalDivider()
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Payments,
                  contentDescription = null,
                  tint = BrandBlue,
                )
                Text(
                  text = "Cash on Delivery, eSewa, Khalti & Fonepay QR accepted",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Highlights
        if (product.highlights.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(text = "Highlights", style = MaterialTheme.typography.titleMedium)
                product.highlights.forEach { bullet ->
                  Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = null,
                      tint = DealGreen,
                      modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp),
                    )
                    Text(
                      text = bullet,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }

        // Specifications
        if (product.specs.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Specifications", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                product.specs.forEachIndexed { idx, (label, value) ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 8.dp),
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.weight(0.38f),
                    )
                    Text(
                      text = value,
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(0.62f),
                    )
                  }
                  if (idx < product.specs.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                  }
                }
              }
            }
          }
        }

        // Reviews section
        item {
          Spacer(modifier = Modifier.height(10.dp))
          Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Your Reviews (${reviews.size})",
                  style = MaterialTheme.typography.titleMedium,
                )
                OutlinedButton(
                  onClick = { showReviewDialog = true },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.testTag("write_review_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.RateReview,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Write Review")
                }
              }
              if (reviews.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Be the first to share your thoughts on this product.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        items(reviews, key = { it.id }) { review ->
          Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
              Card(
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(12.dp),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    RatingBadge(rating = review.rating.toDouble())
                    IconButton(onClick = { onDeleteReview(review.id) }) {
                      Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete review",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  Text(
                    text = review.title,
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "By ${review.authorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Sticky Bottom Action Bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = { onAddToCart(selectedVariant) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, BrandBlue),
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("detail_add_to_cart_button"),
          ) {
            Text(
              text = "Add to Cart",
              style = MaterialTheme.typography.labelLarge,
              color = BrandBlue,
            )
          }
          Button(
            onClick = { onBuyNow(selectedVariant) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("detail_buy_now_button"),
          ) {
            Text(
              text = "Buy Now",
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
            )
          }
        }
      }
    }
  }

  if (showCityPicker) {
    CityPickerSheet(
      selectedCity = selectedCity,
      onSelectCity = onSelectCity,
      onDismiss = { showCityPicker = false },
    )
  }

  if (showReviewDialog) {
    WriteReviewDialog(
      onDismiss = { showReviewDialog = false },
      onSubmit = { rating, title, comment ->
        onSubmitReview(rating, title, comment, authorName) { ok ->
          if (ok) showReviewDialog = false
        }
      },
    )
  }
}

@Composable
private fun WriteReviewDialog(
  onDismiss: () -> Unit,
  onSubmit: (Int, String, String) -> Unit,
) {
  var rating by remember { mutableIntStateOf(5) }
  var title by remember { mutableStateOf("") }
  var comment by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rate & Review Product") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
        ) {
          (1..5).forEach { star ->
            IconButton(onClick = { rating = star }) {
              Icon(
                imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "$star stars",
                tint = if (star <= rating) Color(0xFFF5A623) else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(30.dp),
              )
            }
          }
        }
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(100) },
          label = { Text("Review headline") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = comment,
          onValueChange = { comment = it.take(600) },
          label = { Text("Share your experience") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(rating, title, comment) },
        enabled = title.trim().length >= 2 && comment.trim().length >= 4,
      ) {
        Text("Submit")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
