package com.jmanrique.testandrickmorty.domain.usecase.favorites

import com.jmanrique.testandrickmorty.core.architecture.BaseObservableUseCase
import com.jmanrique.testandrickmorty.di.IoDispatcher
import com.jmanrique.testandrickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoriteIdsUseCase @Inject constructor(
    private val repository: CharacterRepository,
    @IoDispatcher dispatcher: CoroutineDispatcher
) : BaseObservableUseCase<List<Int>>(dispatcher) {
    override fun execute(): Flow<List<Int>> = repository.getFavoriteIds()
}
