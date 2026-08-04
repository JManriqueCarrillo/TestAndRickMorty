package com.jmanrique.testandrickmorty.domain.model

data class CharacterFilters(
    val name: String = "",
    val status: String? = null,
    val gender: String? = null
)
