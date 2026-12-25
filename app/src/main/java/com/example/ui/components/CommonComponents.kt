package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CatalogProduct
import com.example.data.ShopCategory
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.NepalCrimson
import com.example.ui.theme.TintAppliances
import com.example.ui.theme.TintBeauty
import com.example.ui.theme.TintElectronics
import com.example.ui.theme.TintFashion
import com.example.ui.theme.TintGrocery
import com.example.ui.theme.TintHome
import com.example.ui.theme.TintMobiles
import com.example.ui.theme.TintSports
import java.text.NumberFormat
import java.util.Locale

fun formatNpr(amount: Long): String {
  val nf = NumberFormat.getIntegerInstance(Locale("en", "IN"))
  return "Rs. ${nf.format(amount)}"
}

fun categoryIcon(category: ShopCategory): ImageVector = when (category) {
  ShopCategory.ALL -> Icons.Filled.ShoppingBag
  ShopCategory.MOBILES -> Icons.Filled.Smartphone
  ShopCategory.ELECTRONICS -> Icons.Filled.Headphones
  ShopCategory.FASHION -> Icons.Filled.Checkroom
  ShopCategory.HOME -> Icons.Filled.Home
  ShopCategory.APPLIANCES -> Icons.Filled.Kitchen
  ShopCategory.BEAUTY -> Icons.Filled.Spa
  ShopCategory.GROCERY -> Icons.Filled.LocalGroceryStore
  ShopCategory.SPORTS -> Icons.Filled.SportsCricket
}

fun productIcon(iconKey: String): ImageVector = when (iconKey) {
  "phone" -> Icons.Filled.Smartphone
  "headphones", "earbuds" -> Icons.Filled.Headphones
  "laptop" -> Icons.Filled.Laptop
  "watch" -> Icons.Filled.Watch
  "fashion" -> Icons.Filled.Checkroom
  "shoe" -> Icons.Filled.Hiking
  "bag" -> Icons.Filled.ShoppingBag
  "lamp" -> Icons.Filled.Lightbulb
  "appliance" -> Icons.Filled.Kitchen
  "beauty" -> Icons.Filled.Spa
  "grocery" -> Icons.Filled.LocalGroceryStore
  "sports" -> Icons.Filled.SportsCricket
  else -> Icons.Filled.Home
}

fun categoryTint(category: ShopCategory): Color = when (category) {
  ShopCategory.MOBILES -> TintMobiles
  ShopCategory.ELECTRONICS -> TintElectronics
  ShopCategory.FASHION -> TintFashion
  ShopCategory.HOME -> TintHome
  ShopCategory.APPLIANCES -> TintAppliances
  ShopCategory.BEAUTY -> TintBeauty
  ShopCategory.GROCERY -> TintGrocery
  ShopCategory.SPORTS -> TintSports
  ShopCategory.ALL -> TintMobiles
}

fun categoryAccent(category: ShopCategory): Color = when (category) {
  ShopCategory.MOBILES -> Color(0xFF0A4EB3)
  ShopCategory.ELECTRONICS -> Color(0xFF0277BD)
  ShopCategory.FASHION -> Color(0xFFC2185B)
  ShopCategory.HOME -> Color(0xFFE65100)
  ShopCategory.APPLIANCES -> Color(0xFF00695C)
  ShopCategory.BEAUTY -> Color(0xFF7B1FA2)
  ShopCategory.GROCERY -> Color(0xFF2E7D32)
  ShopCategory.SPORTS -> Color(0xFF4527A0)
  ShopCategory.ALL -> BrandBlue
}

fun bannerDrawableId(resName: String): Int = when (resName) {
  "img_banner_festive" -> R.drawable.img_banner_festive
  "img_banner_fashion" -> R.drawable.img_banner_fashion
  "img_banner_electronics" -> R.drawable.img_banner_electronics
  "img_banner_home" -> R.drawable.img_banner_home
  else -> R.drawable.img_banner_festive
}

@Composable
fun BannerAsyncImage(
  drawableRes: Int,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
  AsyncImage(
    model = drawableRes,
    contentDescription = contentDescription,
    placeholder = previewPainter,
    error = previewPainter,
    contentScale = ContentScale.Crop,
    modifier = modifier,
  )
}

