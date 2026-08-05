package com.jmanrique.testandrickmorty.domain.usecase.favorites

import com.jmanrique.testandrickmorty.domain.model.Character
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.jmanrique.testandrickmorty.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(character: Character) = withContext(dispatcher) {
        repository.toggleFavorite(character)
    }
}
