package com.vijay.rickmorty.di

import com.vijay.rickmorty.data.preferences.UserPreferencesRepositoryImpl
import com.vijay.rickmorty.data.repository.CharacterRepositoryImpl
import com.vijay.rickmorty.data.repository.FavoritesRepositoryImpl
import com.vijay.rickmorty.domain.repository.CharacterRepository
import com.vijay.rickmorty.domain.repository.FavoritesRepository
import com.vijay.rickmorty.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * HILT MODULE with @Binds: "when someone asks for the INTERFACE, give them this IMPLEMENTATION".
 *
 * @Binds vs @Provides:
 *  - @Binds: abstract, no body. Hilt already knows how to build the Impl (it has @Inject constructor).
 *            Generates less code than @Provides.
 *  - @Provides: you write the construction code yourself (see NetworkModule).
 *
 * This file is where Clean Architecture's "inversion" is physically wired up.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCharacterRepository(impl: CharacterRepositoryImpl): CharacterRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(impl: UserPreferencesRepositoryImpl): UserPreferencesRepository
}
