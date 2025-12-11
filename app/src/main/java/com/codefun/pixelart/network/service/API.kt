package com.codefun.pixelart.network.service


import com.codefun.pixelart.model.CompleteAdsRewardRequest
import com.codefun.pixelart.model.CompleteAdsRewardResponse
import com.codefun.pixelart.model.ChallengeDaily
import com.codefun.pixelart.model.ClaimResponse
import com.codefun.pixelart.model.ClaimX2Request
import com.codefun.pixelart.model.ConfigResponse
import com.codefun.pixelart.model.CreateAdsRewardRequest
import com.codefun.pixelart.model.CreateAdsRewardResponse
import com.codefun.pixelart.model.CreatePuzzleResponse
import com.codefun.pixelart.model.CreateResponse
import com.codefun.pixelart.model.DetailProgressResponse
import com.codefun.pixelart.model.GrantAdsRequest
import com.codefun.pixelart.model.GrantAdsResponse
import com.codefun.pixelart.model.LeaderboardResponse
import com.codefun.pixelart.model.LoginGGRequest
import com.codefun.pixelart.model.LoginRequest
import com.codefun.pixelart.model.LoginResponse
import com.codefun.pixelart.model.MyWorkResponse
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PastChallenge
import com.codefun.pixelart.model.PlayPuzzleResponse
import com.codefun.pixelart.model.ProbabilitiesResponse
import com.codefun.pixelart.model.ProcessDB
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.model.RefreshTokenRequest
import com.codefun.pixelart.model.RefreshTokenResponse
import com.codefun.pixelart.model.Result
import com.codefun.pixelart.model.SettingRequest
import com.codefun.pixelart.model.SettingResponse
import com.codefun.pixelart.model.PurchaseAdsRequest
import com.codefun.pixelart.model.PurchaseAdsResponse
import com.codefun.pixelart.model.ShopItem
import com.codefun.pixelart.model.SpinRequest
import com.codefun.pixelart.model.SpinResponse
import com.codefun.pixelart.model.StartRequest
import com.codefun.pixelart.model.StartResponse
import com.codefun.pixelart.model.UpdatePuzzleRequest
import com.codefun.pixelart.model.UseToolRequest
import com.codefun.pixelart.model.Wallet
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface API {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<Result<LoginResponse>>

    @POST("auth/google")
    suspend fun loginWithGG(
        @Body request: LoginGGRequest
    ): Response<Result<LoginResponse>>

    @GET("user/wallet")
    suspend fun getUserWallet(): Response<Result<Wallet>>

    @POST("auth/get-started")
    suspend fun getStarted(
        @Body request: StartRequest
    ): Response<Result<StartResponse>>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<Result<RefreshTokenResponse>>

    @GET("packs")
    suspend fun getPacks(
        @Query("q") q: String? = null,
        @Query("tag") tag: String? = null,
        @Query("limit") limit: Int = 20
    ): Response<Result<List<Pack>?>>

    @GET("packs/{id}/puzzles")
    suspend fun getDetailPack(
        @Path("id") packId: Int? = null,
        @Query("limit") limit: Int = 20
    ): Response<Result<List<Puzzle>?>>

    @GET("user-puzzles")
    suspend fun getMyPuzzles(
        @Query("limit") limit: Int = 10
    ): Response<Result<List<MyWorkResponse>?>>

    @GET("puzzles/{id}/play")
    suspend fun playPuzzles(
        @Path("id") puzzleId: Int? = null,
    ): Response<Result<PlayPuzzleResponse>>

    @PATCH("user-puzzles/{id}")
    suspend fun updatePuzzles(
        @Path("id") userPuzzleId: Int? = null,
        @Body request: UpdatePuzzleRequest
    ): Response<Result<String>>

    @GET("user-puzzles/{id}")
    suspend fun getDetailProgress(
        @Path("id") userPuzzleId: Int? = null,
    ): Response<Result<DetailProgressResponse>>

    @PATCH("user-puzzles/{id}/finish")
    suspend fun finishPuzzle(
        @Path("id") userPuzzleId: Int? = null,
    ): Response<Result<ProcessDB>>

    @PATCH("user-puzzles/{id}/claim")
    suspend fun claim(
        @Path("id") userPuzzleId: Int? = null,
    ): Response<Result<ClaimResponse>>

    @PATCH("user-puzzles/{id}/claimx2")
    suspend fun claimX2(
        @Path("id") userPuzzleId: Int? = null,
        @Body request: ClaimX2Request
    ): Response<Result<ClaimResponse>>

    @PATCH("puzzles/{id}/tool")
    suspend fun useTool(
        @Path("id") userPuzzleId: Int? = null,
        @Body request: UseToolRequest
    ): Response<Result<String>>

    @PATCH("user/me")
    suspend fun changeSetting(
        @Body request: SettingRequest
    ): Response<Result<String>>

    @GET("user/me")
    suspend fun getSetting(): Response<Result<SettingResponse>>

    @GET("lucky/probabilities")
    suspend fun getProbabilities(
        @Query("wheel") wheel: String = "daily"
    ): Response<Result<ProbabilitiesResponse>>

    @GET("lucky/config")
    suspend fun getConfig(
        @Query("wheel") wheel: String = "daily"
    ): Response<Result<ConfigResponse>>

    @GET("challenges/daily")
    suspend fun getChallengeDaily(): Response<Result<ChallengeDaily>>

    @GET("challenges")
    suspend fun getPastChallengeDaily(
        @Query("q") q: String? = null,
    ): Response<Result<List<PastChallenge>?>>

    @POST("lucky/spin")
    suspend fun getInfoSpin(
        @Body request: SpinRequest
    ): Response<Result<SpinResponse>>

    @GET("challenges/leaderboard")
    suspend fun getLeaderboard(
        @Query("challenge_id") challengeId: Int = 14,
        @Query("limit") limit: Int = 50
    ): Response<Result<List<LeaderboardResponse>>>

    @POST("challenges/submit")
    suspend fun submitResult(): Response<Result<List<LeaderboardResponse>>>

    @GET("puzzles/mine")
    suspend fun getCreatePuzzle(): Response<Result<List<CreatePuzzleResponse>>>

    @Multipart
    @POST("medias/upload")
    suspend fun createPuzzle(
        @Part file: MultipartBody.Part
    ): Response<Result<CreateResponse>>

    /** ============================ Shop =================================*/

    @GET("shops/catalogs")
    suspend fun getShopItems(): Response<Result<List<ShopItem>>>

    @POST("shops/ads-purchase")
    suspend fun purchaseAds(
        @Body request: PurchaseAdsRequest
    ): Response<Result<PurchaseAdsResponse>>

    @POST("shops/ads-grant")
    suspend fun grantAds(
        @Body request: GrantAdsRequest
    ): Response<Result<GrantAdsResponse>>

    /** ============================ Reward =================================*/

    @POST("ads/request")
    suspend fun createAdsReward(
        @Body request: CreateAdsRewardRequest
    ): Response<Result<CreateAdsRewardResponse>>

    @POST("ads/complete")
    suspend fun completeAdsReward(
        @Body request: CompleteAdsRewardRequest
    ): Response<Result<CompleteAdsRewardResponse>>
}