package com.jmanrique.testandrickmorty.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jmanrique.testandrickmorty.domain.model.Character

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val originName: String,
    val locationName: String,
    val imageUrl: String,
    val episodes: String,
    val isFavorite: Boolean = false,
    val page: Int = 1
) {
    fun toDomain(): Character = Character(
        id = id,
        name = name,
        status = status,
        species = species,
        type = type,
        gender = gender,
        originName = originName,
        locationName = locationName,
        imageUrl = imageUrl,
        episodes = episodes.split(",").filter { it.isNotEmpty() }
    )

    companion object {
        fun fromDomain(character: Character, isFavorite: Boolean = false, page: Int = 1): CharacterEntity = CharacterEntity(
            id = character.id,
            name = character.name,
            status = character.status,
            species = character.species,
            type = character.type,
            gender = character.gender,
            originName = character.originName,
            locationName = character.locationName,
            imageUrl = character.imageUrl,
            episodes = character.episodes.joinToString(","),
            isFavorite = isFavorite,
            page = page
        )
    }
}
