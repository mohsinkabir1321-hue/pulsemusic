package com.pulsemusic.data.repository

import com.pulsemusic.BuildConfig
import com.pulsemusic.data.local.LikedTrackEntity
import com.pulsemusic.data.local.LocalAudioScanner
import com.pulsemusic.data.local.MusicDao
import com.pulsemusic.data.local.PlaylistEntity
import com.pulsemusic.data.local.PlaylistTrackCrossRef
import com.pulsemusic.data.local.RecentTrackEntity
import com.pulsemusic.data.local.toDomain
import com.pulsemusic.data.local.toEntity
import com.pulsemusic.data.remote.AudiusApi
import com.pulsemusic.data.remote.toDomain
import com.pulsemusic.domain.model.Playlist
import com.pulsemusic.domain.model.Track
import com.pulsemusic.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val audiusApi: AudiusApi,
    private val musicDao: MusicDao,
    private val localAudioScanner: LocalAudioScanner
) : MusicRepository {

    private val appName: String = BuildConfig.AUDIUS_APP_NAME.ifBlank { "PulseMusicAndroid" }

    override suspend fun getTrendingTracks(
        genre: String?,
        limit: Int,
        offset: Int
    ): Result<List<Track>> = runCatching {
        val response = audiusApi.getTrendingTracks(
            appName = appName,
            genre = genre,
            limit = limit,
            offset = offset
        )
        val tracks = response.data.mapNotNull { it.toDomain(appName) }
        musicDao.upsertTracks(tracks.map { it.toEntity() })
        tracks
    }

    override suspend fun searchTracks(
        query: String,
        limit: Int,
        offset: Int
    ): Result<List<Track>> = runCatching {
        if (query.isBlank()) return@runCatching emptyList()
        val response = audiusApi.searchTracks(
            query = query.trim(),
            appName = appName,
            limit = limit,
            offset = offset
        )
        val tracks = response.data.mapNotNull { it.toDomain(appName) }
        musicDao.upsertTracks(tracks.map { it.toEntity() })
        tracks
    }

    override suspend fun getLocalAudioTracks(): Result<List<Track>> = runCatching {
        val local = localAudioScanner.scanDeviceAudio()
        if (local.isNotEmpty()) {
            musicDao.upsertTracks(local.map { it.toEntity() })
        }
        local
    }

    override fun observeLikedTracks(): Flow<List<Track>> =
        musicDao.observeLikedTracks().map { list -> list.map { it.toDomain() } }

    override fun observeIsLiked(trackId: String): Flow<Boolean> =
        musicDao.observeIsLiked(trackId)

    override suspend fun toggleLike(track: Track) {
        musicDao.upsertTrack(track.toEntity())
        if (musicDao.isLiked(track.id)) {
            musicDao.deleteLike(track.id)
        } else {
            musicDao.insertLike(LikedTrackEntity(trackId = track.id))
        }
    }

    override fun observeRecentlyPlayed(limit: Int): Flow<List<Track>> =
        musicDao.observeRecentlyPlayed(limit).map { list -> list.map { it.toDomain() } }

    override suspend fun recordRecentlyPlayed(track: Track) {
        musicDao.upsertTrack(track.toEntity())
        musicDao.insertRecent(RecentTrackEntity(trackId = track.id))
    }

    override fun observePlaylists(): Flow<List<Playlist>> =
        musicDao.observePlaylists().map { list ->
            list.map { Playlist(id = it.id, name = it.name, trackCount = it.trackCount, createdAt = it.createdAt) }
        }

    override fun observePlaylistTracks(playlistId: Long): Flow<List<Track>> =
        musicDao.observePlaylistTracks(playlistId).map { list -> list.map { it.toDomain() } }

    override suspend fun createPlaylist(name: String): Long =
        musicDao.insertPlaylist(PlaylistEntity(name = name.trim()))

    override suspend fun renamePlaylist(playlistId: Long, newName: String) {
        musicDao.renamePlaylist(playlistId, newName.trim())
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        musicDao.deletePlaylist(playlistId)
    }

    override suspend fun addTrackToPlaylist(playlistId: Long, track: Track) {
        musicDao.upsertTrack(track.toEntity())
        musicDao.insertPlaylistTrack(PlaylistTrackCrossRef(playlistId = playlistId, trackId = track.id))
    }

    override suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        musicDao.deletePlaylistTrack(playlistId, trackId)
    }
}