@Composable
fun ProductStudioArtwork(
  category: ShopCategory,
  iconKey: String,
  brand: String,
  modifier: Modifier = Modifier,
  iconSize: Dp = 56.dp,
  showBrandPill: Boolean = true,
) {
  val tint = categoryTint(category)
  val accent = categoryAccent(category)
  Box(
    modifier = modifier
      .background(
        Brush.linearGradient(
          colors = listOf(tint, Color.White, tint.copy(alpha = 0.72f))
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    // Decorative concentric circles for crisp studio look
    Box(
      modifier = Modifier
        .size(iconSize * 1.95f)
        .clip(CircleShape)
        .background(accent.copy(alpha = 0.08f))
    )
    Box(
      modifier = Modifier
        .size(iconSize * 1.38f)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.18f), accent.copy(alpha = 0.05f))
          )
        )
    )
    Icon(
      imageVector = productIcon(iconKey),
      contentDescription = null,
      tint = accent,
      modifier = Modifier.size(iconSize),
    )
    if (showBrandPill) {
      Surface(
        color = Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(50),
        shadowElevation = 1.dp,
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(8.dp),
      ) {
        Text(
          text = brand.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.4.sp,
          ),
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
  }
}

@Composable
fun RatingBadge(
  rating: Double,
  count: Int? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      color = DealGreen,
      shape = RoundedCornerShape(6.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = String.format(Locale.US, "%.1f", rating),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
        )
        Icon(
          imageVector = Icons.Filled.Star,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(11.dp),
        )
      }
    }
    if (count != null) {
      Text(
        text = "($count)",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun AssuredBadge(modifier: Modifier = Modifier) {
  Surface(
    color = BrandBlue.copy(alpha = 0.1f),
    shape = RoundedCornerShape(4.dp),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "NepalKart Assured",
        tint = BrandBlue,
        modifier = Modifier.size(11.dp),
      )
      Text(
        text = "NK Assured",
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = BrandBlue,
      )
    }
  }
}

@Composable
fun ProductCard(
  product: CatalogProduct,
  isWishlisted: Boolean,
  onClick: () -> Unit,
  onToggleWishlist: () -> Unit,
  onAddToCart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
      .testTag("product_card_${product.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1.08f)
          .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
      ) {
        ProductStudioArtwork(
          category = product.category,
          iconKey = product.iconKey,
          brand = product.brand,
          modifier = Modifier.fillMaxSize(),
          iconSize = 52.dp,
        )

        // Top-left promo tag
        Surface(
          color = if (product.isFlashDeal) NepalCrimson else BrandBlue,
          shape = RoundedCornerShape(bottomEnd = 10.dp),
          modifier = Modifier.align(Alignment.TopStart),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            if (product.isFlashDeal) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = FestiveGold,
                modifier = Modifier.size(12.dp),
              )
            }
            Text(
              text = product.tag,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
              ),
              color = Color.White,
            )
          }
        }

        // Top-right wishlist button (full 48dp touch target)
        IconButton(
          onClick = onToggleWishlist,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .testTag("wishlist_btn_${product.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
              contentDescription = if (isWishlisted) "Remove from wishlist" else "Save to wishlist",
              tint = if (isWishlisted) NepalCrimson else Color(0xFF5A6577),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = product.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          minLines = 2,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          RatingBadge(rating = product.rating, count = product.ratingCount)
        }

        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = formatNpr(product.priceNpr),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
          )
          if (product.mrpNpr > product.priceNpr) {
            Text(
              text = formatNpr(product.mrpNpr),
              style = MaterialTheme.typography.labelSmall.copy(
                textDecoration = TextDecoration.LineThrough,
              ),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          if (product.discountPercent > 0) {
            Text(
              text = "${product.discountPercent}% off",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = DealGreen,
            )
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }
          if (product.assured) {
            AssuredBadge()
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
            .clickable(onClick = onAddToCart)
            .testTag("add_cart_btn_${product.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "+ Add to Cart",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  title: String,
  subtitle: String,
  ctaLabel: String? = null,
  icon: ImageVector = Icons.Outlined.ShoppingBag,
  onCtaClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .size(84.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(40.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (ctaLabel != null && onCtaClick != null) {
      Spacer(modifier = Modifier.height(20.dp))
      Button(
        onClick = onCtaClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.height(48.dp),
      ) {
        Text(text = ctaLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
