package com.pulsemusic.domain.model

enum class TrackSource {
    AUDIUS,
    LOCAL,
    JAMENDO
}

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val genre: String = "",
    val durationMs: Long = 0L,
    val artworkUrl: String? = null,
    val streamUrl: String,
    val source: TrackSource = TrackSource.AUDIUS,
    val playCount: Long = 0L
)
