package com.jmanrique.testandrickmorty.domain.usecase.favorites

import com.jmanrique.testandrickmorty.core.architecture.BaseObservableUseCaseWithParams
import com.jmanrique.testandrickmorty.di.IoDispatcher
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetFavoriteCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseObservableUseCaseWithParams<CharacterFilters, List<Character>>(dispatcher) {
    override fun build(params: CharacterFilters): Flow<List<Character>> =
        repository.getFavoriteCharacters().map { characters ->
            characters.filter { character ->
                val matchName = character.name.contains(params.name, ignoreCase = true)
                val matchStatus = params.status?.equals(character.status, ignoreCase = true) ?: true
                val matchGender = params.gender?.equals(character.gender, ignoreCase = true) ?: true
                matchName && matchStatus && matchGender
            }
        }
}
