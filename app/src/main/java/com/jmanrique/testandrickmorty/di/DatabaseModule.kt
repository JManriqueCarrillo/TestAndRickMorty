package com.jmanrique.testandrickmorty.di

import android.content.Context
import androidx.room.Room
import com.jmanrique.testandrickmorty.data.local.CharacterDatabase
import com.jmanrique.testandrickmorty.data.local.dao.EpisodeDao
import com.jmanrique.testandrickmorty.data.local.dao.CharacterDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CharacterDatabase {
        return Room.databaseBuilder(
            context,
            CharacterDatabase::class.java,
            "character_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideCharacterDao(database: CharacterDatabase): CharacterDao {
        return database.characterDao()
    }

    @Provides
    fun provideEpisodeDao(database: CharacterDatabase): EpisodeDao {
        return database.episodeDao()
    }
}
