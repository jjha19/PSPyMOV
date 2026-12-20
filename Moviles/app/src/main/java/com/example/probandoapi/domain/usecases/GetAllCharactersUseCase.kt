package com.example.probandoapi.domain.usecases

import com.example.primeraapp.data.commons.NetworkResult
import com.example.probandoapi.data.repositories.RMRepository
import com.example.probandoapi.domain.model.RMCharacter

class GetAllCharactersUseCase(private val repository: RMRepository) {
    suspend operator fun invoke() : NetworkResult<List<RMCharacter>> = repository.getCharacters()
}