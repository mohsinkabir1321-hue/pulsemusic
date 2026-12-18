package com.pulsemusic.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulsemusic.domain.model.Playlist
import com.pulsemusic.domain.model.Track
import com.pulsemusic.domain.repository.MusicRepository
import com.pulsemusic.player.MusicPlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val likedTracks: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val localTracks: List<Track> = emptyList(),
    val isScanningLocal: Boolean = false
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: MusicRepository,
    val playerController: MusicPlayerController
) : ViewModel() {

    private val _localTracks = MutableStateFlow<List<Track>>(emptyList())
    private val _isScanning = MutableStateFlow(false)

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeLikedTracks(),
        repository.observePlaylists(),
        _localTracks,
        _isScanning
    ) { liked, playlists, local, scanning ->
        LibraryUiState(liked, playlists, local, scanning)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun scanLocalFiles() {
        viewModelScope.launch {
            _isScanning.value = true
            repository.getLocalAudioTracks().onSuccess { _localTracks.value = it }
            _isScanning.value = false
        }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.createPlaylist(name) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun toggleLike(track: Track) {
        viewModelScope.launch { repository.toggleLike(track) }
    }

    fun playTracks(tracks: List<Track>, index: Int) {
        playerController.playTracks(tracks, index)
    }
}
