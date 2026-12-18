package com.pulsemusic.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AudiusListResponse<T>(
    val data: List<T> = emptyList()
)

@Serializable
data class AudiusTrackDto(
    val id: String = "",
    val title: String = "Untitled",
    val duration: Long = 0L,
    val genre: String? = null,
    @SerialName("play_count") val playCount: Long = 0L,
    val artwork: AudiusArtworkDto? = null,
    val user: AudiusUserDto? = null
)

@Serializable
data class AudiusArtworkDto(
    @SerialName("150x150") val small: String? = null,
    @SerialName("480x480") val medium: String? = null,
    @SerialName("1000x1000") val large: String? = null
)

@Serializable
data class AudiusUserDto(
    val name: String? = null,
    val handle: String? = null
)
