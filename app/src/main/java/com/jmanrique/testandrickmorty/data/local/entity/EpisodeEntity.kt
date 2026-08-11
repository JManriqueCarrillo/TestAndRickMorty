package com.jmanrique.testandrickmorty.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jmanrique.testandrickmorty.domain.model.Episode

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val airDate: String,
    val episodeCode: String
) {
    fun toDomain(): Episode = Episode(
        id = id,
        name = name,
        airDate = airDate,
        episodeCode = episodeCode
    )

    companion object {
        fun fromDomain(episode: Episode): EpisodeEntity = EpisodeEntity(
            id = episode.id,
            name = episode.name,
            airDate = episode.airDate,
            episodeCode = episode.episodeCode
        )
    }
}
