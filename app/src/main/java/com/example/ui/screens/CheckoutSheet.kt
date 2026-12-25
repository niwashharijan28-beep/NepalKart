package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DeliveryAddress
import com.example.data.PaymentMethod
import com.example.data.ProductCatalog
import com.example.ui.components.formatNpr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen
import com.example.ui.theme.OrangeAccent
import com.example.ui.viewmodel.CheckoutDraft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutSheet(
  draft: CheckoutDraft,
  selectedCity: String,
  addresses: List<DeliveryAddress>,
  isBusy: Boolean,
  onManageAddresses: () -> Unit,
  onConfirmOrder: (PaymentMethod, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var paymentMethod by remember { mutableStateOf(PaymentMethod.COD) }
  var selectedAddressId by remember(addresses) {
    mutableStateOf(addresses.firstOrNull { it.defaultAddress }?.id ?: addresses.firstOrNull()?.id)
  }

  val activeAddress = addresses.firstOrNull { it.id == selectedAddressId }
  val deliveryCity = activeAddress?.city ?: selectedCity
  val addressSnapshot = activeAddress?.shortSummary() ?: "$selectedCity, Nepal"
  val subtotal = draft.items.sumOf { it.lineTotalNpr }
  val deliveryFee = if (subtotal >= 1500L) 0L else 120L
  val payable = (subtotal - draft.discountNpr + deliveryFee).coerceAtLeast(0L)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text("Checkout", style = MaterialTheme.typography.headlineSmall)

      // Delivery Address
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Delivery Address", style = MaterialTheme.typography.titleMedium)
          TextButton(onClick = {
            onDismiss()
            onManageAddresses()
          }) {
            Text(if (addresses.isEmpty()) "Add Address" else "Manage")
          }
        }
        if (addresses.isEmpty()) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.LocationOn, contentDescription = null, tint = BrandBlue)
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Using city default: $selectedCity, Nepal",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                  text = ProductCatalog.deliveryWindowForCity(selectedCity),
                  style = MaterialTheme.typography.labelSmall,
                  color = DealGreen,
                )
              }
            }
          }
        } else {
          addresses.forEach { addr ->
            val chosen = addr.id == selectedAddressId
            Surface(
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(
                width = if (chosen) 1.5.dp else 1.dp,
                color = if (chosen) BrandBlue else MaterialTheme.colorScheme.outlineVariant,
              ),
              color = if (chosen) BrandBlue.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { selectedAddressId = addr.id },
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RadioButton(selected = chosen, onClick = { selectedAddressId = addr.id })
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${addr.recipientName} • ${addr.addressType}",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = addr.shortSummary(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = addr.phone,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      HorizontalDivider()

      // Nepal Payment Methods
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Payment Method (Nepal)", style = MaterialTheme.typography.titleMedium)
        PaymentMethod.entries.forEach { method ->
          val selected = method == paymentMethod
          val icon = when (method) {
            PaymentMethod.COD -> Icons.Filled.Payments
            PaymentMethod.ESEWA, PaymentMethod.KHALTI -> Icons.Filled.AccountBalanceWallet
            PaymentMethod.FONEPAY -> Icons.Filled.QrCode2
            PaymentMethod.CARD -> Icons.Filled.CreditCard
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
              width = if (selected) 1.5.dp else 1.dp,
              color = if (selected) BrandBlue else MaterialTheme.colorScheme.outlineVariant,
            ),
            color = if (selected) BrandBlue.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .fillMaxWidth()
              .clickable { paymentMethod = method }
              .testTag("payment_option_${method.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(selected = selected, onClick = { paymentMethod = method })
              Icon(icon, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(method.label, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = method.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      HorizontalDivider()

      // Final Summary
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Items (${draft.items.sumOf { it.quantity }})", style = MaterialTheme.typography.bodyMedium)
          Text(formatNpr(subtotal), style = MaterialTheme.typography.bodyMedium)
        }
        if (draft.discountNpr > 0L) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Coupon (${draft.couponCode ?: "Promo"})", style = MaterialTheme.typography.bodyMedium, color = DealGreen)
            Text("- ${formatNpr(draft.discountNpr)}", style = MaterialTheme.typography.bodyMedium, color = DealGreen)
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Delivery", style = MaterialTheme.typography.bodyMedium)
          Text(
            text = if (deliveryFee == 0L) "FREE" else formatNpr(deliveryFee),
            style = MaterialTheme.typography.bodyMedium,
            color = if (deliveryFee == 0L) DealGreen else MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Total Payable", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
          Text(formatNpr(payable), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onDismiss,
          enabled = !isBusy,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(0.38f)
            .height(50.dp),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = { onConfirmOrder(paymentMethod, addressSnapshot, deliveryCity) },
          enabled = !isBusy,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
          modifier = Modifier
            .weight(0.62f)
            .height(50.dp)
            .testTag("confirm_order_button"),
        ) {
          if (isBusy) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
          } else {
            Text("Confirm Order", color = Color.White, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}
