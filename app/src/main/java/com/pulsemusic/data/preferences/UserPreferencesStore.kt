package com.pulsemusic.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pulsemusic.domain.model.AudioQuality
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "pulse_music_prefs")

data class UserSettings(
    val audioQuality: AudioQuality = AudioQuality.NORMAL,
    val equalizerEnabled: Boolean = false
)

@Singleton
class UserPreferencesStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val EQUALIZER_ENABLED = booleanPreferencesKey("equalizer_enabled")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val qualityName = prefs[Keys.AUDIO_QUALITY] ?: AudioQuality.NORMAL.name
        val quality = runCatching { AudioQuality.valueOf(qualityName) }
            .getOrDefault(AudioQuality.NORMAL)
        UserSettings(
            audioQuality = quality,
            equalizerEnabled = prefs[Keys.EQUALIZER_ENABLED] ?: false
        )
    }

    suspend fun setAudioQuality(quality: AudioQuality) {
        context.dataStore.edit { it[Keys.AUDIO_QUALITY] = quality.name }
    }

    suspend fun setEqualizerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EQUALIZER_ENABLED] = enabled }
    }
}
