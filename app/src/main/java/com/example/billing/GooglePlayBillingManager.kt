package com.example.billing

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.data.ServerSubscriptionEntitlement
import com.example.data.SubscriptionTier
import com.example.data.YouTubeLiveDiscoveryService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "PlayBillingManager"

object PlayBillingProductIds {
    const val MONTHLY_SUB = "murugan_devotee_plus_monthly"
    const val ANNUAL_SUB = "murugan_devotee_plus_annual"
    const val FAMILY_SUB = "murugan_family_sanctum_annual"
    const val LEARNING_PASS_INAPP = "murugan_scripture_learning_pass"

    val subscriptionIds: List<String> = listOf(MONTHLY_SUB, ANNUAL_SUB, FAMILY_SUB)
    val oneTimeIds: List<String> = listOf(LEARNING_PASS_INAPP)

    fun productIdForTier(tier: SubscriptionTier): String? = when (tier) {
        SubscriptionTier.MONTHLY -> MONTHLY_SUB
        SubscriptionTier.ANNUAL -> ANNUAL_SUB
        SubscriptionTier.FAMILY -> FAMILY_SUB
        SubscriptionTier.LEARNING_PASS -> LEARNING_PASS_INAPP
        SubscriptionTier.FREE, SubscriptionTier.SANDBOX_PREMIUM -> null
    }

    fun isSubscription(productId: String): Boolean = productId in subscriptionIds

    fun buildPlayManageSubscriptionUri(packageName: String, productId: String? = null): Uri {
        val base = "https://play.google.com/store/account/subscriptions"
        val query = if (!productId.isNullOrBlank()) {
            "?sku=${Uri.encode(productId)}&package=${Uri.encode(packageName)}"
        } else {
            "?package=${Uri.encode(packageName)}"
        }
        return Uri.parse(base + query)
    }
}

enum class PlayBillingConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    UNAVAILABLE
}

data class EffectiveMembershipState(
    val effectiveTier: SubscriptionTier,
    val isProductionVerified: Boolean,
    val isSandboxPreview: Boolean,
    val statusBadge: String,
    val activeProductId: String? = null,
    val expiresAtMillis: Long = 0L
)

/**
 * Pure zero-trust entitlement resolver:
 * NEVER trusts client-side profile `subscriptionTier` for paid tiers (MONTHLY, ANNUAL, FAMILY, LEARNING_PASS).
 * Paid tiers are unlocked EXCLUSIVELY by server-verified Firestore `/users/{uid}/entitlements` documents
 * whose status is ACTIVE, GRACE_PERIOD, or CANCELLED_UNTIL_EXPIRY and not expired.
 */
object EntitlementResolver {
    fun resolve(
        serverEntitlements: List<ServerSubscriptionEntitlement>,
        clientProfileTierRaw: String,
        nowMillis: Long = System.currentTimeMillis()
    ): EffectiveMembershipState {
        val activeServer = serverEntitlements
            .filter { it.isCurrentlyActive(nowMillis) }
            .maxByOrNull { it.expiresAtMillis }

        if (activeServer != null) {
            val tier = SubscriptionTier.fromRaw(activeServer.planId)
            if (tier != SubscriptionTier.FREE && tier != SubscriptionTier.SANDBOX_PREMIUM) {
                val badge = when (activeServer.status) {
                    "GRACE_PERIOD" -> "Active (Payment Grace Period · Google Play)"
                    "CANCELLED_UNTIL_EXPIRY" -> "Cancelled · Active Until Period End"
                    else -> "Server-Verified Active (${activeServer.provider})"
                }
                return EffectiveMembershipState(
                    effectiveTier = tier,
                    isProductionVerified = true,
                    isSandboxPreview = false,
                    statusBadge = badge,
                    activeProductId = activeServer.productId.ifBlank { PlayBillingProductIds.productIdForTier(tier) },
                    expiresAtMillis = activeServer.expiresAtMillis
                )
            }
        }

        // Check if user had a recently expired/on-hold entitlement so we communicate clearly
        val expiredOrHold = serverEntitlements.firstOrNull {
            it.verifiedServerSide && (it.status == "EXPIRED" || it.status == "ON_HOLD" || it.status == "REVOKED" || (it.expiresAtMillis in 1..nowMillis))
        }
        val clientTier = SubscriptionTier.fromRaw(clientProfileTierRaw)
        if (clientTier == SubscriptionTier.SANDBOX_PREMIUM) {
            return EffectiveMembershipState(
                effectiveTier = SubscriptionTier.SANDBOX_PREMIUM,
                isProductionVerified = false,
                isSandboxPreview = true,
                statusBadge = "SANDBOX PREVIEW ONLY — No Real Charge"
            )
        }

        val freeBadge = if (expiredOrHold != null) {
            "Free Devotee · Previous ${expiredOrHold.planId} subscription ${expiredOrHold.status.lowercase()}"
        } else {
            "Free Devotee · Core Devotional Features Always Free"
        }
        return EffectiveMembershipState(
            effectiveTier = SubscriptionTier.FREE,
            isProductionVerified = false,
            isSandboxPreview = false,
            statusBadge = freeBadge
        )
    }
}

