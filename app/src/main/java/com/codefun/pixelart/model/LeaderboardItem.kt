package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class LeaderboardResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("challenge_id")
    val challengeId: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("time_sec")
    val timeSec: Int,
    @SerializedName("score")
    val score: Int,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("deleted_at")
    val deletedAt: String,
    @SerializedName("challenge_dat")
    val challengeDate: String,
    @SerializedName("puzzle_id")
    val puzzleId: Int,
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("coins ")
    val coins : String,
    @SerializedName("premium_until")
    val premiumUntil: String,
): BaseModel()