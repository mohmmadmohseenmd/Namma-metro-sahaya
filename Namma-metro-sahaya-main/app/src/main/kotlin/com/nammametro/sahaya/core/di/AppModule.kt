package com.nammametro.sahaya.core.di

import android.content.Context
import androidx.room.Room
import com.nammametro.sahaya.data.local.db.*
import com.nammametro.sahaya.data.remote.GroqService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): MetroDatabase =
        Room.databaseBuilder(ctx, MetroDatabase::class.java, "metro_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideStationDao(db: MetroDatabase) = db.stationDao()
    @Provides fun provideEdgeDao(db: MetroDatabase) = db.edgeDao()
    @Provides fun provideExitGateDao(db: MetroDatabase) = db.exitGateDao()

    @Provides @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    @Provides @Singleton
    fun provideGroqService(okHttpClient: OkHttpClient): GroqService =
        Retrofit.Builder()
            .baseUrl("https://api.groq.com/openai/v1/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GroqService::class.java)
}
