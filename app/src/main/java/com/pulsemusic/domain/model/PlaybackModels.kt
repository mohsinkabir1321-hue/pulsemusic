package com.pulsemusic.domain.model

enum class RepeatMode {
    OFF, ALL, ONE
}

enum class AudioQuality(val label: String, val subtitle: String) {
    LOW("Low", "Data saver (96 kbps)"),
    NORMAL("Normal", "Standard streaming (160 kbps)"),
    HIGH("High", "Best available quality (320 kbps)")
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
    OFF("Off", null),
    MIN_15("15 minutes", 15),
    MIN_30("30 minutes", 30),
    MIN_45("45 minutes", 45),
    MIN_60("60 minutes", 60)
}

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingSec: Int? = null
)
