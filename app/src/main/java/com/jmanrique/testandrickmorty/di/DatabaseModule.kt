package com.jmanrique.testandrickmorty.di

import android.content.Context
import androidx.room.Room
import com.jmanrique.testandrickmorty.data.local.CharacterDatabase
import com.jmanrique.testandrickmorty.data.local.dao.FavoriteCharacterDao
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
        ).build()
    }

    @Provides
    fun provideFavoriteCharacterDao(database: CharacterDatabase): FavoriteCharacterDao {
        return database.favoriteCharacterDao()
    }
}
