package com.vijay.rickmorty.di

import android.content.Context
import androidx.room.Room
import com.vijay.rickmorty.data.local.AppDatabase
import com.vijay.rickmorty.data.local.dao.CharacterDao
import com.vijay.rickmorty.data.local.dao.FavoriteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * The database must be a @Singleton. Opening several instances of the same DB file wastes memory
 * and breaks Room's change notifications (observable Flows).
 *
 * @ApplicationContext: Hilt gives you the Application context. Never hold an Activity context in a
 * singleton, because that leaks the Activity.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            // When you bump the version, add .addMigrations(...) here or use AutoMigration.
            // Avoid fallbackToDestructiveMigration() in production: it deletes user data (favorites!).
            .build()

    // DAOs are cheap to get from the DB. Providing them lets classes depend on just the DAO they need.
    @Provides
    fun provideCharacterDao(database: AppDatabase): CharacterDao = database.characterDao()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()
}
