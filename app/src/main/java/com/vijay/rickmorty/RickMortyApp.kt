package com.vijay.rickmorty

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.memory.MemoryCache
import coil3.request.crossfade
import dagger.hilt.android.HiltAndroidApp

/**
 * @HiltAndroidApp triggers Hilt's code generation and creates the app-level DI container
 * (SingletonComponent). Every @Singleton in the di/ modules lives here.
 * It MUST be registered in AndroidManifest.xml via android:name.
 *
 * SingletonImageLoader.Factory: global Coil configuration. Every AsyncImage in the app
 * uses this ImageLoader unless you pass one explicitly. Disk caching is on by default.
 */
@HiltAndroidApp
class RickMortyApp :
    Application(),
    SingletonImageLoader.Factory {

    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .crossfade(true) // fade images in instead of popping
        .memoryCache {
            MemoryCache.Builder()
                .maxSizePercent(context, 0.25) // up to 25% of the app's available memory
                .build()
        }
        .build()
}
