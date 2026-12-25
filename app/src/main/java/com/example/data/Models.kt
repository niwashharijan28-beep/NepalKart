package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

// --- Firestore Persisted Models (1:1 parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val selectedCity: String = "Kathmandu",
  val plusCoins: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CartItem(
  @DocumentId val id: String = "",
  val productId: String = "",
  val title: String = "",
  val brand: String = "",
  val category: String = "",
  val unitPriceNpr: Long = 0L,
  val mrpNpr: Long = 0L,
  val quantity: Long = 1L,
  val selectedVariant: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val lineTotalNpr: Long get() = unitPriceNpr * quantity
  val lineMrpNpr: Long get() = mrpNpr * quantity
  val lineSavingsNpr: Long get() = (mrpNpr - unitPriceNpr).coerceAtLeast(0L) * quantity
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
  @DocumentId val id: String = "",
  val productId: String = "",
  val title: String = "",
  val brand: String = "",
  val category: String = "",
  val unitPriceNpr: Long = 0L,
  val mrpNpr: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

enum class AddressType(val label: String) {
  HOME("Home"),
  WORK("Work"),
  OTHER("Other");

  companion object {
    fun safeValueOf(raw: String?): AddressType =
      entries.firstOrNull { it.name == raw } ?: HOME
  }
}

@Keep
@IgnoreExtraProperties
data class DeliveryAddress(
  @DocumentId val id: String = "",
  val recipientName: String = "",
  val phone: String = "",
  val province: String = "",
  val city: String = "",
  val area: String = "",
  val landmark: String = "",
  val addressType: String = AddressType.HOME.name,
  val defaultAddress: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun shortSummary(): String =
    listOf(recipientName, area, city, province).filter { it.isNotBlank() }.joinToString(", ")
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
  PLACED("Order Placed", 0),
  PACKED("Packed", 1),
  SHIPPED("Shipped", 2),
  DELIVERED("Delivered", 3),
  CANCELLED("Cancelled", -1);

  companion object {
    fun safeValueOf(raw: String?): OrderStatus =
      entries.firstOrNull { it.name == raw } ?: PLACED
  }
}

enum class PaymentMethod(val label: String, val subtitle: String) {
  COD("Cash on Delivery", "Pay when your order arrives"),
  ESEWA("eSewa Wallet", "Instant Nepal digital wallet"),
  KHALTI("Khalti Digital Wallet", "Fast & secure wallet payment"),
  FONEPAY("Fonepay QR", "Scan & pay from any Nepal bank"),
  CARD("Debit / Credit Card", "Visa, Mastercard & UnionPay");

  companion object {
    fun safeValueOf(raw: String?): PaymentMethod =
      entries.firstOrNull { it.name == raw } ?: COD
  }
}

@Keep
@IgnoreExtraProperties
data class OrderRecord(
  @DocumentId val id: String = "",
  val orderNumber: String = "",
  val status: String = OrderStatus.PLACED.name,
  val paymentMethod: String = PaymentMethod.COD.name,
  val subtotalNpr: Long = 0L,
  val discountNpr: Long = 0L,
  val deliveryFeeNpr: Long = 0L,
  val totalNpr: Long = 0L,
  val itemCount: Long = 1L,
  val itemsSummary: String = "",
  val addressSnapshot: String = "",
  val firstProductId: String = "",
  val firstProductTitle: String = "",
  val firstProductCategory: String = "",
  val estimatedDelivery: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val parsedStatus: OrderStatus get() = OrderStatus.safeValueOf(status)
  val parsedPayment: PaymentMethod get() = PaymentMethod.safeValueOf(paymentMethod)
  val canCancel: Boolean
    get() = parsedStatus == OrderStatus.PLACED || parsedStatus == OrderStatus.PACKED
}

@Keep
@IgnoreExtraProperties
data class ProductReview(
  @DocumentId val id: String = "",
  val productId: String = "",
  val rating: Long = 5L,
  val title: String = "",
  val comment: String = "",
  val authorName: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

// --- Catalog Domain Models (Bundled Local Storefront) ---

enum class ShopCategory(val key: String, val label: String) {
  ALL("all", "All"),
  MOBILES("mobiles", "Mobiles"),
  ELECTRONICS("electronics", "Electronics"),
  FASHION("fashion", "Fashion"),
  HOME("home", "Home"),
  APPLIANCES("appliances", "Appliances"),
  BEAUTY("beauty", "Beauty"),
  GROCERY("grocery", "Grocery"),
  SPORTS("sports", "Sports");

  companion object {
    fun fromKey(key: String): ShopCategory =
      entries.firstOrNull { it.key == key } ?: MOBILES
  }
}

enum class SortOption(val label: String) {
  FEATURED("Popularity"),
  PRICE_LOW("Price: Low to High"),
  PRICE_HIGH("Price: High to Low"),
  RATING("Customer Rating"),
  DISCOUNT("Best Discount"),
}

data class CatalogProduct(
  val id: String,
  val title: String,
  val brand: String,
  val category: ShopCategory,
  val priceNpr: Long,
  val mrpNpr: Long,
  val rating: Double,
  val ratingCount: Int,
  val tag: String,
  val assured: Boolean = true,
  val freeDelivery: Boolean = true,
  val isFlashDeal: Boolean = false,
  val variants: List<String> = emptyList(),
  val highlights: List<String> = emptyList(),
  val specs: List<Pair<String, String>> = emptyList(),
  val description: String = "",
  val iconKey: String = "phone",
) {
  val discountPercent: Int
    get() = if (mrpNpr > priceNpr && mrpNpr > 0) {
      (((mrpNpr - priceNpr) * 100.0) / mrpNpr).toInt().coerceIn(1, 90)
    } else 0
}

data class PromoBanner(
  val id: String,
  val eyebrow: String,
  val title: String,
  val subtitle: String,
  val cta: String,
  val targetCategory: ShopCategory,
  val drawableResName: String,
  val isLightTheme: Boolean = false,
)

data class NepalCoupon(
  val code: String,
  val description: String,
  val percentOff: Int,
  val maxDiscountNpr: Long,
  val minOrderNpr: Long,
)
