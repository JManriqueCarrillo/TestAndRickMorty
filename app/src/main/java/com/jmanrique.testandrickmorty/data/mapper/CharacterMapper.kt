package com.jmanrique.testandrickmorty.data.mapper

import com.jmanrique.testandrickmorty.data.remote.dto.CharacterDto
import com.jmanrique.testandrickmorty.domain.model.Character

fun CharacterDto.toDomain(): Character {
    return Character(
        id = id,
        name = name,
        status = status,
        species = species,
        type = type,
        gender = gender,
        originName = origin.name,
        locationName = location.name,
        imageUrl = image,
        episodes = episode
    )
}
