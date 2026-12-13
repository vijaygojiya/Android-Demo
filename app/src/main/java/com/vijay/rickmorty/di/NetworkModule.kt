package com.vijay.rickmorty.di

import com.vijay.rickmorty.BuildConfig
import com.vijay.rickmorty.data.remote.RickMortyApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * HILT MODULE with @Provides: use it for classes you DON'T own (Retrofit, OkHttp, Json)
 * and so can't annotate with @Inject constructor.
 *
 * @InstallIn(SingletonComponent::class) = these live as long as the Application.
 * @Singleton = create ONE instance and reuse it. You want exactly one OkHttpClient,
 *             because it owns the connection pool and thread pool.
 *
 * Hilt reads parameter types to wire the graph: provideRetrofit needs OkHttpClient + Json,
 * so Hilt calls provideOkHttpClient() and provideJson() first. You never call these yourself.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // server adds a new field? don't crash
        coerceInputValues = true // null for a non-null field with a default? use the default
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            // Logs full request/response bodies to Logcat in debug builds only.
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            // An auth interceptor would go here, e.g. adding "Authorization: Bearer <token>"
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideRickMortyApi(retrofit: Retrofit): RickMortyApi = retrofit.create(RickMortyApi::class.java)
}
