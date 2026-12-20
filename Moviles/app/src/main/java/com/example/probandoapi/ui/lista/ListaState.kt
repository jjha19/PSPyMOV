package com.example.probandoapi.ui.lista

import com.example.probandoapi.domain.model.RMCharacter

data class ListaState (
    val characters: List<RMCharacter> = emptyList(),
    val loading: Boolean = false,
    val error: String = ""
)