package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AddressType
import com.example.data.CartItem
import com.example.data.CatalogProduct
import com.example.data.DeliveryAddress
import com.example.data.NepalCoupon
import com.example.data.OrderRecord
import com.example.data.PaymentMethod
import com.example.data.ProductCatalog
import com.example.data.ProductReview
import com.example.data.ShopCategory
import com.example.data.ShopRepository
import com.example.data.SortOption
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RootTab(val label: String) {
  HOME("Home"),
  CATEGORIES("Categories"),
  ORDERS("Orders"),
  CART("Cart"),
  ACCOUNT("Account"),
}

sealed interface AppScreen {
  data object Root : AppScreen
  data class ProductDetail(val productId: String) : AppScreen
  data class Search(val initialCategory: ShopCategory = ShopCategory.ALL, val dealsOnly: Boolean = false) : AppScreen
  data object Wishlist : AppScreen
  data object Addresses : AppScreen
}

data class CheckoutDraft(
  val items: List<CartItem>,
  val clearCartAfter: Boolean,
  val couponCode: String?,
  val discountNpr: Long,
)

class ShopViewModel(
  private val repository: ShopRepository,
  val currentUserId: String,
  private val initialDisplayName: String,
  private val initialEmail: String?,
) : ViewModel() {

  private fun <T> Flow<T>.toUiStateFlow(tag: String, errorLabel: String): StateFlow<UiState<T>> =
    this.map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "$tag failed", rootError)
        emit(UiState.Error(rootError.message ?: errorLabel))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  val profileState: StateFlow<UiState<UserProfile?>> =
    repository.observeProfile(currentUserId).toUiStateFlow("observeProfile", "Failed to load profile")

  val cartState: StateFlow<UiState<List<CartItem>>> =
    repository.observeCart(currentUserId).toUiStateFlow("observeCart", "Failed to load cart")

  val wishlistState: StateFlow<UiState<List<WishlistItem>>> =
    repository.observeWishlist(currentUserId).toUiStateFlow("observeWishlist", "Failed to load wishlist")

  val addressesState: StateFlow<UiState<List<DeliveryAddress>>> =
    repository.observeAddresses(currentUserId).toUiStateFlow("observeAddresses", "Failed to load addresses")

  val ordersState: StateFlow<UiState<List<OrderRecord>>> =
    repository.observeOrders(currentUserId).toUiStateFlow("observeOrders", "Failed to load orders")

  val reviewsState: StateFlow<UiState<List<ProductReview>>> =
    repository.observeReviews(currentUserId).toUiStateFlow("observeReviews", "Failed to load reviews")

  private val _activeTab = MutableStateFlow(RootTab.HOME)
  val activeTab: StateFlow<RootTab> = _activeTab.asStateFlow()

  private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Root))
  val backStack: StateFlow<List<AppScreen>> = _backStack.asStateFlow()

  private val _selectedHomeCategory = MutableStateFlow(ShopCategory.ALL)
  val selectedHomeCategory: StateFlow<ShopCategory> = _selectedHomeCategory.asStateFlow()

  private val _selectedCategoriesTab = MutableStateFlow(ShopCategory.MOBILES)
  val selectedCategoriesTab: StateFlow<ShopCategory> = _selectedCategoriesTab.asStateFlow()

  private val _appliedCoupon = MutableStateFlow<NepalCoupon?>(null)
  val appliedCoupon: StateFlow<NepalCoupon?> = _appliedCoupon.asStateFlow()

  private val _checkoutDraft = MutableStateFlow<CheckoutDraft?>(null)
  val checkoutDraft: StateFlow<CheckoutDraft?> = _checkoutDraft.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

  private val _recentSearches = MutableStateFlow<List<String>>(listOf("5G Phone", "Ilam Tea", "Sneakers"))
  val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureProfileExists(currentUserId, initialDisplayName, initialEmail)
    }
  }

  // --- Navigation ---

  fun selectTab(tab: RootTab) {
    _activeTab.value = tab
    _backStack.value = listOf(AppScreen.Root)
  }

  fun openScreen(screen: AppScreen) {
    _backStack.value = _backStack.value + screen
  }

  fun navigateBack() {
    val stack = _backStack.value
    if (stack.size > 1) {
      _backStack.value = stack.dropLast(1)
    }
  }

  fun openProduct(productId: String) = openScreen(AppScreen.ProductDetail(productId))

  fun openSearch(category: ShopCategory = ShopCategory.ALL, dealsOnly: Boolean = false) =
    openScreen(AppScreen.Search(initialCategory = category, dealsOnly = dealsOnly))

  fun selectHomeCategory(category: ShopCategory) {
    _selectedHomeCategory.value = category
  }

  fun selectCategoriesTab(category: ShopCategory) {
    _selectedCategoriesTab.value = category
  }

  fun recordRecentSearch(query: String) {
    val clean = query.trim()
    if (clean.length < 2) return
    _recentSearches.value = (listOf(clean) + _recentSearches.value.filterNot { it.equals(clean, true) }).take(6)
  }

  // --- Coupons ---

  fun applyCouponCode(rawCode: String, subtotalNpr: Long): Boolean {
    val code = rawCode.trim().uppercase()
    val coupon = ProductCatalog.coupons.firstOrNull { it.code == code }
    if (coupon == null) {
      _toastMessage.tryEmit("Invalid coupon. Try NEPAL10, DASHAIN15, or VALLEY5.")
      return false
    }
    if (subtotalNpr < coupon.minOrderNpr) {
      _toastMessage.tryEmit("Minimum order NPR ${coupon.minOrderNpr} required for ${coupon.code}.")
      return false
    }
    _appliedCoupon.value = coupon
    _toastMessage.tryEmit("Coupon ${coupon.code} applied!")
    return true
  }

  fun clearCoupon() {
    _appliedCoupon.value = null
  }

  fun computeCouponDiscount(subtotalNpr: Long, coupon: NepalCoupon? = _appliedCoupon.value): Long {
    if (coupon == null || subtotalNpr < coupon.minOrderNpr) return 0L
    val raw = (subtotalNpr * coupon.percentOff) / 100L
    return raw.coerceAtMost(coupon.maxDiscountNpr).coerceAtMost(subtotalNpr)
  }

  // --- Mutations ---

  fun updateCity(city: String) {
    viewModelScope.launch {
      val result = repository.updateSelectedCity(currentUserId, city)
      if (result.isSuccess) {
        _toastMessage.tryEmit("Delivery location set to $city")
      } else {
        _toastMessage.tryEmit("Could not update city. Please try again.")
      }
    }
  }

  fun addToCart(product: CatalogProduct, variant: String = product.variants.firstOrNull().orEmpty()) {
    viewModelScope.launch {
      val result = repository.addToCart(currentUserId, product, variant)
      if (result.isSuccess) {
        _toastMessage.tryEmit("Added to cart")
      } else {
        _toastMessage.tryEmit(result.exceptionOrNull()?.message ?: "Could not add to cart")
      }
    }
  }

  fun updateCartQuantity(productId: String, newQty: Long) {
    viewModelScope.launch {
      val result = repository.updateCartQuantity(currentUserId, productId, newQty)
      if (result.isFailure) {
        _toastMessage.tryEmit("Could not update quantity")
      }
    }
  }

  fun removeFromCart(productId: String) {
    viewModelScope.launch {
      val result = repository.removeFromCart(currentUserId, productId)
      if (result.isSuccess) {
        _toastMessage.tryEmit("Removed from cart")
      }
    }
  }

  fun moveToWishlist(item: CartItem) {
    val product = ProductCatalog.findProduct(item.productId) ?: return
    viewModelScope.launch {
      repository.toggleWishlist(currentUserId, product, currentlySaved = false)
      repository.removeFromCart(currentUserId, item.productId)
      _toastMessage.tryEmit("Moved to wishlist")
    }
  }

  fun toggleWishlist(product: CatalogProduct, currentlySaved: Boolean) {
    viewModelScope.launch {
      val result = repository.toggleWishlist(currentUserId, product, currentlySaved)
      result.onSuccess { saved ->
        _toastMessage.tryEmit(if (saved) "Saved to wishlist" else "Removed from wishlist")
      }.onFailure {
        _toastMessage.tryEmit("Could not update wishlist")
      }
    }
  }

  fun startCartCheckout(items: List<CartItem>) {
    if (items.isEmpty()) return
    val subtotal = items.sumOf { it.lineTotalNpr }
    val coupon = _appliedCoupon.value
    val discount = computeCouponDiscount(subtotal, coupon)
    _checkoutDraft.value = CheckoutDraft(
      items = items,
      clearCartAfter = true,
      couponCode = if (discount > 0L) coupon?.code else null,
      discountNpr = discount,
    )
  }

  fun startBuyNowCheckout(product: CatalogProduct, variant: String) {
    val draftItem = CartItem(
      id = product.id,
      productId = product.id,
      title = product.title,
      brand = product.brand,
      category = product.category.key,
      unitPriceNpr = product.priceNpr,
      mrpNpr = product.mrpNpr,
      quantity = 1L,
      selectedVariant = variant,
    )
    _checkoutDraft.value = CheckoutDraft(
      items = listOf(draftItem),
      clearCartAfter = false,
      couponCode = null,
      discountNpr = 0L,
    )
  }

  fun dismissCheckout() {
    _checkoutDraft.value = null
  }

  fun confirmOrder(
    draft: CheckoutDraft,
    paymentMethod: PaymentMethod,
    addressSnapshot: String,
    city: String,
    onSuccess: (String) -> Unit,
  ) {
    if (_isBusy.value) return
    _isBusy.value = true
    viewModelScope.launch {
      val result = repository.placeOrder(
        userId = currentUserId,
        items = draft.items,
        paymentMethod = paymentMethod,
        addressSnapshot = addressSnapshot,
        city = city,
        couponDiscountNpr = draft.discountNpr,
        clearCartAfter = draft.clearCartAfter,
      )
      _isBusy.value = false
      result.onSuccess { orderNumber ->
        _checkoutDraft.value = null
        if (draft.clearCartAfter) _appliedCoupon.value = null
        _toastMessage.tryEmit("Order $orderNumber placed!")
        _backStack.value = listOf(AppScreen.Root)
        _activeTab.value = RootTab.ORDERS
        onSuccess(orderNumber)
      }.onFailure { err ->
        _toastMessage.tryEmit(err.message ?: "Order placement failed")
      }
    }
  }

  fun cancelOrder(orderId: String) {
    viewModelScope.launch {
      val result = repository.cancelOrder(currentUserId, orderId)
      if (result.isSuccess) {
        _toastMessage.tryEmit("Order cancelled")
      } else {
        _toastMessage.tryEmit("Unable to cancel this order")
      }
    }
  }

  fun saveAddress(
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
  ) {
    viewModelScope.launch {
      val result = repository.saveAddress(
        userId = currentUserId,
        existingId = existingId,
        recipientName = recipientName,
        phone = phone,
        province = province,
        city = city,
        area = area,
        landmark = landmark,
        addressType = addressType,
        makeDefault = makeDefault,
      )
      if (result.isSuccess) {
        _toastMessage.tryEmit("Address saved")
        onComplete(true)
      } else {
        _toastMessage.tryEmit(result.exceptionOrNull()?.message ?: "Could not save address")
        onComplete(false)
      }
    }
  }

  fun deleteAddress(addressId: String) {
    viewModelScope.launch {
      val result = repository.deleteAddress(currentUserId, addressId)
      if (result.isSuccess) {
        _toastMessage.tryEmit("Address removed")
      }
    }
  }

  fun submitReview(
    productId: String,
    rating: Int,
    title: String,
    comment: String,
    authorName: String,
    onComplete: (Boolean) -> Unit,
  ) {
    viewModelScope.launch {
      val result = repository.submitReview(currentUserId, productId, rating, title, comment, authorName)
      if (result.isSuccess) {
        _toastMessage.tryEmit("Thanks for your review!")
        onComplete(true)
      } else {
        _toastMessage.tryEmit(result.exceptionOrNull()?.message ?: "Could not submit review")
        onComplete(false)
      }
    }
  }

  fun deleteReview(reviewId: String) {
    viewModelScope.launch {
      val result = repository.deleteReview(currentUserId, reviewId)
      if (result.isSuccess) _toastMessage.tryEmit("Review deleted")
    }
  }

  fun filteredProducts(
    query: String,
    category: ShopCategory,
    sortOption: SortOption,
    minRating: Double,
    dealsOnly: Boolean,
  ): List<CatalogProduct> {
    val q = query.trim().lowercase()
    val filtered = ProductCatalog.products.filter { product ->
      val catMatch = category == ShopCategory.ALL || product.category == category
      val ratingMatch = product.rating >= minRating
      val dealMatch = !dealsOnly || product.isFlashDeal || product.discountPercent >= 25
      val queryMatch = q.isEmpty() ||
        product.title.lowercase().contains(q) ||
        product.brand.lowercase().contains(q) ||
        product.category.label.lowercase().contains(q) ||
        product.tag.lowercase().contains(q)
      catMatch && ratingMatch && dealMatch && queryMatch
    }
    return when (sortOption) {
      SortOption.FEATURED -> filtered.sortedByDescending { it.ratingCount }
      SortOption.PRICE_LOW -> filtered.sortedBy { it.priceNpr }
      SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.priceNpr }
      SortOption.RATING -> filtered.sortedByDescending { it.rating }
      SortOption.DISCOUNT -> filtered.sortedByDescending { it.discountPercent }
    }
  }

  private companion object {
    const val TAG = "ShopViewModel"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
