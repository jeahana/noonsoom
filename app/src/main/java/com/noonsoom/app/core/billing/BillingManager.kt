package com.noonsoom.app.core.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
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
import com.noonsoom.app.core.datastore.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class BillingUiState(
    val formattedPrice: String? = null,
    val isProductAvailable: Boolean = false,
    val isProcessing: Boolean = false,
    val statusMessage: String? = null
)

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: UserPreferencesRepository
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _uiState = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    private var proProductDetails: ProductDetails? = null

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    init {
        connectAndSync(showFeedbackOnRestore = false)
    }

    fun connectAndSync(showFeedbackOnRestore: Boolean = false) {
        if (billingClient.isReady) {
            queryProductDetails()
            queryExistingPurchases(showFeedback = showFeedbackOnRestore)
            return
        }

        if (showFeedbackOnRestore) {
            _uiState.update { it.copy(isProcessing = true) }
        }

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails()
                    queryExistingPurchases(showFeedback = showFeedbackOnRestore)
                } else if (showFeedbackOnRestore) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            statusMessage = "Google Play 결제 서비스에 연결할 수 없습니다."
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                if (showFeedbackOnRestore) {
                    _uiState.update { it.copy(isProcessing = false) }
                }
            }
        })
    }

    fun launchProPurchase(activity: Activity) {
        val details = proProductDetails
        if (!billingClient.isReady || details == null) {
            connectAndSync(showFeedbackOnRestore = false)
            _uiState.update {
                it.copy(statusMessage = "결제 상품을 불러오는 중입니다. Play 스토어 등록 후 잠시 뒤 다시 시도해 주세요.")
            }
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _uiState.update {
                it.copy(statusMessage = "결제 화면을 열지 못했습니다. (코드: ${result.responseCode})")
            }
        }
    }

    fun restorePurchases() {
        connectAndSync(showFeedbackOnRestore = true)
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    handlePurchases(purchases, notifySuccess = true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _uiState.update { it.copy(statusMessage = "결제가 취소되었습니다.") }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch { preferencesRepository.setProUnlocked(true) }
                _uiState.update { it.copy(statusMessage = "이미 Pro를 보유하고 있어 복원되었습니다.") }
            }
            else -> {
                _uiState.update { it.copy(statusMessage = "결제 처리 중 오류가 발생했습니다. (코드: ${result.responseCode})") }
            }
        }
    }

    private fun queryProductDetails() {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PRODUCT_ID_PRO)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val found = detailsList.firstOrNull { it.productId == PRODUCT_ID_PRO }
                proProductDetails = found
                val price = found?.oneTimePurchaseOfferDetails?.formattedPrice
                _uiState.update {
                    it.copy(
                        formattedPrice = price,
                        isProductAvailable = found != null
                    )
                }
            }
        }
    }

    private fun queryExistingPurchases(showFeedback: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                if (showFeedback) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            statusMessage = "구매 내역 조회에 실패했습니다."
                        )
                    }
                }
                return@queryPurchasesAsync
            }

            val hasPro = purchases.any { purchase ->
                purchase.products.contains(PRODUCT_ID_PRO) &&
                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED
            }

            if (hasPro) {
                handlePurchases(purchases, notifySuccess = false)
                if (showFeedback) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            statusMessage = "EyeBreath Pro 구매 내역이 복원되었습니다."
                        )
                    }
                }
            } else if (showFeedback) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = "복원할 구매 내역이 없습니다."
                    )
                }
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>, notifySuccess: Boolean) {
        purchases.forEach { purchase ->
            if (purchase.products.contains(PRODUCT_ID_PRO) &&
                purchase.purchaseState == Purchase.PurchaseState.PURCHASED
            ) {
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(ackParams) { ackResult ->
                        if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            scope.launch { preferencesRepository.setProUnlocked(true) }
                            if (notifySuccess) {
                                _uiState.update { it.copy(statusMessage = "EyeBreath Pro가 활성화되었습니다!") }
                            }
                        }
                    }
                } else {
                    scope.launch { preferencesRepository.setProUnlocked(true) }
                    if (notifySuccess) {
                        _uiState.update { it.copy(statusMessage = "EyeBreath Pro가 활성화되었습니다!") }
                    }
                }
            }
        }
    }

    companion object {
        const val PRODUCT_ID_PRO = "eyebreath_pro"
        const val DEFAULT_PRICE_DISPLAY = "$1.99"

        // TODO: 배포 전 실제 호스팅된 개인정보처리방침 URL(GitHub Pages / Notion 등)로 교체
        const val PRIVACY_POLICY_URL = "https://example.com/eyebreath/privacy"
    }
}
