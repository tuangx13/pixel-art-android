package com.codefun.pixelart.model

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class ShopItem(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("sku")
    val sku: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("kind")
    val kind: String? = null,

    @SerializedName("pack_id")
    val packId: String? = null,

    @SerializedName("amount")
    val amount: Int? = null,

    @SerializedName("ad_required")
    val adRequired: Int? = null,

    @SerializedName("ads_per_purchase")
    val adsPerPurchase: Int? = null,

    @SerializedName("daily_limit")
    val dailyLimit: Int? = null,

    @SerializedName("meta")
    val meta: Any? = null,

    @SerializedName("todayPurchased")
    val todayPurchased: Int? = null,

    @SerializedName("dailyRemaining")
    val dailyRemaining: Int? = null,

    @SerializedName("adCredits")
    val adCredits: Int? = null
) : BaseModel() {
    // Helper functions
    fun isAdRequired(): Boolean = adRequired == 1

    fun canPurchaseToday(): Boolean = (dailyRemaining ?: 0) > 0

    fun hasEnoughAdCredits(): Boolean = (adCredits ?: 0) >= (adsPerPurchase ?: 0)

    fun needsMoreAds(): Int {
        val required = adsPerPurchase ?: 0
        val current = adCredits ?: 0
        return (required - current).coerceAtLeast(0)
    }

    fun getShopIcon(): Int {
       return when (kind){
            ShopKind.FILL.value -> R.drawable.ic_clean
            ShopKind.BOOM.value -> R.drawable.ic_bomb
            ShopKind.FIND.value -> R.drawable.ic_find
           else -> R.drawable.ic_clean
       }
    }
}

enum class ShopKind(val value : String){
    FILL("fill"),
    BOOM("boom"),
    FIND("find"),
}