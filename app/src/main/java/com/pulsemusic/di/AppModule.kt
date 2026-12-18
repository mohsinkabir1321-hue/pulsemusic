package com.pulsemusic.di

import android.content.Context
import androidx.room.Room
import com.pulsemusic.BuildConfig
import com.pulsemusic.data.local.MusicDao
import com.pulsemusic.data.local.PulseMusicDatabase
import com.pulsemusic.data.remote.AudiusApi
import com.pulsemusic.data.repository.MusicRepositoryImpl
import com.pulsemusic.domain.repository.MusicRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideAudiusApi(okHttpClient: OkHttpClient, json: Json): AudiusApi {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(AudiusApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(AudiusApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PulseMusicDatabase =
        Room.databaseBuilder(
            context,
            PulseMusicDatabase::class.java,
            "pulse_music.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideMusicDao(db: PulseMusicDatabase): MusicDao = db.musicDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindMusicRepository(impl: MusicRepositoryImpl): MusicRepository
}
