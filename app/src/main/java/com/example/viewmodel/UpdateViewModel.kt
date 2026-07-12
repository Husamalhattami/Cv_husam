package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.update.UpdateRepository
import com.example.data.update.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpdateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UpdateRepository()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    // Default URL that pointing to the user's Vercel deployment.
    // The user can edit this constant or add it via .env config if needed.
    val updateJsonUrl: String = "https://your-vercel-domain.vercel.app/update.json"

    fun checkForAppUpdates() {
        if (_updateState.value is UpdateState.Checking) return
        _updateState.value = UpdateState.Checking

        viewModelScope.launch {
            val currentVersionCode = BuildConfig.VERSION_CODE
            val result = repository.checkForUpdates(currentVersionCode, updateJsonUrl)
            _updateState.value = result
        }
    }

    fun dismissUpdate() {
        // Only allow dismissing if it's not a forced update
        val state = _updateState.value
        if (state is UpdateState.UpdateAvailable && state.updateInfo.isForced) {
            // Cannot dismiss forced update
            return
        }
        _updateState.value = UpdateState.Idle
    }
}
