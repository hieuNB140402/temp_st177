package com.lovecouple.avatar.maker.core.service
import com.lovecouple.avatar.maker.data.model.PartAPI
import retrofit2.Response
import retrofit2.http.GET
interface ApiService {
    @GET("/api/ST177_FingerPlay")
    suspend fun getAllData(): Response<List<PartAPI>>
}