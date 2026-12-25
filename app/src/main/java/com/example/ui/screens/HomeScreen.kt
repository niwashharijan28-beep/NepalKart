package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogProduct
import com.example.data.ProductCatalog
import com.example.data.PromoBanner
import com.example.data.ShopCategory
import com.example.ui.components.BannerAsyncImage
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.NepalKartHomeHeader
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.components.bannerDrawableId
import com.example.ui.components.categoryAccent
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryTint
import com.example.ui.components.formatNpr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.NepalCrimson
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateOf

@Composable
fun HomeScreen(
  selectedCity: String,
  plusCoins: Long,
  selectedCategory: ShopCategory,
  wishlistedIds: Set<String>,
  onSelectCity: (String) -> Unit,
  onSelectCategory: (ShopCategory) -> Unit,
  onOpenSearch: (ShopCategory, Boolean) -> Unit,
  onOpenWishlist: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (CatalogProduct, Boolean) -> Unit,
  onAddToCart: (CatalogProduct) -> Unit,
) {
  var showCityPicker by remember { mutableStateOf(false) }

  // Countdown timer for Flash Deals bar (4h 27m tick)
  var secondsLeft by remember { mutableLongStateOf(4L * 3600L + 27L * 60L + 45L) }
  LaunchedEffect(Unit) {
    while (secondsLeft > 0) {
      delay(1000L)
      secondsLeft--
    }
  }
  val hh = (secondsLeft / 3600).toString().padStart(2, '0')
  val mm = ((secondsLeft % 3600) / 60).toString().padStart(2, '0')
  val ss = (secondsLeft % 60).toString().padStart(2, '0')

  val flashDeals = remember { ProductCatalog.products.filter { it.isFlashDeal } }
  val gridProducts = remember(selectedCategory) {
    if (selectedCategory == ShopCategory.ALL) ProductCatalog.products
    else ProductCatalog.products.filter { it.category == selectedCategory }
  }
  val productPairs = remember(gridProducts) { gridProducts.chunked(2) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    NepalKartHomeHeader(
      selectedCity = selectedCity,
      plusCoins = plusCoins,
      wishlistCount = wishlistedIds.size,
      onCityClick = { showCityPicker = true },
      onSearchClick = { onOpenSearch(ShopCategory.ALL, false) },
      onWishlistClick = onOpenWishlist,
    )

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 24.dp),
    ) {
      // Category icon strip
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(ShopCategory.entries) { category ->
              val isSelected = category == selectedCategory
              val accent = categoryAccent(category)
              val tint = categoryTint(category)
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .width(66.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelectCategory(category) }
                  .padding(vertical = 4.dp)
                  .testTag("home_cat_${category.key}"),
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) accent else tint),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = category.label,
                    tint = if (isSelected) Color.White else accent,
                    modifier = Modifier.size(24.dp),
                  )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                  text = category.label,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }

      // Hero Banner Carousel
      item {
        Spacer(modifier = Modifier.height(12.dp))
        HeroBannerCarousel(
          banners = ProductCatalog.banners,
          onBannerClick = { banner -> onOpenSearch(banner.targetCategory, false) },
        )
      }

      // Nepal Assurance Strip
      item {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TrustPill(Icons.Filled.LocalShipping, "Free over Rs.1,500", Modifier.weight(1f))
          TrustPill(Icons.Filled.Payments, "eSewa • Khalti • COD", Modifier.weight(1f))
          TrustPill(Icons.Filled.Verified, "Genuine Warranty", Modifier.weight(1f))
        }
      }

      // Promo Coupon Callout
      item {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFFFFF8D6),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onOpenSearch(ShopCategory.ALL, true) },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Surface(color = FestiveGold, shape = RoundedCornerShape(8.dp)) {
                Text(
                  text = "NEPAL10",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = Color(0xFF1F1A00),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Extra 10% off above Rs. 2,000 in cart",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF3E2D00),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = Color(0xFF3E2D00),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      // Flash Deals Carousel
      item {
        Spacer(modifier = Modifier.height(18.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = null,
              tint = NepalCrimson,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Flash Deals",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = NepalCrimson.copy(alpha = 0.12f),
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = "$hh:$mm:$ss",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = NepalCrimson,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
              )
            }
          }
          TextButton(onClick = { onOpenSearch(ShopCategory.ALL, true) }) {
            Text("See all", style = MaterialTheme.typography.labelMedium)
          }
        }

        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(flashDeals, key = { it.id }) { deal ->
            FlashDealCard(
              product = deal,
              onClick = { onOpenProduct(deal.id) },
            )
          }
        }
      }

      // Recommended Grid Header
      item {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = if (selectedCategory == ShopCategory.ALL) "Suggested for You" else selectedCategory.label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${gridProducts.size} items",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // 2-Column Product Grid
      items(productPairs) { pair ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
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
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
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
}

@Composable
private fun HeroBannerCarousel(
  banners: List<PromoBanner>,
  onBannerClick: (PromoBanner) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { banners.size })

  LaunchedEffect(pagerState) {
    while (true) {
      delay(4200L)
      val next = (pagerState.currentPage + 1) % banners.size
      pagerState.animateScrollToPage(next)
    }
  }

  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 16.dp),
      pageSpacing = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) { page ->
      val banner = banners[page]
      Card(
        onClick = { onBannerClick(banner) },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("promo_banner_${banner.id}"),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 8.5f),
        ) {
          BannerAsyncImage(
            drawableRes = bannerDrawableId(banner.drawableResName),
            contentDescription = banner.title,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                if (banner.isLightTheme) {
                  Brush.horizontalGradient(
                    colors = listOf(Color(0xEFFFFFFF), Color(0x99FFFFFF), Color.Transparent)
                  )
                } else {
                  Brush.horizontalGradient(
                    colors = listOf(Color(0xDC04183B), Color(0x7004183B), Color.Transparent)
                  )
                }
              )
          )
          val headlineColor = if (banner.isLightTheme) Color(0xFF0E1D3A) else Color.White
          val subtitleColor = if (banner.isLightTheme) Color(0xFF33415C) else Color.White.copy(alpha = 0.88f)
          Column(
            modifier = Modifier
              .align(Alignment.CenterStart)
              .fillMaxWidth(0.62f)
              .padding(start = 18.dp, end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Surface(
              color = if (banner.isLightTheme) BrandBlue else FestiveGold,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = banner.eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.sp,
                  fontWeight = FontWeight.ExtraBold,
                ),
                color = if (banner.isLightTheme) Color.White else Color(0xFF1F1A00),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(
              text = banner.title,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = headlineColor,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = banner.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = subtitleColor,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
              color = if (banner.isLightTheme) BrandBlue else Color.White,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = banner.cta,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (banner.isLightTheme) Color.White else BrandBlue,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      repeat(banners.size) { index ->
        val active = pagerState.currentPage == index
        Box(
          modifier = Modifier
            .height(6.dp)
            .width(if (active) 20.dp else 6.dp)
            .clip(CircleShape)
            .background(if (active) BrandBlue else MaterialTheme.colorScheme.outline)
        )
      }
    }
  }
}

@Composable
private fun TrustPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 0.5.dp,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = BrandBlue,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
        ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun FlashDealCard(
  product: CatalogProduct,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .width(150.dp)
      .testTag("flash_deal_${product.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(106.dp),
      ) {
        ProductStudioArtwork(
          category = product.category,
          iconKey = product.iconKey,
          brand = product.brand,
          modifier = Modifier.fillMaxSize(),
          iconSize = 40.dp,
          showBrandPill = false,
        )
        Surface(
          color = NepalCrimson,
          shape = RoundedCornerShape(bottomEnd = 8.dp),
          modifier = Modifier.align(Alignment.TopStart),
        ) {
          Text(
            text = "-${product.discountPercent}%",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 10.sp,
            ),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
          )
        }
      }
      Column(modifier = Modifier.padding(10.dp)) {
        Text(
          text = product.title,
          style = MaterialTheme.typography.labelMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = formatNpr(product.priceNpr),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = formatNpr(product.mrpNpr),
            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Deal",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = DealGreen,
          )
        }
      }
    }
  }
}
