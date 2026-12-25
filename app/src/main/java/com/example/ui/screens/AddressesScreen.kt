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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AddressType
import com.example.data.DeliveryAddress
import com.example.data.ProductCatalog
import com.example.data.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DealGreen

@Composable
fun AddressesScreen(
  addressesState: UiState<List<DeliveryAddress>>,
  onBack: () -> Unit,
  onSaveAddress: (
    existingId: String?,
    recipientName: String,
    phone: String,
    province: String,
    city: String,
    area: String,
    landmark: String,
    addressType: AddressType,
    makeDefault: Boolean,
    onComplete: (Boolean) -> Unit,
  ) -> Unit,
  onDeleteAddress: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  var showEditor by remember { mutableStateOf(false) }
  var editingAddress by remember { mutableStateOf<DeliveryAddress?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.navigationBars,
    topBar = {
      Surface(color = BrandBlue, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 4.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("addresses_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
          }
          Text(
            text = "Saved Addresses",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
        }
      }
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingAddress = null
          showEditor = true
        },
        containerColor = BrandBlue,
        contentColor = Color.White,
        modifier = Modifier.testTag("add_address_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Add address")
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      when (addressesState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
        is UiState.Error -> EmptyStateCard(
          title = "Could not load addresses",
          subtitle = addressesState.message,
        )
        is UiState.Success -> {
          val list = addressesState.data
          if (list.isEmpty()) {
            EmptyStateCard(
              title = "No saved addresses",
              subtitle = "Add a Nepal delivery address for faster checkout across all 7 provinces.",
              ctaLabel = "Add Address",
              icon = Icons.Outlined.LocationOn,
              onCtaClick = {
                editingAddress = null
                showEditor = true
              },
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(list, key = { it.id }) { addr ->
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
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
                        Text(addr.recipientName, style = MaterialTheme.typography.titleMedium)
                        Surface(
                          color = MaterialTheme.colorScheme.primaryContainer,
                          shape = RoundedCornerShape(6.dp),
                        ) {
                          Text(
                            text = addr.addressType,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrandBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                          )
                        }
                        if (addr.defaultAddress) {
                          Surface(
                            color = Color(0xFFE7F7EC),
                            shape = RoundedCornerShape(6.dp),
                          ) {
                            Text(
                              text = "DEFAULT",
                              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                              color = DealGreen,
                              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                          }
                        }
                      }
                      Row {
                        IconButton(onClick = {
                          editingAddress = addr
                          showEditor = true
                        }) {
                          Icon(Icons.Filled.Edit, contentDescription = "Edit address")
                        }
                        IconButton(onClick = { onDeleteAddress(addr.id) }) {
                          Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete address",
                            tint = MaterialTheme.colorScheme.error,
                          )
                        }
                      }
                    }
                    Text(
                      text = "${addr.area}${if (addr.landmark.isNotBlank()) ", near ${addr.landmark}" else ""}",
                      style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                      text = "${addr.city}, ${addr.province}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = addr.phone,
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showEditor) {
    AddressEditorDialog(
      existing = editingAddress,
      onDismiss = { showEditor = false },
      onSave = { name, phone, province, city, area, landmark, type, makeDefault ->
        onSaveAddress(
          editingAddress?.id,
          name,
          phone,
          province,
          city,
          area,
          landmark,
          type,
          makeDefault,
        ) { ok ->
          if (ok) showEditor = false
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddressEditorDialog(
  existing: DeliveryAddress?,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, String, AddressType, Boolean) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.recipientName.orEmpty()) }
  var phone by remember { mutableStateOf(existing?.phone ?: "+977-98") }
  var province by remember { mutableStateOf(existing?.province ?: ProductCatalog.nepalProvinces[2]) }
  var city by remember { mutableStateOf(existing?.city ?: "Kathmandu") }
  var area by remember { mutableStateOf(existing?.area.orEmpty()) }
  var landmark by remember { mutableStateOf(existing?.landmark.orEmpty()) }
  var addressType by remember {
    mutableStateOf(AddressType.safeValueOf(existing?.addressType))
  }
  var makeDefault by remember { mutableStateOf(existing?.defaultAddress ?: true) }
  var provinceExpanded by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "Add Nepal Address" else "Edit Address") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it.take(80) },
          label = { Text("Recipient Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it.take(20) },
          label = { Text("Phone (+977-...)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        ExposedDropdownMenuBox(
          expanded = provinceExpanded,
          onExpandedChange = { provinceExpanded = it },
        ) {
          OutlinedTextField(
            value = province,
            onValueChange = {},
            readOnly = true,
            label = { Text("Province") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(provinceExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = provinceExpanded,
            onDismissRequest = { provinceExpanded = false },
          ) {
            ProductCatalog.nepalProvinces.forEach { p ->
              DropdownMenuItem(
                text = { Text(p) },
                onClick = {
                  province = p
                  provinceExpanded = false
                },
              )
            }
          }
        }
        OutlinedTextField(
          value = city,
          onValueChange = { city = it.take(60) },
          label = { Text("City / Municipality") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = area,
          onValueChange = { area = it.take(160) },
          label = { Text("Tole / Street / Ward No.") },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = landmark,
          onValueChange = { landmark = it.take(120) },
          label = { Text("Landmark (Optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AddressType.entries.forEach { type ->
            FilterChip(
              selected = addressType == type,
              onClick = { addressType = type },
              label = { Text(type.label) },
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = makeDefault, onCheckedChange = { makeDefault = it })
          Spacer(modifier = Modifier.width(4.dp))
          Text("Set as default delivery address", style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, phone, province, city, area, landmark, addressType, makeDefault) },
        enabled = name.trim().length >= 2 && phone.trim().length >= 7 && area.trim().length >= 3,
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
