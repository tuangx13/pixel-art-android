package com.codefun.pixelart.data.remote

import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseRemoteData
import com.codefun.pixelart.base.BaseResponseModel
import com.codefun.pixelart.network.service.API
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SampleRemoteData @Inject constructor(
    var apiService: API
) : BaseRemoteData() {

/*    suspend fun test(): Flow<BaseResponseModel<BaseModel>> = safeCallApiWithFlow(
        call = { apiService.getSample() }
    )*/
}