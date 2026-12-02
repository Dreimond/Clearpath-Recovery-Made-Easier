package com.example.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.consumePurchase
import com.android.billingclient.api.queryProductDetails
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DonationTier(
    val productId: String,
    val title: String,
    val description: String,
    val suggestedPrice: String,
    val isPopular: Boolean = false
)

sealed interface DonationStatus {
    data object Idle : DonationStatus
    data object Connecting : DonationStatus
    data object Ready : DonationStatus
    data class StoreNotConfigured(val message: String) : DonationStatus
    data class ThankYou(val tierTitle: String) : DonationStatus
    data class Error(val message: String) : DonationStatus
}

data class DonationUiState(
    val tiers: List<DonationTier> = DonationBillingManager.DEFAULT_TIERS,
    val selectedProductId: String = DonationBillingManager.DEFAULT_TIERS[1].productId,
    val productDetailsById: Map<String, ProductDetails> = emptyMap(),
    val status: DonationStatus = DonationStatus.Idle,
    val completedDonationsCount: Int = 0
) {
    fun displayPriceFor(tier: DonationTier): String {
        return productDetailsById[tier.productId]
            ?.oneTimePurchaseOfferDetails
            ?.formattedPrice
            ?: tier.suggestedPrice
    }

    val isBillingLive: Boolean
        get() = productDetailsById.isNotEmpty()
}

class DonationBillingManager(
    context: Context
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(DonationUiState())
    val state: StateFlow<DonationUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun connectAndLoadProducts() {
        if (billingClient.isReady) {
            scope.launch { queryProducts() }
            return
        }
        _state.update { it.copy(status = DonationStatus.Connecting) }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    scope.launch { queryProducts() }
                } else {
                    _state.update {
                        it.copy(
                            status = DonationStatus.StoreNotConfigured(
                                "Google Play checkout is currently unavailable on this device. You can still send a thank-you note or share ClearPath below."
                            )
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.update {
                    if (it.status is DonationStatus.ThankYou) it
                    else it.copy(status = DonationStatus.Idle)
                }
            }
        })
    }

    fun selectTier(productId: String) {
        _state.update { it.copy(selectedProductId = productId) }
    }

    fun launchDonation(activity: Activity) {
        val current = _state.value
        val productDetails = current.productDetailsById[current.selectedProductId]
        if (!billingClient.isReady || productDetails == null) {
            _state.update {
                it.copy(
                    status = DonationStatus.StoreNotConfigured(
                        "Voluntary tips via Google Play are getting ready and will open here once store checkout is active. Every feature in ClearPath is already completely free and unlocked."
                    )
                )
            }
            return
        }

        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
                )
            )
            .build()

        val result = billingClient.launchBillingFlow(activity, params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK &&
            result.responseCode != BillingClient.BillingResponseCode.USER_CANCELED
        ) {
            _state.update {
                it.copy(
                    status = DonationStatus.Error(
                        result.debugMessage.ifBlank { "Unable to start Google Play checkout." }
                    )
                )
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        scope.launch { consumeDonation(purchase) }
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                // Respect user cancellation silently
            }
            else -> {
                _state.update {
                    it.copy(
                        status = DonationStatus.Error(
                            billingResult.debugMessage.ifBlank { "Purchase could not be completed." }
                        )
                    )
                }
            }
        }
    }

    private suspend fun queryProducts() {
        val products = DEFAULT_TIERS.map { tier ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(tier.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        val result = billingClient.queryProductDetails(params)
        val detailsList = result.productDetailsList.orEmpty()
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK && detailsList.isNotEmpty()) {
            _state.update {
                it.copy(
                    productDetailsById = detailsList.associateBy { pd -> pd.productId },
                    status = DonationStatus.Ready
                )
            }
        } else {
            _state.update {
                it.copy(
                    productDetailsById = emptyMap(),
                    status = DonationStatus.StoreNotConfigured(
                        "Voluntary tips through Google Play will become available shortly. In the meantime, a thank-you note or sharing ClearPath means the world!"
                    )
                )
            }
        }
    }

    private suspend fun consumeDonation(purchase: Purchase) {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        val result = billingClient.consumePurchase(consumeParams)
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val matchedTier = DEFAULT_TIERS.firstOrNull { it.productId in purchase.products }
            _state.update {
                it.copy(
                    completedDonationsCount = it.completedDonationsCount + 1,
                    status = DonationStatus.ThankYou(matchedTier?.title ?: "ClearPath Supporter")
                )
            }
        } else {
            _state.update {
                it.copy(
                    status = DonationStatus.Error("Payment received, but finalizing tip failed. Please retry shortly.")
                )
            }
        }
    }

    fun release() {
        billingClient.endConnection()
        scope.cancel()
    }

    companion object {
        val DEFAULT_TIERS: List<DonationTier> = listOf(
            DonationTier(
                productId = "clearpath_tip_coffee",
                title = "Warm Coffee",
                description = "A small thank-you cup",
                suggestedPrice = "$3"
            ),
            DonationTier(
                productId = "clearpath_tip_supporter",
                title = "Kind Supporter",
                description = "Helps fund monthly updates",
                suggestedPrice = "$5",
                isPopular = true
            ),
            DonationTier(
                productId = "clearpath_tip_builder",
                title = "Keep It Growing",
                description = "Supports new features & feeds",
                suggestedPrice = "$10"
            ),
            DonationTier(
                productId = "clearpath_tip_champion",
                title = "Sustaining Gift",
                description = "Powers long-term maintenance",
                suggestedPrice = "$25"
            )
        )
    }
}
