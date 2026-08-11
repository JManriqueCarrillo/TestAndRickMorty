package com.jmanrique.testandrickmorty.domain.usecase

import com.jmanrique.testandrickmorty.core.architecture.BaseObservableUseCaseWithParams
import com.jmanrique.testandrickmorty.di.IoDispatcher
import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.model.CharacterFilters
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseObservableUseCaseWithParams<CharacterFilters, List<Character>>(dispatcher) {
    override fun build(params: CharacterFilters): Flow<List<Character>> =
        repository.observeCharacters(params)
}
