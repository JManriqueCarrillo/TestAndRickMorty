package com.jmanrique.testandrickmorty.mapper

import com.jmanrique.testandrickmorty.data.remote.dto.EpisodeDto
import com.jmanrique.testandrickmorty.domain.model.Episode

fun EpisodeDto.toDomain(): Episode {
    return Episode(
        id = id,
        name = name,
        airDate = airDate,
        episodeCode = episodeCode
    )
}
