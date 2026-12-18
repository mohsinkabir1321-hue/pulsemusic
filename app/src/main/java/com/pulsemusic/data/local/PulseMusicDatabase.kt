package com.pulsemusic.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedTrackEntity::class,
        LikedTrackEntity::class,
        RecentTrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PulseMusicDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao
}
