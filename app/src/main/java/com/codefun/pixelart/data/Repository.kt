package com.codefun.pixelart.data

import com.codefun.pixelart.base.BaseRepository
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
import com.codefun.pixelart.network.service.API
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class Repository @Inject constructor(
    var apiService: API
): BaseRepository() {

    suspend fun getStarted(request: StartRequest): Result<StartResponse> = safeCallApi {
        apiService.getStarted(request)
    }

    suspend fun login(loginRequest: LoginRequest): Result<LoginResponse> = safeCallApi {
        apiService.login(loginRequest)
    }

    suspend fun loginGG(request: LoginGGRequest): Result<LoginResponse> = safeCallApi {
        apiService.loginWithGG(request)
    }

    suspend fun getUserWallet(): Result<Wallet> = safeCallApi {
        apiService.getUserWallet()
    }

    suspend fun useTool(id: Int, request: UseToolRequest): Result<String> = safeCallApi {
        apiService.useTool(id,request)
    }

    suspend fun getPacks(): Result<List<Pack>?> = safeCallApi {
        apiService.getPacks()
    }

    suspend fun getMyPuzzles(): Result<List<MyWorkResponse>?> = safeCallApi {
        apiService.getMyPuzzles()
    }

    suspend fun playPuzzle(puzzleId: Int): Result<PlayPuzzleResponse> = safeCallApi {
        apiService.playPuzzles(puzzleId)
    }

    suspend fun finishPuzzle(id: Int): Result<ProcessDB> = safeCallApi {
        apiService.finishPuzzle(id)
    }

    suspend fun claim(id: Int): Result<ClaimResponse> = safeCallApi {
        apiService.claim(id)
    }

    suspend fun claimX2(id: Int,request: ClaimX2Request): Result<ClaimResponse> = safeCallApi {
        apiService.claimX2(id,request)
    }

    suspend fun updatePuzzles(userPuzzleId: Int,updatePuzzleRequest: UpdatePuzzleRequest): Result<String> = safeCallApi {
        apiService.updatePuzzles(userPuzzleId,updatePuzzleRequest)
    }

    suspend fun getChallengeDaily(): Result<ChallengeDaily> = safeCallApi {
        apiService.getChallengeDaily()
    }

    suspend fun getPastChallengeDaily(): Result<List<PastChallenge>?> = safeCallApi {
        apiService.getPastChallengeDaily()
    }

    suspend fun getSetting(): Result<SettingResponse> = safeCallApi {
        apiService.getSetting()
    }

    suspend fun getConfig(): Result<ConfigResponse> = safeCallApi {
        apiService.getConfig()
    }

    suspend fun getProbabilities(): Result<ProbabilitiesResponse> = safeCallApi {
        apiService.getProbabilities()
    }

    suspend fun changeSetting(settingRequest: SettingRequest): Result<String> = safeCallApi {
        apiService.changeSetting(settingRequest)
    }

    suspend fun getDetailProgress(id: Int): Result<DetailProgressResponse> = safeCallApi {
        apiService.getDetailProgress(userPuzzleId = id)
    }

    suspend fun getDetailPack(id: Int): Result<List<Puzzle>?> = safeCallApi {
        apiService.getDetailPack(id)
    }

    suspend fun getInfoSpin(spinRequest: SpinRequest): Result<SpinResponse> = safeCallApi {
        apiService.getInfoSpin(spinRequest)
    }

    suspend fun getLeaderboard(): Result<List<LeaderboardResponse>> = safeCallApi {
        apiService.getLeaderboard()
    }

    suspend fun getCreatePuzzle(): Result<List<CreatePuzzleResponse>> = safeCallApi {
        apiService.getCreatePuzzle()
    }

    // Sửa lại function này để nhận File và upload đúng kiểu
    suspend fun createPuzzle(imageFile: File): Result<CreateResponse> = safeCallApi {
        // Tạo RequestBody từ File
        val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())

        // Tạo MultipartBody.Part với tên trường là "file"
        val filePart = MultipartBody.Part.createFormData("file", imageFile.name, requestFile)

        // Gọi hàm uploadMedia đã định nghĩa trong API interface
        apiService.createPuzzle(filePart)
    }

    suspend fun getShopItems(): Result<List<ShopItem>> = safeCallApi {
        apiService.getShopItems()
    }

    suspend fun purchaseAds(request: PurchaseAdsRequest): Result<PurchaseAdsResponse> = safeCallApi {
        apiService.purchaseAds(request)
    }

    suspend fun grantAds(request: GrantAdsRequest): Result<GrantAdsResponse> = safeCallApi {
        apiService.grantAds(request)
    }

    suspend fun createAdsReward(request: CreateAdsRewardRequest): Result<CreateAdsRewardResponse> = safeCallApi {
        apiService.createAdsReward(request)
    }

    suspend fun completeAdsReward(request: CompleteAdsRewardRequest): Result<CompleteAdsRewardResponse> = safeCallApi {
        apiService.completeAdsReward(request)
    }
}