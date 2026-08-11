package com.jmanrique.testandrickmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.jmanrique.testandrickmorty.data.local.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CharacterDao {
    @Query("SELECT * FROM characters WHERE isFavorite = 1")
    abstract fun getAllFavorites(): Flow<List<CharacterEntity>>

    @Query("SELECT id FROM characters WHERE isFavorite = 1")
    abstract fun getFavoriteIds(): Flow<List<Int>>

    @Query("""
        SELECT * FROM characters 
        WHERE (:name IS NULL OR name LIKE '%' || :name || '%') 
        AND (:status IS NULL OR status = :status) 
        AND (:gender IS NULL OR gender = :gender)
        ORDER BY page ASC, id ASC
    """)
    abstract fun getCharactersFiltered(
        name: String?,
        status: String?,
        gender: String?
    ): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertCharacter(character: CharacterEntity)

    @Delete
    protected abstract suspend fun deleteCharacter(character: CharacterEntity)

    @Query("SELECT * FROM characters WHERE id = :id")
    abstract suspend fun getCharacterById(id: Int): CharacterEntity?

    @Query("UPDATE characters SET isFavorite = :isFavorite WHERE id = :id")
    protected abstract suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Transaction
    open suspend fun toggleFavorite(character: CharacterEntity) {
        val existing = getCharacterById(character.id)
        if (existing != null) {
            updateFavoriteStatus(character.id, !existing.isFavorite)
        } else {
            insertCharacter(character.copy(isFavorite = true))
        }
    }

    @Transaction
    open suspend fun upsertCharacters(characters: List<CharacterEntity>) {
        characters.forEach { character ->
            val existing = getCharacterById(character.id)
            if (existing != null) {
                insertCharacter(character.copy(isFavorite = existing.isFavorite))
            } else {
                insertCharacter(character)
            }
        }
    }

    @Query("DELETE FROM characters WHERE isFavorite = 0")
    abstract suspend fun clearCache()
}
