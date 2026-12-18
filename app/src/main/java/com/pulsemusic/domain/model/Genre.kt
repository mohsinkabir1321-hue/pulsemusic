package com.pulsemusic.domain.model

data class GenreCard(
    val name: String,
    val query: String,
    val colorHex: Long
)

object DefaultGenres {
    val all: List<GenreCard> = listOf(
        GenreCard("Electronic", "Electronic", 0xFF1E88E5),
        GenreCard("Hip-Hop/Rap", "Hip-Hop/Rap", 0xFFE65100),
        GenreCard("Pop", "Pop", 0xFFD81B60),
        GenreCard("Lo-Fi & Chill", "Lo-fi", 0xFF00897B),
        GenreCard("Rock", "Rock", 0xFFC62828),
        GenreCard("Jazz", "Jazz", 0xFF6A1B9A),
        GenreCard("R&B/Soul", "R&B/Soul", 0xFF5D4037),
        GenreCard("Ambient", "Ambient", 0xFF283593)
    )
}
