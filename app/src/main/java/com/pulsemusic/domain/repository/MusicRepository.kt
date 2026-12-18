package com.pulsemusic.domain.repository

import com.pulsemusic.domain.model.Playlist
import com.pulsemusic.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    // Remote streaming catalog (swappable implementation)
    suspend fun getTrendingTracks(genre: String? = null, limit: Int = 25, offset: Int = 0): Result<List<Track>>
    suspend fun searchTracks(query: String, limit: Int = 30, offset: Int = 0): Result<List<Track>>

    // Local device audio files
    suspend fun getLocalAudioTracks(): Result<List<Track>>

    // Favorites
    fun observeLikedTracks(): Flow<List<Track>>
    fun observeIsLiked(trackId: String): Flow<Boolean>
    suspend fun toggleLike(track: Track)

    // Recently played
    fun observeRecentlyPlayed(limit: Int = 20): Flow<List<Track>>
    suspend fun recordRecentlyPlayed(track: Track)

    // Custom playlists
    fun observePlaylists(): Flow<List<Playlist>>
    fun observePlaylistTracks(playlistId: Long): Flow<List<Track>>
    suspend fun createPlaylist(name: String): Long
    suspend fun renamePlaylist(playlistId: Long, newName: String)
    suspend fun deletePlaylist(playlistId: Long)
    suspend fun addTrackToPlaylist(playlistId: Long, track: Track)
    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String)
}
