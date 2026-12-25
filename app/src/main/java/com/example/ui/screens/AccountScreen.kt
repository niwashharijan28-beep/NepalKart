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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProductCatalog
import com.example.ui.components.CityPickerSheet
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.FestiveGold
import com.example.ui.theme.NepalCrimson

@Composable
fun AccountScreen(
  displayName: String,
  email: String,
  selectedCity: String,
  plusCoins: Long,
  ordersCount: Int,
  wishlistCount: Int,
  addressesCount: Int,
  onSelectCity: (String) -> Unit,
  onOpenOrders: () -> Unit,
  onOpenWishlist: () -> Unit,
  onOpenAddresses: () -> Unit,
  onSignOut: () -> Unit,
) {
  var showCityPicker by remember { mutableStateOf(false) }
  var showCouponsDialog by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    // Profile Hero Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(Brush.verticalGradient(colors = listOf(BrandBlueDark, BrandBlue)))
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(32.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = displayName.ifBlank { "NepalKart Shopper" },
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
          if (email.isNotBlank()) {
            Text(
              text = email,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.85f),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            color = FestiveGold,
            shape = RoundedCornerShape(50),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = Color(0xFF1F1A00),
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = "$plusCoins SuperCoins",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color(0xFF1F1A00),
              )
            }
          }
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Quick Grid (Orders, Wishlist, Addresses, Coupons)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(
              icon = Icons.Filled.Inventory2,
              title = "Orders",
              subtitle = "$ordersCount placed",
              onClick = onOpenOrders,
              modifier = Modifier
                .weight(1f)
                .testTag("account_orders_tile"),
            )
            QuickTile(
              icon = Icons.Filled.Favorite,
              title = "Wishlist",
              subtitle = "$wishlistCount saved",
              onClick = onOpenWishlist,
              modifier = Modifier
                .weight(1f)
                .testTag("account_wishlist_tile"),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(
              icon = Icons.Filled.LocationOn,
              title = "Addresses",
              subtitle = "$addressesCount saved",
              onClick = onOpenAddresses,
              modifier = Modifier
                .weight(1f)
                .testTag("account_addresses_tile"),
            )
            QuickTile(
              icon = Icons.Filled.LocalOffer,
              title = "Coupons",
              subtitle = "${ProductCatalog.coupons.size} active",
              onClick = { showCouponsDialog = true },
              modifier = Modifier
                .weight(1f)
                .testTag("account_coupons_tile"),
            )
          }
        }
      }

      // Account Settings List
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            ListItem(
              headlineContent = { Text("Delivery City") },
              supportingContent = {
                Text("$selectedCity • ${ProductCatalog.deliveryWindowForCity(selectedCity)}")
              },
              leadingContent = {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = BrandBlue)
              },
              trailingContent = {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
              },
              modifier = Modifier.clickable { showCityPicker = true },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ListItem(
              headlineContent = { Text("Payments Accepted") },
              supportingContent = { Text("eSewa, Khalti, Fonepay QR, Cards & Cash on Delivery") },
              leadingContent = {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = BrandBlue)
              },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ListItem(
              headlineContent = { Text("NepalKart Support") },
              supportingContent = { Text("7-day easy returns • Official Nepal brand warranty") },
              leadingContent = {
                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = BrandBlue)
              },
            )
          }
        }
      }

      // Sign Out
      item {
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
          onClick = onSignOut,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("sign_out_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = null,
            tint = NepalCrimson,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Sign Out",
            color = NepalCrimson,
            style = MaterialTheme.typography.labelLarge,
          )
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

  if (showCouponsDialog) {
    AlertDialog(
      onDismissRequest = { showCouponsDialog = false },
      title = { Text("Active NepalKart Coupons") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          ProductCatalog.coupons.forEach { coupon ->
            Surface(
              color = Color(0xFFFFF8D6),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = coupon.code,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = Color(0xFF3E2D00),
                )
                Text(
                  text = coupon.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF5D4600),
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCouponsDialog = false }) { Text("Close") }
      },
    )
  }
}

@Composable
private fun QuickTile(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
      }
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
