package com.pulsemusic.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulsemusic.domain.model.SleepTimerOption
import com.pulsemusic.domain.model.Track
import com.pulsemusic.domain.repository.MusicRepository
import com.pulsemusic.player.MusicPlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val repository: MusicRepository,
    val playerController: MusicPlayerController
) : ViewModel() {

    val isCurrentTrackLiked: StateFlow<Boolean> = playerController.uiState
        .map { it.currentTrack?.id }
        .flatMapLatest { id -> if (id == null) flowOf(false) else repository.observeIsLiked(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun toggleLike(track: Track) {
        viewModelScope.launch { repository.toggleLike(track) }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        playerController.setSleepTimer(option)
    }
}
