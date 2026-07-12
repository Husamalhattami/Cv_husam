package com.example.data.update

import retrofit2.http.GET
import retrofit2.http.Url

interface UpdateApiService {
    @GET
    suspend fun fetchUpdateInfo(@Url url: String): UpdateInfo
}
