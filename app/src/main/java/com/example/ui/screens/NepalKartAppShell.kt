package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOutUser
import com.example.data.ProductCatalog
import com.example.data.UiState
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.NepalCrimson
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.RootTab
import com.example.ui.viewmodel.ShopViewModel

@Composable
fun NepalKartAppShell(
  viewModel: ShopViewModel,
  fallbackDisplayName: String,
  fallbackEmail: String,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  val snackbarHostState = remember { SnackbarHostState() }

  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val backStack by viewModel.backStack.collectAsStateWithLifecycle()
  val profileState by viewModel.profileState.collectAsStateWithLifecycle()
  val cartState by viewModel.cartState.collectAsStateWithLifecycle()
  val wishlistState by viewModel.wishlistState.collectAsStateWithLifecycle()
  val addressesState by viewModel.addressesState.collectAsStateWithLifecycle()
  val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
  val reviewsState by viewModel.reviewsState.collectAsStateWithLifecycle()
  val homeCategory by viewModel.selectedHomeCategory.collectAsStateWithLifecycle()
  val categoriesTabCategory by viewModel.selectedCategoriesTab.collectAsStateWithLifecycle()
  val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
  val checkoutDraft by viewModel.checkoutDraft.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

  LaunchedEffect(Unit) {
    viewModel.toastMessage.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val profile = (profileState as? UiState.Success)?.data
  val selectedCity = profile?.selectedCity?.takeIf { it.isNotBlank() } ?: "Kathmandu"
  val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: fallbackDisplayName
  val email = profile?.email?.takeIf { it.isNotBlank() } ?: fallbackEmail
  val plusCoins = profile?.plusCoins ?: 100L

  val cartItems = (cartState as? UiState.Success)?.data.orEmpty()
  val cartCount = cartItems.sumOf { it.quantity }.toInt()
  val wishlistedIds = (wishlistState as? UiState.Success)?.data?.map { it.productId }?.toSet().orEmpty()
  val addresses = (addressesState as? UiState.Success)?.data.orEmpty()
  val ordersCount = (ordersState as? UiState.Success)?.data?.size ?: 0
  val allReviews = (reviewsState as? UiState.Success)?.data.orEmpty()

  val currentScreen = backStack.lastOrNull() ?: AppScreen.Root

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 840.dp

    Scaffold(
      snackbarHost = { SnackbarHost(snackbarHostState) },
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.navigationBars,
      bottomBar = {
        if (!useRail && currentScreen is AppScreen.Root) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
          ) {
            RootTab.entries.forEach { tab ->
              val selected = activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  TabIconWithBadge(tab = tab, selected = selected, cartCount = cartCount)
                },
                label = { Text(tab.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = BrandBlue,
                  selectedTextColor = BrandBlue,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail && currentScreen is AppScreen.Root) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            RootTab.entries.forEach { tab ->
              val selected = activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = { TabIconWithBadge(tab = tab, selected = selected, cartCount = cartCount) },
                label = { Text(tab.label) },
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f)) {
          when (currentScreen) {
            is AppScreen.Root -> when (activeTab) {
              RootTab.HOME -> HomeScreen(
                selectedCity = selectedCity,
                plusCoins = plusCoins,
                selectedCategory = homeCategory,
                wishlistedIds = wishlistedIds,
                onSelectCity = viewModel::updateCity,
                onSelectCategory = viewModel::selectHomeCategory,
                onOpenSearch = { cat, deals -> viewModel.openSearch(cat, deals) },
                onOpenWishlist = { viewModel.openScreen(AppScreen.Wishlist) },
                onOpenProduct = viewModel::openProduct,
                onToggleWishlist = viewModel::toggleWishlist,
                onAddToCart = { viewModel.addToCart(it) },
              )

              RootTab.CATEGORIES -> CategoriesScreen(
                selectedCategory = categoriesTabCategory,
                wishlistedIds = wishlistedIds,
                onSelectCategory = viewModel::selectCategoriesTab,
                onOpenSearch = { cat -> viewModel.openSearch(cat, false) },
                onOpenProduct = viewModel::openProduct,
                onToggleWishlist = viewModel::toggleWishlist,
                onAddToCart = { viewModel.addToCart(it) },
              )

              RootTab.ORDERS -> OrdersScreen(
                ordersState = ordersState,
                onCancelOrder = viewModel::cancelOrder,
                onOpenProduct = viewModel::openProduct,
                onExploreClick = { viewModel.selectTab(RootTab.HOME) },
              )

              RootTab.CART -> CartScreen(
                cartState = cartState,
                appliedCoupon = appliedCoupon,
                onComputeCouponDiscount = viewModel::computeCouponDiscount,
                onApplyCoupon = viewModel::applyCouponCode,
                onClearCoupon = viewModel::clearCoupon,
                onUpdateQty = viewModel::updateCartQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onMoveToWishlist = viewModel::moveToWishlist,
                onOpenProduct = viewModel::openProduct,
                onPlaceOrderClick = viewModel::startCartCheckout,
                onExploreClick = { viewModel.selectTab(RootTab.HOME) },
              )

              RootTab.ACCOUNT -> AccountScreen(
                displayName = displayName,
                email = email,
                selectedCity = selectedCity,
                plusCoins = plusCoins,
                ordersCount = ordersCount,
                wishlistCount = wishlistedIds.size,
                addressesCount = addresses.size,
                onSelectCity = viewModel::updateCity,
                onOpenOrders = { viewModel.selectTab(RootTab.ORDERS) },
                onOpenWishlist = { viewModel.openScreen(AppScreen.Wishlist) },
                onOpenAddresses = { viewModel.openScreen(AppScreen.Addresses) },
                onSignOut = {
                  signOutUser(credentialManager = credentialManager, scope = scope)
                },
              )
            }

            is AppScreen.Search -> SearchScreen(
              initialCategory = currentScreen.initialCategory,
              initialDealsOnly = currentScreen.dealsOnly,
              recentSearches = recentSearches,
              wishlistedIds = wishlistedIds,
              onRecordSearch = viewModel::recordRecentSearch,
              filterProducts = viewModel::filteredProducts,
              onBack = viewModel::navigateBack,
              onOpenProduct = viewModel::openProduct,
              onToggleWishlist = viewModel::toggleWishlist,
              onAddToCart = { viewModel.addToCart(it) },
            )

            is AppScreen.ProductDetail -> {
              val product = ProductCatalog.findProduct(currentScreen.productId)
              if (product != null) {
                ProductDetailScreen(
                  product = product,
                  selectedCity = selectedCity,
                  isWishlisted = product.id in wishlistedIds,
                  reviews = allReviews.filter { it.productId == product.id },
                  authorName = displayName,
                  onSelectCity = viewModel::updateCity,
                  onBack = viewModel::navigateBack,
                  onToggleWishlist = { viewModel.toggleWishlist(product, product.id in wishlistedIds) },
                  onAddToCart = { variant -> viewModel.addToCart(product, variant) },
                  onBuyNow = { variant -> viewModel.startBuyNowCheckout(product, variant) },
                  onOpenCart = { viewModel.selectTab(RootTab.CART) },
                  onSubmitReview = { rating, title, comment, author, done ->
                    viewModel.submitReview(product.id, rating, title, comment, author, done)
                  },
                  onDeleteReview = viewModel::deleteReview,
                )
              } else {
                viewModel.navigateBack()
              }
            }

            is AppScreen.Wishlist -> WishlistScreen(
              wishlistState = wishlistState,
              onBack = viewModel::navigateBack,
              onOpenProduct = viewModel::openProduct,
              onRemoveWishlist = { viewModel.toggleWishlist(it, currentlySaved = true) },
              onAddToCart = { viewModel.addToCart(it) },
            )

            is AppScreen.Addresses -> AddressesScreen(
              addressesState = addressesState,
              onBack = viewModel::navigateBack,
              onSaveAddress = viewModel::saveAddress,
              onDeleteAddress = viewModel::deleteAddress,
            )
          }
        }
      }
    }
  }

  val draft = checkoutDraft
  if (draft != null) {
    CheckoutSheet(
      draft = draft,
      selectedCity = selectedCity,
      addresses = addresses,
      isBusy = isBusy,
      onManageAddresses = { viewModel.openScreen(AppScreen.Addresses) },
      onConfirmOrder = { method, addressSnapshot, city ->
        viewModel.confirmOrder(draft, method, addressSnapshot, city) {}
      },
      onDismiss = viewModel::dismissCheckout,
    )
  }
}

@Composable
private fun TabIconWithBadge(
  tab: RootTab,
  selected: Boolean,
  cartCount: Int,
) {
  val icon = when (tab) {
    RootTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    RootTab.CATEGORIES -> if (selected) Icons.Filled.Category else Icons.Outlined.Category
    RootTab.ORDERS -> if (selected) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
    RootTab.CART -> if (selected) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart
    RootTab.ACCOUNT -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
  }
  if (tab == RootTab.CART && cartCount > 0) {
    BadgedBox(
      badge = {
        Badge(containerColor = NepalCrimson) {
          Text(if (cartCount > 9) "9+" else cartCount.toString())
        }
      }
    ) {
      Icon(icon, contentDescription = tab.label)
    }
  } else {
    Icon(icon, contentDescription = tab.label)
  }
}
