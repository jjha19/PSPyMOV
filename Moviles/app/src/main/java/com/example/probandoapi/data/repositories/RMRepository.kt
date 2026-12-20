package com.example.probandoapi.data.repositories

import android.util.Log
import com.example.primeraapp.data.commons.DataConstantes
import com.example.primeraapp.data.commons.ErrorHandler
import com.example.primeraapp.data.commons.NetworkResult
import com.example.probandoapi.data.remote.api.RickYMortyApi
import com.example.probandoapi.domain.model.RMCharacter
import jakarta.inject.Inject
import retrofit2.HttpException

class RMRepository @Inject constructor(
    //Inyectamos en el constructor cuantas apis haya
    private val rickYMortyApi: RickYMortyApi
) {

    suspend fun getCharacters() : NetworkResult<List<RMCharacter>>{
        return try {
            val response = rickYMortyApi.getCharacters()
            NetworkResult.Success(response)
        } catch (e: HttpException){
            Log.d(DataConstantes.TAG_EVENTS_REPOSITORY, String.format(DataConstantes.LOG_HTTP_ERROR, e.code(), e.message()))
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        }   catch (e: Exception){
            Log.d(DataConstantes.TAG_EVENTS_REPOSITORY, String.format(DataConstantes.LOG_NETWORK_ERROR, e.localizedMessage))
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        }
    }

    suspend fun getCharacterById(id: Int) : NetworkResult<RMCharacter>{
        return try {
            val response = rickYMortyApi.getCharacter(id)
            NetworkResult.Success(response)
        } catch (e: HttpException){
            Log.d(DataConstantes.TAG_EVENTS_REPOSITORY, String.format(DataConstantes.LOG_HTTP_ERROR, e.code(), e.message()))
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        }   catch (e: Exception){
            Log.d(DataConstantes.TAG_EVENTS_REPOSITORY, String.format(DataConstantes.LOG_NETWORK_ERROR, e.localizedMessage))
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        }
    }


}