package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductCatalog
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.FestiveGold

@Composable
fun NepalKartHomeHeader(
  selectedCity: String,
  plusCoins: Long,
  wishlistCount: Int,
  onCityClick: () -> Unit,
  onSearchClick: () -> Unit,
  onWishlistClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(
        Brush.verticalGradient(colors = listOf(BrandBlueDark, BrandBlue))
      )
      .windowInsetsPadding(WindowInsets.statusBars)
      .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "NepalKart",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontStyle = FontStyle.Italic,
              letterSpacing = (-0.5).sp,
            ),
            color = Color.White,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            color = FestiveGold,
            shape = RoundedCornerShape(6.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = Color(0xFF1F1A00),
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = "PLUS",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 9.sp,
                ),
                color = Color(0xFF1F1A00),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onCityClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("city_picker_button"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = FestiveGold,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "Deliver to $selectedCity",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = "Change city",
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          color = Color.White.copy(alpha = 0.16f),
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = "★ $plusCoins",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = FestiveGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
        Box {
          IconButton(
            onClick = onWishlistClick,
            modifier = Modifier.testTag("header_wishlist_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.FavoriteBorder,
              contentDescription = "Wishlist",
              tint = Color.White,
            )
          }
          if (wishlistCount > 0) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 8.dp)
                .size(16.dp)
                .clip(CircleShape)
                .background(FestiveGold),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (wishlistCount > 9) "9+" else wishlistCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.sp,
                  fontWeight = FontWeight.ExtraBold,
                ),
                color = Color(0xFF1F1A00),
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Tactile search bar pill
    Surface(
      onClick = onSearchClick,
      shape = RoundedCornerShape(12.dp),
      color = Color.White,
      shadowElevation = 2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(end = 8.dp)
        .height(48.dp)
        .testTag("home_search_bar"),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Search,
          contentDescription = "Search",
          tint = BrandBlue,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = "Search mobiles, fashion, groceries…",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFF6B778C),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
  selectedCity: String,
  onSelectCity: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "Choose Delivery City in Nepal",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
      )
      Text(
        text = "See delivery speed and offers available in your city.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .height(360.dp),
      ) {
        items(ProductCatalog.nepalCities) { city ->
          val isSelected = city == selectedCity
          ListItem(
            headlineContent = {
              Text(
                text = city,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              )
            },
            supportingContent = {
              Text(
                text = ProductCatalog.deliveryWindowForCity(city),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            leadingContent = {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            trailingContent = {
              if (isSelected) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = "Active",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            },
            modifier = Modifier
              .clickable {
                onSelectCity(city)
                onDismiss()
              }
              .testTag("city_option_${city.lowercase()}"),
          )
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
