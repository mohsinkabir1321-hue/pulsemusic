package com.pulsemusic.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val trending: List<Track> = emptyList(),
    val recentlyPlayed: List<Track> = emptyList(),
    val likedIds: Set<String> = emptySet(),
    val selectedGenre: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MusicRepository,
    val playerController: MusicPlayerController
) : ViewModel() {

    private val _trending = MutableStateFlow<List<Track>>(emptyList())
    private val _loading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)
    private val _selectedGenre = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        _trending,
        _loading,
        _error,
        _selectedGenre,
        repository.observeRecentlyPlayed(12),
        repository.observeLikedTracks()
    ) { trending, loading, error, genre, recents, liked ->
        HomeUiState(
            isLoading = loading,
            error = error,
            trending = trending,
            recentlyPlayed = recents,
            likedIds = liked.map { it.id }.toSet(),
            selectedGenre = genre
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        loadTrending()
    }

    fun loadTrending(genre: String? = _selectedGenre.value) {
        _selectedGenre.value = genre
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.getTrendingTracks(genre = genre)
                .onSuccess { _trending.value = it }
                .onFailure { _error.value = "Could not load tracks. Check your connection and try again." }
            _loading.value = false
        }
    }

    fun playFromTrending(index: Int) {
        playerController.playTracks(_trending.value, index)
    }

    fun playRecent(track: Track) {
        playerController.playTrack(track)
    }

    fun toggleLike(track: Track) {
        viewModelScope.launch { repository.toggleLike(track) }
    }
}
