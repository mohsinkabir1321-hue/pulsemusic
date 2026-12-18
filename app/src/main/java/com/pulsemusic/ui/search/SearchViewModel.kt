package com.pulsemusic.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulsemusic.domain.model.Track
import com.pulsemusic.domain.repository.MusicRepository
import com.pulsemusic.player.MusicPlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val results: List<Track> = emptyList(),
    val likedIds: Set<String> = emptySet()
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MusicRepository,
    val playerController: MusicPlayerController
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _loading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _results = MutableStateFlow<List<Track>>(emptyList())

    val uiState: StateFlow<SearchUiState> = combine(
        _query, _loading, _error, _results, repository.observeLikedTracks()
    ) { q, loading, error, results, liked ->
        SearchUiState(q, loading, error, results, liked.map { it.id }.toSet())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    init {
        viewModelScope.launch {
            _query
                .debounce(350L)
                .distinctUntilChanged()
                .collectLatest { q ->
                    if (q.isBlank()) {
                        _results.value = emptyList()
                        _error.value = null
                        _loading.value = false
                    } else {
                        performSearch(q)
                    }
                }
        }
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun retry() {
        val q = _query.value
        if (q.isNotBlank()) viewModelScope.launch { performSearch(q) }
    }

    private suspend fun performSearch(query: String) {
        _loading.value = true
        _error.value = null
        repository.searchTracks(query)
            .onSuccess { _results.value = it }
            .onFailure { _error.value = "Search failed. Please try again." }
        _loading.value = false
    }

    fun playResult(index: Int) {
        playerController.playTracks(_results.value, index)
    }

    fun toggleLike(track: Track) {
        viewModelScope.launch { repository.toggleLike(track) }
    }
}
