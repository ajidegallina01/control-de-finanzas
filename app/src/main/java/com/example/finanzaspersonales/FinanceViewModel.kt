package com.example.finanzaspersonales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finanzaspersonales.data.FinanceRepository
import com.example.finanzaspersonales.data.Movement
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FinanceState(
    val movements: List<Movement> = emptyList(),
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    val busy: Boolean = false,
    val operationError: String? = null
)

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {
    private val state = MutableStateFlow(FinanceState())
    val ui: StateFlow<FinanceState> = state.asStateFlow()

    init { reload() }

    fun reload() {
        viewModelScope.launch {
            state.update { it.copy(loading = true, loadFailed = false) }
            repository.movements.catch {
                state.update { it.copy(loading = false, loadFailed = true) }
            }.collect { rows -> state.update { it.copy(movements = rows, loading = false) } }
        }
    }

    fun clearError() { state.update { it.copy(operationError = null) } }

    fun save(movement: Movement, onSaved: () -> Unit) =
        runChange("No se pudo guardar el movimiento.", { repository.save(movement) }, onSaved)

    fun delete(movement: Movement) =
        runChange("No se pudo eliminar el movimiento.", { repository.delete(movement) })

    private fun runChange(message: String, change: suspend () -> Unit, success: () -> Unit = {}) {
        if (state.value.busy) return
        state.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                change()
                success()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.update { it.copy(operationError = message) }
            } finally {
                state.update { it.copy(busy = false) }
            }
        }
    }

    companion object {
        fun factory(repository: FinanceRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FinanceViewModel(repository) as T
        }
    }
}
