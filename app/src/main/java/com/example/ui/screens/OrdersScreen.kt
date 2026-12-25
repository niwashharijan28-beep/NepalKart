package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderRecord
import com.example.data.OrderStatus
import com.example.data.ProductCatalog
import com.example.data.ShopCategory
import com.example.data.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductStudioArtwork
import com.example.ui.components.formatNpr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen
import com.example.ui.theme.NepalCrimson

@Composable
fun OrdersScreen(
  ordersState: UiState<List<OrderRecord>>,
  onCancelOrder: (String) -> Unit,
  onOpenProduct: (String) -> Unit,
  onExploreClick: () -> Unit,
) {
  var orderToCancel by remember { mutableStateOf<OrderRecord?>(null) }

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
          text = "My Orders",
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
        )
        if (ordersState is UiState.Success) {
          Text(
            text = "${ordersState.data.size} total",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }
    }

    when (ordersState) {
      is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      is UiState.Error -> EmptyStateCard(
        title = "Could not load orders",
        subtitle = ordersState.message,
        ctaLabel = "Back to Home",
        onCtaClick = onExploreClick,
      )
      is UiState.Success -> {
        val orders = ordersState.data
        if (orders.isEmpty()) {
          EmptyStateCard(
            title = "No orders yet",
            subtitle = "Your placed orders and live delivery timeline across Nepal will appear here.",
            ctaLabel = "Start Shopping",
            icon = Icons.Outlined.Inventory2,
            onCtaClick = onExploreClick,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(orders, key = { it.id }) { order ->
              OrderCard(
                order = order,
                onViewProduct = { onOpenProduct(order.firstProductId) },
                onCancelClick = { orderToCancel = order },
              )
            }
          }
        }
      }
    }
  }

  val pending = orderToCancel
  if (pending != null) {
    AlertDialog(
      onDismissRequest = { orderToCancel = null },
      title = { Text("Cancel Order?") },
      text = {
        Text("Are you sure you want to cancel order ${pending.orderNumber}? This action cannot be undone.")
      },
      confirmButton = {
        Button(onClick = {
          onCancelOrder(pending.id)
          orderToCancel = null
        }) {
          Text("Cancel Order")
        }
      },
      dismissButton = {
        TextButton(onClick = { orderToCancel = null }) {
          Text("Keep Order")
        }
      },
    )
  }
}

@Composable
private fun OrderCard(
  order: OrderRecord,
  onViewProduct: () -> Unit,
  onCancelClick: () -> Unit,
) {
  val status = order.parsedStatus
  val statusColor = when (status) {
    OrderStatus.CANCELLED -> NepalCrimson
    OrderStatus.DELIVERED -> DealGreen
    else -> BrandBlue
  }
  val product = ProductCatalog.findProduct(order.firstProductId)

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("order_card_${order.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = order.orderNumber,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          color = statusColor.copy(alpha = 0.12f),
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = statusColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ProductStudioArtwork(
          category = ShopCategory.fromKey(order.firstProductCategory),
          iconKey = product?.iconKey ?: "home",
          brand = product?.brand ?: "NepalKart",
          iconSize = 30.dp,
          showBrandPill = false,
          modifier = Modifier
            .size(66.dp)
            .clip(RoundedCornerShape(12.dp)),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = order.itemsSummary,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${order.parsedPayment.label} • ${order.itemCount} item(s)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatNpr(order.totalNpr),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          )
        }
      }

      if (status != OrderStatus.CANCELLED) {
        OrderTrackingTimeline(currentStep = status.stepIndex)
      }

      Text(
        text = "Delivering to: ${order.addressSnapshot} (${order.estimatedDelivery})",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onViewProduct,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text("View Item")
        }
        if (order.canCancel) {
          TextButton(
            onClick = onCancelClick,
            modifier = Modifier
              .weight(1f)
              .testTag("cancel_order_${order.id}"),
          ) {
            Text("Cancel", color = NepalCrimson, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun OrderTrackingTimeline(currentStep: Int) {
  val labels = listOf("Placed", "Packed", "Shipped", "Delivered")
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    labels.forEachIndexed { index, label ->
      val reached = index <= currentStep
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(2.dp)
              .background(
                if (index == 0) Color.Transparent
                else if (reached) DealGreen
                else MaterialTheme.colorScheme.outlineVariant
              )
          )
          Box(
            modifier = Modifier
              .size(12.dp)
              .clip(CircleShape)
              .background(if (reached) DealGreen else MaterialTheme.colorScheme.outlineVariant)
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .height(2.dp)
              .background(
                if (index == labels.lastIndex) Color.Transparent
                else if (index < currentStep) DealGreen
                else MaterialTheme.colorScheme.outlineVariant
              )
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
          ),
          color = if (reached) DealGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