/**
 * Production Google Play Billing Library (billing-ktx 7.1.1) client manager.
 *
 * - Queries live localized ProductDetails from Google Play when configured on Play Console.
 * - Launches official Google Play purchase sheet via [launchPurchaseFlow].
 * - Restores SUBS + INAPP purchases via [restorePlayPurchases].
 * - Never grants premium locally: forwards every purchaseToken to the server-side
 *   `verifyPlayPurchase` Cloud Function endpoint, which verifies via Google Play Developer API
 *   and writes authoritative read-only `/users/{uid}/entitlements/{productId}` records.
 */
class GooglePlayBillingManager(
    context: Context,
    private val serverVerifyEndpointUrl: String = "",
    private val idTokenProvider: suspend () -> String? = { null },
    private val onStatusMessage: (String) -> Unit = {}
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val _connectionState = MutableStateFlow(PlayBillingConnectionState.DISCONNECTED)
    val connectionState: StateFlow<PlayBillingConnectionState> = _connectionState.asStateFlow()

    private val _productDetailsById = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
    val productDetailsById: StateFlow<Map<String, ProductDetails>> = _productDetailsById.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    fun startConnection() {
        if (_connectionState.value == PlayBillingConnectionState.CONNECTED ||
            _connectionState.value == PlayBillingConnectionState.CONNECTING
        ) return
        _connectionState.value = PlayBillingConnectionState.CONNECTING
        runCatching {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _connectionState.value = PlayBillingConnectionState.CONNECTED
                        queryAllProductDetails()
                    } else {
                        _connectionState.value = PlayBillingConnectionState.UNAVAILABLE
                        Log.w(TAG, "Play Billing unavailable: ${billingResult.debugMessage}")
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _connectionState.value = PlayBillingConnectionState.DISCONNECTED
                }
            })
        }.onFailure { err ->
            _connectionState.value = PlayBillingConnectionState.UNAVAILABLE
            Log.w(TAG, "BillingClient startConnection failed", err)
        }
    }

    fun queryAllProductDetails() {
        if (!billingClient.isReady) return

        val subsProducts = PlayBillingProductIds.subscriptionIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val subsParams = QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build()
        billingClient.queryProductDetailsAsync(subsParams) { result, detailsList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val merged = _productDetailsById.value.toMutableMap()
                detailsList.forEach { merged[it.productId] = it }
                _productDetailsById.value = merged
            }
        }

        val inappProducts = PlayBillingProductIds.oneTimeIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val inappParams = QueryProductDetailsParams.newBuilder().setProductList(inappProducts).build()
        billingClient.queryProductDetailsAsync(inappParams) { result, detailsList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val merged = _productDetailsById.value.toMutableMap()
                detailsList.forEach { merged[it.productId] = it }
                _productDetailsById.value = merged
            }
        }
    }

    /**
     * Launches the official Google Play purchase sheet when product details are published on Play Console.
     * Returns false cleanly when running without Play Console products so the UI can show transparent disclosure.
     */
    fun launchPurchaseFlow(activity: Activity, tier: SubscriptionTier): Boolean {
        val productId = PlayBillingProductIds.productIdForTier(tier) ?: return false
        val details = _productDetailsById.value[productId]
        if (!billingClient.isReady || details == null) {
            onStatusMessage(
                "Google Play SKU '$productId' is not live on Play Console yet. Use Sandbox Preview for zero-charge UI testing."
            )
            return false
        }
        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (PlayBillingProductIds.isSubscription(productId)) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                onStatusMessage("No active Play subscription base plan offer found for '$productId'.")
                return false
            }
            productDetailsParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            onStatusMessage("Play Billing could not start (${result.debugMessage}). No charge was made.")
            return false
        }
        return true
    }

    fun restorePlayPurchases(onComplete: (Int, String) -> Unit) {
        if (!billingClient.isReady) {
            onComplete(0, "Google Play Billing service not connected on this device; checking server entitlements.")
            return
        }
        var foundCount = 0
        val subsParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        billingClient.queryPurchasesAsync(subsParams) { subRes, subPurchases ->
            if (subRes.responseCode == BillingClient.BillingResponseCode.OK) {
                subPurchases.forEach { purchase ->
                    foundCount++
                    submitPurchaseForServerVerification(purchase, "SUBS")
                }
            }
            val inappParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
            billingClient.queryPurchasesAsync(inappParams) { inappRes, inappPurchases ->
                if (inappRes.responseCode == BillingClient.BillingResponseCode.OK) {
                    inappPurchases.forEach { purchase ->
                        foundCount++
                        submitPurchaseForServerVerification(purchase, "INAPP")
                    }
                }
                val msg = if (foundCount > 0) {
                    "Submitted $foundCount Google Play receipt(s) for server-side verification."
                } else {
                    "No active Google Play purchases found on this Play account."
                }
                onComplete(foundCount, msg)
            }
        }
    }

    fun openPlaySubscriptionManagement(context: Context, productId: String? = null) {
        val uri = PlayBillingProductIds.buildPlayManageSubscriptionUri(context.packageName, productId)
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            onStatusMessage("Open Google Play → Payments & subscriptions to manage or cancel subscriptions.")
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases.orEmpty().forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        val productId = purchase.products.firstOrNull().orEmpty()
                        val type = if (PlayBillingProductIds.isSubscription(productId)) "SUBS" else "INAPP"
                        submitPurchaseForServerVerification(purchase, type)
                    } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
                        onStatusMessage("Payment pending with Google Play. Access activates once server receipt verification completes.")
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                onStatusMessage("Purchase cancelled. No charge was made.")
            }
            else -> {
                onStatusMessage("Play Billing error (${billingResult.responseCode}): ${billingResult.debugMessage}")
            }
        }
    }

    private fun submitPurchaseForServerVerification(purchase: Purchase, purchaseType: String) {
        val productId = purchase.products.firstOrNull().orEmpty()
        if (!YouTubeLiveDiscoveryService.isSafeHttpsEndpoint(serverVerifyEndpointUrl)) {
            onStatusMessage(
                "Purchase token received for '$productId'. Deploy `/functions/index.js` (`verifyPlayPurchase`) to activate server-verified entitlement."
            )
            return
        }
        scope.launch {
            val idToken = runCatching { idTokenProvider() }.getOrNull()
            if (idToken.isNullOrBlank()) {
                onStatusMessage("Please sign in with Google before verifying Play Billing receipts.")
                return@launch
            }
            val payload = JSONObject().apply {
                put("productId", productId)
                put("purchaseToken", purchase.purchaseToken)
                put("purchaseType", purchaseType)
            }
            val req = Request.Builder()
                .url(serverVerifyEndpointUrl)
                .header("Authorization", "Bearer $idToken")
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            val message = withContext(Dispatchers.IO) {
                runCatching {
                    httpClient.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            "Google Play receipt verified on server! Entitlement syncing from Firestore."
                        } else {
                            "Server receipt verification failed (HTTP ${resp.code}). Entitlement not granted locally."
                        }
                    }
                }.getOrElse { err ->
                    "Unable to reach receipt verifier: ${err.localizedMessage ?: "offline"}. Retry Restore Purchases when online."
                }
            }
            onStatusMessage(message)
        }
    }

    fun endConnection() {
        runCatching { billingClient.endConnection() }
        _connectionState.value = PlayBillingConnectionState.DISCONNECTED
    }
}
