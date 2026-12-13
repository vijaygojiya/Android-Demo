package com.vijay.rickmorty.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vijay.rickmorty.data.local.dao.CharacterDao
import com.vijay.rickmorty.data.local.dao.FavoriteDao
import com.vijay.rickmorty.data.local.entity.CharacterEntity
import com.vijay.rickmorty.data.local.entity.FavoriteEntity

/**
 * The Room database: lists every table (entity) and exposes the DAOs.
 *
 * VERSIONING: change an entity (add a column, a table...) and you MUST bump `version` and provide
 * a migration. Otherwise existing users crash on update. Easiest option for simple changes:
 *     version = 2, autoMigrations = [AutoMigration(from = 1, to = 2)]
 * exportSchema = true writes app/schemas/<version>.json, which AutoMigration diffs against.
 */
@Database(
    entities = [CharacterEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        const val NAME = "rickmorty.db"
    }
}
