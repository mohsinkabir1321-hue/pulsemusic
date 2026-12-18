package com.pulsemusic.data.remote

import com.pulsemusic.domain.model.Track
import com.pulsemusic.domain.model.TrackSource

fun AudiusTrackDto.toDomain(appName: String): Track? {
    if (id.isBlank()) return null
    val bestArtwork = artwork?.large ?: artwork?.medium ?: artwork?.small
    return Track(
        id = id,
        title = title.ifBlank { "Untitled" },
        artist = user?.name ?: user?.handle ?: "Unknown Artist",
        album = genre ?: "Single",
        genre = genre.orEmpty(),
        durationMs = duration * 1000L,
        artworkUrl = bestArtwork,
        streamUrl = AudiusApi.streamUrl(trackId = id, appName = appName),
        source = TrackSource.AUDIUS,
        playCount = playCount
    )
}
