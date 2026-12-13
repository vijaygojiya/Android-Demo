package com.vijay.rickmorty.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vijay.rickmorty.domain.model.CharacterStatus

/**
 * ROOM ENTITY: one row in the `characters` table. It's the THIRD shape of a character:
 *
 *   CharacterDto (JSON)  ──▶  CharacterEntity (SQLite row)  ──▶  Character (domain)
 *
 * Each shape changes for its own reason: the API, the DB schema, or the app's needs.
 * Mappers keep them apart (see data/mapper/CharacterMapper.kt).
 *
 * - @PrimaryKey: the API id is unique, so we reuse it. Upserting the same id overwrites the row.
 * - Index("page"): we query by page, and an index makes that lookup fast.
 * - Enums are stored as their name (TEXT) automatically. For other types (Instant, List...) you'd
 *   write a @TypeConverter.
 */
@Entity(
    tableName = "characters",
    indices = [Index("page")],
)
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val gender: String,
    val originName: String,
    val locationName: String,
    val imageUrl: String,
    val episodeCount: Int,
    /** Which API page this row came from. Null if it was only ever fetched on the detail screen. */
    val page: Int?,
)
