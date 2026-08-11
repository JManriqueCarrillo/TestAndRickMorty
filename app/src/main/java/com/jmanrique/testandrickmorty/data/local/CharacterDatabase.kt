package com.jmanrique.testandrickmorty.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jmanrique.testandrickmorty.data.local.dao.EpisodeDao
import com.jmanrique.testandrickmorty.data.local.dao.CharacterDao
import com.jmanrique.testandrickmorty.data.local.entity.CharacterEntity
import com.jmanrique.testandrickmorty.data.local.entity.EpisodeEntity

@Database(entities = [CharacterEntity::class, EpisodeEntity::class], version = 1, exportSchema = false)
abstract class CharacterDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun episodeDao(): EpisodeDao
}
