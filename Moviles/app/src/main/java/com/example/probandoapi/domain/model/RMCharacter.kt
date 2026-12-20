package com.example.probandoapi.domain.model

data class RMCharacter(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: RMCharacterLocation,
    val location: RMCharacterLocation,
    val image: String,
    val episode: List<String>,
    val url: String,
    val created: String
)

data class RMCharacterLocation(
    val name: String,
    val url: String
)
