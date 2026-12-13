package com.vijay.rickmorty.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * A favorite only stores the character's id plus when it was added. The character's details live in
 * `characters`, and we JOIN the two tables (see FavoriteDao). This is normal relational design:
 * one fact, stored once.
 *
 * FOREIGN KEY: `characterId` must exist in `characters.id`. Room/SQLite enforces it.
 * onDelete = CASCADE: if a character row is deleted, its favorite row goes with it.
 */
@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["characterId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FavoriteEntity(@PrimaryKey val characterId: Int, val addedAtMillis: Long)
