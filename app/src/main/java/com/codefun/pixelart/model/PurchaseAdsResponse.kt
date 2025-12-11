package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName


data class PurchaseAdsResponse(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("order_no")
    val orderNo: String? = null,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("item_id")
    val itemId: Int? = null,

    @SerializedName("provider")
    val provider: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("currency")
    val currency: String? = null,

    @SerializedName("amount_micros")
    val amountMicros: Long? = null,

    @SerializedName("store_sku")
    val storeSku: String? = null,

    @SerializedName("purchase_token")
    val purchaseToken: String? = null,

    @SerializedName("entitlement_granted_at")
    val entitlementGrantedAt: String? = null,

    @SerializedName("client_order_id")
    val clientOrderId: String? = null,

    @SerializedName("meta")
    val meta: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
): BaseModel()