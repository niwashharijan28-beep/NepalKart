package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItem
import com.example.data.NepalCoupon
import com.example.data.ProductCatalog
import com.example.data.ShopCategory
import com.example.data.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.components.formatNpr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen
import com.example.ui.theme.OrangeAccent

@Composable
fun CartScreen(
  cartState: UiState<List<CartItem>>,
  appliedCoupon: NepalCoupon?,
  onComputeCouponDiscount: (Long, NepalCoupon?) -> Long,
  onApplyCoupon: (String, Long) -> Boolean,
  onClearCoupon: () -> Unit,
  onUpdateQty: (String, Long) -> Unit,
  onRemoveItem: (String) -> Unit,
  onMoveToWishlist: (CartItem) -> Unit,
  onOpenProduct: (String) -> Unit,
  onPlaceOrderClick: (List<CartItem>) -> Unit,
  onExploreClick: () -> Unit,
) {
  var couponInput by remember { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    Surface(color = BrandBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "My Cart",
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
        )
        if (cartState is UiState.Success && cartState.data.isNotEmpty()) {
          val totalQty = cartState.data.sumOf { it.quantity }
          Text(
            text = "$totalQty ${if (totalQty == 1L) "item" else "items"}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }
    }

    when (cartState) {
      is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      is UiState.Error -> EmptyStateCard(
        title = "Could not load cart",
        subtitle = cartState.message,
        ctaLabel = "Continue Shopping",
        onCtaClick = onExploreClick,
      )
      is UiState.Success -> {
        val items = cartState.data
        if (items.isEmpty()) {
          EmptyStateCard(
            title = "Your cart is empty",
            subtitle = "Add smartphones, fashion, home essentials, or Ilam tea to start shopping.",
            ctaLabel = "Shop Now",
            icon = Icons.Outlined.ShoppingCart,
            onCtaClick = onExploreClick,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          val mrpTotal = items.sumOf { it.lineMrpNpr }
          val subtotal = items.sumOf { it.lineTotalNpr }
          val productSavings = (mrpTotal - subtotal).coerceAtLeast(0L)
          val couponDiscount = onComputeCouponDiscount(subtotal, appliedCoupon)
          val deliveryFee = if (subtotal >= 1500L) 0L else 120L
          val payable = (subtotal - couponDiscount + deliveryFee).coerceAtLeast(0L)
          val freeRemaining = (1500L - subtotal).coerceAtLeast(0L)

          LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Free delivery banner
            item {
              Surface(
                color = if (deliveryFee == 0L) Color(0xFFE7F7EC) else Color(0xFFEAF2FF),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = if (deliveryFee == 0L) Icons.Filled.CheckCircle else Icons.Filled.LocalShipping,
                      contentDescription = null,
                      tint = if (deliveryFee == 0L) DealGreen else BrandBlue,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = if (deliveryFee == 0L) {
                        "Unlocked FREE delivery across Nepal!"
                      } else {
                        "Add ${formatNpr(freeRemaining)} more for FREE delivery"
                      },
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = if (deliveryFee == 0L) DealGreen else BrandBlue,
                    )
                  }
                  if (deliveryFee > 0L) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                      progress = { (subtotal.toFloat() / 1500f).coerceIn(0f, 1f) },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                      color = BrandBlue,
                    )
                  }
                }
              }
            }

            // Cart items
            items(items, key = { it.productId }) { item ->
              val catalog = ProductCatalog.findProduct(item.productId)
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { onOpenProduct(item.productId) },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    ProductStudioArtwork(
                      category = ShopCategory.fromKey(item.category),
                      iconKey = catalog?.iconKey ?: "home",
                      brand = item.brand,
                      iconSize = 36.dp,
                      showBrandPill = false,
                      modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    )
                    Column(
                      modifier = Modifier.weight(1f),
                      verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Text(
                        text = item.brand,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrandBlue,
                      )
                      Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      if (item.selectedVariant.isNotBlank()) {
                        Text(
                          text = "Variant: ${item.selectedVariant}",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Text(
                          text = formatNpr(item.lineTotalNpr),
                          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        if (item.lineMrpNpr > item.lineTotalNpr) {
                          Text(
                            text = formatNpr(item.lineMrpNpr),
                            style = MaterialTheme.typography.labelSmall.copy(
                              textDecoration = TextDecoration.LineThrough,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))
                  HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                  Spacer(modifier = Modifier.height(8.dp))

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    // Quantity Stepper (48dp touch targets)
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
                    ) {
                      Box(
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .size(34.dp)
                          .clickable { onUpdateQty(item.productId, item.quantity - 1L) }
                          .testTag("qty_minus_${item.productId}"),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(16.dp))
                      }
                      Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 8.dp),
                      )
                      Box(
                        modifier = Modifier
                          .minimumInteractiveComponentSize()
                          .size(34.dp)
                          .clickable {
                            if (item.quantity < 20L) onUpdateQty(item.productId, item.quantity + 1L)
                          }
                          .testTag("qty_plus_${item.productId}"),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity", modifier = Modifier.size(16.dp))
                      }
                    }

                    Row {
                      IconButton(onClick = { onMoveToWishlist(item) }) {
                        Icon(
                          imageVector = Icons.Filled.FavoriteBorder,
                          contentDescription = "Save for later",
                          tint = MaterialTheme.colorScheme.onSurfaceVariant,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                      IconButton(
                        onClick = { onRemoveItem(item.productId) },
                        modifier = Modifier.testTag("remove_cart_${item.productId}"),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.DeleteOutline,
                          contentDescription = "Remove item",
                          tint = MaterialTheme.colorScheme.error,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            // Coupon section
            item {
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.LocalOffer,
                      contentDescription = null,
                      tint = BrandBlue,
                      modifier = Modifier.size(18.dp),
                    )
                    Text("Apply Coupon", style = MaterialTheme.typography.titleMedium)
                  }
                  if (appliedCoupon != null && couponDiscount > 0L) {
                    Surface(
                      color = Color(0xFFE7F7EC),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = "${appliedCoupon.code} applied",
                            style = MaterialTheme.typography.labelLarge,
                            color = DealGreen,
                          )
                          Text(
                            text = "You save ${formatNpr(couponDiscount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DealGreen,
                          )
                        }
                        IconButton(onClick = onClearCoupon) {
                          Icon(Icons.Filled.Close, contentDescription = "Remove coupon", tint = DealGreen)
                        }
                      }
                    }
                  } else {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      OutlinedTextField(
                        value = couponInput,
                        onValueChange = { couponInput = it.uppercase().take(16) },
                        placeholder = { Text("Enter NEPAL10") },
                        singleLine = true,
                        modifier = Modifier
                          .weight(1f)
                          .testTag("coupon_input"),
                      )
                      OutlinedButton(
                        onClick = {
                          if (onApplyCoupon(couponInput, subtotal)) {
                            couponInput = ""
                          }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(50.dp),
                      ) {
                        Text("Apply")
                      }
                    }
                    Text(
                      text = "Available: NEPAL10 (10% off), DASHAIN15 (15% off), VALLEY5 (5% off)",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            // Bill Summary
            item {
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("Price Details", style = MaterialTheme.typography.titleMedium)
                  BillRow("Price (${items.sumOf { it.quantity }} items)", formatNpr(mrpTotal))
                  if (productSavings > 0L) {
                    BillRow("Product Discount", "- ${formatNpr(productSavings)}", valueColor = DealGreen)
                  }
                  if (couponDiscount > 0L) {
                    BillRow("Coupon Discount", "- ${formatNpr(couponDiscount)}", valueColor = DealGreen)
                  }
                  BillRow(
                    "Delivery Charges",
                    if (deliveryFee == 0L) "FREE" else formatNpr(deliveryFee),
                    valueColor = if (deliveryFee == 0L) DealGreen else MaterialTheme.colorScheme.onSurface,
                  )
                  HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text("Total Payable", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                      text = formatNpr(payable),
                      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  val totalSaved = productSavings + couponDiscount
                  if (totalSaved > 0L) {
                    Text(
                      text = "You will save ${formatNpr(totalSaved)} on this order!",
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = DealGreen,
                    )
                  }
                }
              }
            }
          }

          // Sticky Place Order Footer
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = formatNpr(payable),
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                  text = "Includes all taxes",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(
                onClick = { onPlaceOrderClick(items) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                modifier = Modifier
                  .height(48.dp)
                  .width(170.dp)
                  .testTag("place_order_button"),
              ) {
                Text("Place Order", style = MaterialTheme.typography.labelLarge, color = Color.White)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BillRow(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = valueColor,
    )
  }
}
