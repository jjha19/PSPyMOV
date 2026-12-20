package com.example.probandoapi.domain.usecases

import com.example.primeraapp.data.commons.NetworkResult
import com.example.probandoapi.data.repositories.RMRepository
import com.example.probandoapi.domain.model.RMCharacter
import javax.inject.Inject

class GetCharacterUseCase @Inject constructor(private val repository: RMRepository) {
    suspend operator fun invoke(id: Int) : NetworkResult<RMCharacter> = repository.getCharacterById(id)
}