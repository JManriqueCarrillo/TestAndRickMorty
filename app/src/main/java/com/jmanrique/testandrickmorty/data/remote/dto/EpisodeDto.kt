package com.jmanrique.testandrickmorty.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EpisodeDto(
    val id: Int,
    val name: String,
    @SerializedName("air_date")
    val airDate: String,
    @SerializedName("episode")
    val episodeCode: String,
    val characters: List<String>,
    val url: String,
    val created: String
)
