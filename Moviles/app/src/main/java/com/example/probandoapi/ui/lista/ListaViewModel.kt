package com.example.probandoapi.ui.lista

import com.example.probandoapi.domain.usecases.GetAllCharactersUseCase
import com.example.probandoapi.domain.usecases.GetCharacterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ListaViewModel @Inject constructor(
    private val getCharacterUseCase: GetCharacterUseCase,
    private val getAllCharactersUseCase: GetAllCharactersUseCase
) {
    private val _state = MutableStateFlow(ListaState())
    private val state: StateFlow<ListaState> = _state.asStateFlow()

    init {
        cargarPersonajes()
    }
}

private fun cargarPersonajes() {

}