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
abstract class FavoriteCharacterDao {
    @Query("SELECT * FROM favorite_characters")
    abstract fun getAllFavorites(): Flow<List<CharacterEntity>>

    @Query("SELECT id FROM favorite_characters")
    abstract fun getFavoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertFavorite(character: CharacterEntity)

    @Delete
    protected abstract suspend fun deleteFavorite(character: CharacterEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_characters WHERE id = :id)")
    protected abstract suspend fun isFavorite(id: Int): Boolean

    @Transaction
    open suspend fun toggleFavorite(character: CharacterEntity) {
        if (isFavorite(character.id)) {
            deleteFavorite(character)
        } else {
            insertFavorite(character)
        }
    }
}
