package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.BannerAsyncImage
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.FestiveGold

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = onAuthSuccess,
      onUnauthenticated = {},
      scope = scope,
    )
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(BrandBlueDark, BrandBlue, Color(0xFF0A397A))
        )
      )
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 520.dp)
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Brand Header
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 12.dp),
      ) {
        Surface(
          color = Color.White,
          shape = RoundedCornerShape(20.dp),
          shadowElevation = 6.dp,
          modifier = Modifier.size(68.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.ShoppingBag,
              contentDescription = "NepalKart logo",
              tint = BrandBlue,
              modifier = Modifier.size(36.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "NepalKart",
            style = MaterialTheme.typography.displaySmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontStyle = FontStyle.Italic,
            ),
            color = Color.White,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Surface(color = FestiveGold, shape = RoundedCornerShape(6.dp)) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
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
                  fontSize = 9.sp,
                  fontWeight = FontWeight.ExtraBold,
                ),
                color = Color(0xFF1F1A00),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Nepal's everyday online shopping destination",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.86f),
          textAlign = TextAlign.Center,
        )
      }

      // Hero Showcase Card
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          shadowElevation = 10.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box {
            BannerAsyncImage(
              drawableRes = R.drawable.img_banner_festive,
              contentDescription = "Festive shopping showcase",
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            )
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(Color(0xCC041B44), Color(0x33041B44), Color.Transparent)
                  )
                )
            )
            Column(
              modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(18.dp),
            ) {
              Surface(
                color = FestiveGold,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "ALL 7 PROVINCES",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                  ),
                  color = Color(0xFF1F1A00),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Shop Smarter\nAcross Nepal",
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                ),
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "NPR prices • Express delivery",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
              )
            }
          }
        }

        // Value Props Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          AuthBenefitChip(Icons.Filled.LocalShipping, "Fast Delivery")
          AuthBenefitChip(Icons.Filled.Payments, "eSewa & COD")
          AuthBenefitChip(Icons.Filled.Shield, "100% Genuine")
        }
      }

      // Sign-in CTA Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "Welcome to NepalKart",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF121826),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Sign in to sync your cart, wishlist, addresses, and orders securely across devices.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF4F5A6E),
            textAlign = TextAlign.Center,
          )
          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              color = Color(0xFFFFEBEE),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = errorMessage ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC62828),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = {
              errorMessage = null
              isLoading = true
              onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                  isLoading = false
                  onAuthSuccess()
                },
                onAuthError = { msg ->
                  isLoading = false
                  errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = {
                  isLoading = false
                },
              )
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = BrandBlue,
              contentColor = Color.White,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("google_sign_in_button"),
          ) {
            if (isLoading) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp),
              )
            } else {
              Text(
                text = "Sign in with Google",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Protected by Google Sign-In • NPR Currency",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF6B778C),
          )
        }
      }
    }
  }
}

@Composable
private fun AuthBenefitChip(icon: ImageVector, label: String) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.width(96.dp),
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = FestiveGold,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = Color.White,
      textAlign = TextAlign.Center,
    )
  }
}
