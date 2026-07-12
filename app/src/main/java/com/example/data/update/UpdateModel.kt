package com.example.data.update

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateInfo(
    @Json(name = "versionCode") val versionCode: Int,
    @Json(name = "downloadUrl") val downloadUrl: String,
    @Json(name = "isForced") val isForced: Boolean
)

sealed interface UpdateState {
    object Idle : UpdateState
    object Checking : UpdateState
    data class UpdateAvailable(val updateInfo: UpdateInfo) : UpdateState
    object NoUpdate : UpdateState
    data class Error(val message: String) : UpdateState
}
