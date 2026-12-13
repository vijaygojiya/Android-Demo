package com.vijay.rickmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.vijay.rickmorty.data.local.entity.CharacterEntity
import com.vijay.rickmorty.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    /**
     * Returning Flow makes this an OBSERVABLE QUERY. Room re-runs it and emits a new list whenever
     * the `characters` or `favorites` table changes. Toggle a favorite on the detail screen and the
     * Favorites tab updates by itself. That's "the database is the single source of truth".
     */
    @Query(
        """
        SELECT characters.* FROM characters
        INNER JOIN favorites ON characters.id = favorites.characterId
        ORDER BY favorites.addedAtMillis DESC
        """,
    )
    fun observeFavoriteCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE characterId = :characterId)")
    fun observeIsFavorite(characterId: Int): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE characterId = :characterId)")
    suspend fun isFavorite(characterId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE characterId = :characterId")
    suspend fun delete(characterId: Int)

    /**
     * @Transaction makes the read-then-write ATOMIC. Without it, two quick taps could both read
     * "not favorite" and both try to insert. A DAO can hold real logic in a default method like this.
     */
    @Transaction
    suspend fun toggle(characterId: Int, nowMillis: Long): Boolean = if (isFavorite(characterId)) {
        delete(characterId)
        false
    } else {
        insert(FavoriteEntity(characterId = characterId, addedAtMillis = nowMillis))
        true
    }
}
