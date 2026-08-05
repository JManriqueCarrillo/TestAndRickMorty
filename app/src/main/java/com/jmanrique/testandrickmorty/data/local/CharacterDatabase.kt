package com.jmanrique.testandrickmorty.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jmanrique.testandrickmorty.data.local.dao.FavoriteCharacterDao
import com.jmanrique.testandrickmorty.data.local.entity.CharacterEntity

@Database(entities = [CharacterEntity::class], version = 1, exportSchema = false)
abstract class CharacterDatabase : RoomDatabase() {
    abstract fun favoriteCharacterDao(): FavoriteCharacterDao
}
