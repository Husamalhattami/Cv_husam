package com.example.data.update

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class UpdateRepository {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    // Using a placeholder base URL as the full URL will be passed to @Url
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://localhost/") 
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val apiService = retrofit.create(UpdateApiService::class.java)

    suspend fun checkForUpdates(currentVersionCode: Int, url: String): UpdateState {
        if (url.isBlank() || url.startsWith("https://your-vercel-domain")) {
            return UpdateState.Error("رابط التحقق من التحديثات غير مهيأ")
        }
        return try {
            val updateInfo = apiService.fetchUpdateInfo(url)
            if (updateInfo.versionCode > currentVersionCode) {
                UpdateState.UpdateAvailable(updateInfo)
            } else {
                UpdateState.NoUpdate
            }
        } catch (e: Exception) {
            Log.e("UpdateRepository", "Error checking for updates", e)
            UpdateState.Error(e.localizedMessage ?: "فشل الاتصال بالخادم للتحقق من التحديثات")
        }
    }
}
