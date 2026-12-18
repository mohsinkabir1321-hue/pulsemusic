package com.pulsemusic.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulsemusic.data.preferences.UserPreferencesStore
import com.pulsemusic.data.preferences.UserSettings
import com.pulsemusic.domain.model.AudioQuality
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesStore: UserPreferencesStore
) : ViewModel() {

    val settings: StateFlow<UserSettings> = preferencesStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun setAudioQuality(quality: AudioQuality) {
        viewModelScope.launch { preferencesStore.setAudioQuality(quality) }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setEqualizerEnabled(enabled) }
    }
}
