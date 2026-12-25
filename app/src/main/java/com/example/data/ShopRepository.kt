package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ShopRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  private fun sanitizeId(raw: String): String =
    raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item_${UUID.randomUUID().toString().take(8)}" }

  private fun <T> safeSubcollectionFlow(
    userId: String,
    subcollection: String,
    mapper: (List<DocumentSnapshot>) -> T,
  ): Flow<T> = flow {
    val path = "users/$userId/$subcollection"
    emitAll(
      db.collection("users").document(userId).collection(subcollection)
        .snapshots()
        .map { snapshot -> mapper(snapshot.documents) }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  // --- User Profile ---

  fun observeProfile(userId: String): Flow<UserProfile?> = flow {
    val path = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureProfileExists(userId: String, displayName: String, email: String?): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed." }
      val docRef = db.collection("users").document(userId)
      val snap = docRef.get().await()
      if (!snap.exists()) {
        val safeName = displayName.trim().ifBlank { "NepalKart Shopper" }.take(80)
        val payload = buildMap<String, Any> {
          put("userId", uid)
          put("displayName", safeName)
          if (!email.isNullOrBlank()) put("email", email.trim().take(160))
          put("selectedCity", "Kathmandu")
          put("plusCoins", 100L)
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateSelectedCity(userId: String, city: String): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val cleanCity = city.trim().take(60)
      require(cleanCity.length >= 2) { "City name is too short." }
      db.collection("users").document(userId).update(
        mapOf(
          "selectedCity" to cleanCity,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // --- Cart ---

  fun observeCart(userId: String): Flow<List<CartItem>> =
    safeSubcollectionFlow(userId, "cart") { docs ->
      docs.mapNotNull { doc ->
        doc.toObject(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun addToCart(
    userId: String,
    product: CatalogProduct,
    selectedVariant: String,
  ): Result<Unit> {
    val safeProductId = sanitizeId(product.id)
    val path = "users/$userId/cart/$safeProductId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val docRef = db.collection("users").document(userId).collection("cart").document(safeProductId)
      val existing = docRef.get().await()
      val cleanVariant = selectedVariant.trim().take(60)
      if (existing.exists()) {
        val currentQty = (existing.getLong("quantity") ?: 1L).coerceIn(1L, 20L)
        val nextQty = (currentQty + 1L).coerceAtMost(20L)
        val updates = buildMap<String, Any> {
          put("quantity", nextQty)
          put("unitPriceNpr", product.priceNpr.coerceAtLeast(1L))
          put("mrpNpr", product.mrpNpr.coerceAtLeast(product.priceNpr))
          if (cleanVariant.isNotBlank()) put("selectedVariant", cleanVariant)
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.update(updates).await()
      } else {
        val payload = buildMap<String, Any> {
          put("productId", safeProductId)
          put("title", product.title.trim().take(140))
          put("brand", product.brand.trim().take(60))
          put("category", product.category.key.take(40))
          put("unitPriceNpr", product.priceNpr.coerceAtLeast(1L))
          put("mrpNpr", product.mrpNpr.coerceAtLeast(product.priceNpr))
          put("quantity", 1L)
          if (cleanVariant.isNotBlank()) put("selectedVariant", cleanVariant)
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateCartQuantity(userId: String, productId: String, newQty: Long): Result<Unit> {
    val safeId = sanitizeId(productId)
    val path = "users/$userId/cart/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val docRef = db.collection("users").document(userId).collection("cart").document(safeId)
      if (newQty <= 0L) {
        docRef.delete().await()
      } else {
        docRef.update(
          mapOf(
            "quantity" to newQty.coerceIn(1L, 20L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun removeFromCart(userId: String, productId: String): Result<Unit> {
    val safeId = sanitizeId(productId)
    val path = "users/$userId/cart/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      db.collection("users").document(userId).collection("cart").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Wishlist ---

  fun observeWishlist(userId: String): Flow<List<WishlistItem>> =
    safeSubcollectionFlow(userId, "wishlist") { docs ->
      docs.mapNotNull { doc ->
        doc.toObject(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun toggleWishlist(userId: String, product: CatalogProduct, currentlySaved: Boolean): Result<Boolean> {
    val safeId = sanitizeId(product.id)
    val path = "users/$userId/wishlist/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val docRef = db.collection("users").document(userId).collection("wishlist").document(safeId)
      if (currentlySaved) {
        docRef.delete().await()
        Result.success(false)
      } else {
        val payload = mapOf(
          "productId" to safeId,
          "title" to product.title.trim().take(140),
          "brand" to product.brand.trim().take(60),
          "category" to product.category.key.take(40),
          "unitPriceNpr" to product.priceNpr.coerceAtLeast(1L),
          "mrpNpr" to product.mrpNpr.coerceAtLeast(product.priceNpr),
          "createdAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
        Result.success(true)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  // --- Addresses ---

  fun observeAddresses(userId: String): Flow<List<DeliveryAddress>> =
    safeSubcollectionFlow(userId, "addresses") { docs ->
      docs.mapNotNull { doc ->
        doc.toObject(DeliveryAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }.sortedWith(
        compareByDescending<DeliveryAddress> { it.defaultAddress }
          .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
      )
    }

  suspend fun saveAddress(
    userId: String,
    existingId: String?,
    recipientName: String,
    phone: String,
    province: String,
    city: String,
    area: String,
    landmark: String,
    addressType: AddressType,
    makeDefault: Boolean,
  ): Result<Unit> {
    val cleanName = recipientName.trim().take(80)
    val cleanPhone = phone.trim().take(20)
    val cleanProvince = province.trim().take(60)
    val cleanCity = city.trim().take(60)
    val cleanArea = area.trim().take(160)
    val cleanLandmark = landmark.trim().take(120)
    var path = "users/$userId/addresses"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      require(cleanName.length >= 2) { "Enter recipient name (min 2 chars)." }
      require(cleanPhone.length >= 7) { "Enter a valid phone number." }
      require(cleanProvince.length >= 2 && cleanCity.length >= 2) { "Select province and city." }
      require(cleanArea.length >= 3) { "Enter street, ward or tole address." }

      val col = db.collection("users").document(userId).collection("addresses")
      val docRef = if (existingId.isNullOrBlank()) col.document() else col.document(sanitizeId(existingId))
      path = docRef.path

      if (makeDefault) {
        val currentAddresses = col.get().await().documents
        val batch = db.batch()
        currentAddresses.forEach { other ->
          if (other.id != docRef.id && other.getBoolean("defaultAddress") == true) {
            batch.update(
              other.reference,
              mapOf("defaultAddress" to false, "updatedAt" to FieldValue.serverTimestamp()),
            )
          }
        }
        batch.commit().await()
      }

      if (existingId.isNullOrBlank()) {
        val payload = buildMap<String, Any> {
          put("recipientName", cleanName)
          put("phone", cleanPhone)
          put("province", cleanProvince)
          put("city", cleanCity)
          put("area", cleanArea)
          if (cleanLandmark.isNotBlank()) put("landmark", cleanLandmark)
          put("addressType", addressType.name)
          put("defaultAddress", makeDefault)
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
      } else {
        val updates = buildMap<String, Any> {
          put("recipientName", cleanName)
          put("phone", cleanPhone)
          put("province", cleanProvince)
          put("city", cleanCity)
          put("area", cleanArea)
          if (cleanLandmark.isNotBlank()) put("landmark", cleanLandmark)
          put("addressType", addressType.name)
          put("defaultAddress", makeDefault)
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteAddress(userId: String, addressId: String): Result<Unit> {
    val safeId = sanitizeId(addressId)
    val path = "users/$userId/addresses/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      db.collection("users").document(userId).collection("addresses").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Orders ---

  fun observeOrders(userId: String): Flow<List<OrderRecord>> =
    safeSubcollectionFlow(userId, "orders") { docs ->
      docs.mapNotNull { doc ->
        doc.toObject(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun placeOrder(
    userId: String,
    items: List<CartItem>,
    paymentMethod: PaymentMethod,
    addressSnapshot: String,
    city: String,
    couponDiscountNpr: Long,
    clearCartAfter: Boolean,
  ): Result<String> {
    var path = "users/$userId/orders"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      require(items.isNotEmpty()) { "Cart is empty." }

      val subtotal = items.sumOf { it.lineTotalNpr }.coerceAtLeast(1L)
      val clampedDiscount = couponDiscountNpr.coerceIn(0L, subtotal)
      val deliveryFee = if (subtotal >= 1500L) 0L else 120L
      val total = (subtotal - clampedDiscount + deliveryFee).coerceAtLeast(0L)
      val totalQty = items.sumOf { it.quantity }.coerceIn(1L, 200L)
      val first = items.first()
      val summary = items.joinToString(", ") { "${it.title.take(36)} (${it.quantity}x)" }.take(300)
      val orderNumber = "NK-2026-${(1000..9999).random()}"
      val estimated = ProductCatalog.deliveryWindowForCity(city).take(60)
      val cleanAddress = addressSnapshot.trim().take(300).ifBlank { "$city, Nepal" }

      val orderRef = db.collection("users").document(userId).collection("orders").document()
      path = orderRef.path
      val orderPayload = mapOf(
        "orderNumber" to orderNumber,
        "status" to OrderStatus.PLACED.name,
        "paymentMethod" to paymentMethod.name,
        "subtotalNpr" to subtotal,
        "discountNpr" to clampedDiscount,
        "deliveryFeeNpr" to deliveryFee,
        "totalNpr" to total,
        "itemCount" to totalQty,
        "itemsSummary" to summary,
        "addressSnapshot" to cleanAddress,
        "firstProductId" to sanitizeId(first.productId),
        "firstProductTitle" to first.title.trim().take(140),
        "firstProductCategory" to first.category.trim().take(40),
        "estimatedDelivery" to estimated,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )

      val batch = db.batch()
      batch.set(orderRef, orderPayload)
      if (clearCartAfter) {
        val cartCol = db.collection("users").document(userId).collection("cart")
        items.forEach { cartItem ->
          batch.delete(cartCol.document(sanitizeId(cartItem.productId)))
        }
      }
      batch.commit().await()

      // Award NepalKart SuperCoins (2 coins per NPR 100 spent, max 500 per order)
      val coinsEarned = (total / 100L * 2L).coerceIn(5L, 500L)
      try {
        val userRef = db.collection("users").document(userId)
        val snap = userRef.get().await()
        if (snap.exists()) {
          val currentCoins = (snap.getLong("plusCoins") ?: 0L).coerceIn(0L, 1_000_000L)
          val nextCoins = (currentCoins + coinsEarned).coerceAtMost(1_000_000L)
          userRef.update(
            mapOf(
              "plusCoins" to nextCoins,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          ).await()
        }
      } catch (e: CancellationException) {
        throw e
      } catch (_: Exception) {
        // Non-fatal coin bonus failure
      }

      Result.success(orderNumber)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun cancelOrder(userId: String, orderId: String): Result<Unit> {
    val safeId = sanitizeId(orderId)
    val path = "users/$userId/orders/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      db.collection("users").document(userId).collection("orders").document(safeId).update(
        mapOf(
          "status" to OrderStatus.CANCELLED.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  // --- Reviews ---

  fun observeReviews(userId: String): Flow<List<ProductReview>> =
    safeSubcollectionFlow(userId, "reviews") { docs ->
      docs.mapNotNull { doc ->
        doc.toObject(ProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun submitReview(
    userId: String,
    productId: String,
    rating: Int,
    title: String,
    comment: String,
    authorName: String,
  ): Result<Unit> {
    val safeProductId = sanitizeId(productId)
    var path = "users/$userId/reviews"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      val cleanTitle = title.trim().take(100)
      val cleanComment = comment.trim().take(600)
      val cleanAuthor = authorName.trim().ifBlank { "NepalKart Shopper" }.take(80)
      require(cleanTitle.length >= 2) { "Review title must be at least 2 characters." }
      require(cleanComment.length >= 4) { "Write at least a few words about the product." }

      val docRef = db.collection("users").document(userId).collection("reviews").document()
      path = docRef.path
      docRef.set(
        mapOf(
          "productId" to safeProductId,
          "rating" to rating.coerceIn(1, 5).toLong(),
          "title" to cleanTitle,
          "comment" to cleanComment,
          "authorName" to cleanAuthor,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteReview(userId: String, reviewId: String): Result<Unit> {
    val safeId = sanitizeId(reviewId)
    val path = "users/$userId/reviews/$safeId"
    return try {
      val uid = requireUserId()
      check(uid == userId)
      db.collection("users").document(userId).collection("reviews").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }
}
