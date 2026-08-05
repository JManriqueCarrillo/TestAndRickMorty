package com.jmanrique.testandrickmorty.core.architecture

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    protected fun <ResultType> executeUseCase(
        targetStateFlow: MutableStateFlow<UiState<ResultType>>,
        useCaseCall: suspend () -> Either<Failure, ResultType>,
        loadingState: UiState<ResultType>? = UiState.Loading,
        onSuccess: ((data: ResultType) -> Unit)? = null,
        onError: ((failure: Failure) -> Unit)? = null
    ) {
        loadingState?.let { targetStateFlow.value = it }
        viewModelScope.launch {
            try {
                val result = useCaseCall()
                result.fold(
                    fnL = { failure ->
                        val fail = failure as Failure
                        targetStateFlow.value = UiState.Error(
                            message = fail.getErrorMessage(),
                            throwable = fail.getAssociatedThrowable()
                        )
                        onError?.invoke(fail)
                        Unit
                    },
                    fnR = { data ->
                        val successData = data as ResultType
                        targetStateFlow.value = UiState.Success(successData)
                        onSuccess?.invoke(successData)
                        Unit
                    }
                )
            } catch (e: CancellationException) {
                targetStateFlow.value = UiState.Idle
                Log.d("BaseViewModel", "UseCase execution cancelled: ${e.message}")
                throw e
            } catch (e: Exception) {
                val errorMsg = "An unexpected error occurred: ${e.localizedMessage}"
                targetStateFlow.value = UiState.Error(message = errorMsg, throwable = e)
                onError?.invoke(Failure.GenericError(errorMsg, e))
                Log.e("BaseViewModel", "Unexpected error during UseCase execution", e)
            }
        }
    }

    protected fun <T> MutableStateFlow<UiState<T>>.updateSuccess(update: (T) -> T) {
        val currentState = value
        if (currentState is UiState.Success) {
            value = UiState.Success(update(currentState.data))
        }
    }
}
