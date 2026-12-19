package com.id8nxt.fieldvisit.presentation.visits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.id8nxt.fieldvisit.domain.sync.VisitSyncScheduler
import com.id8nxt.fieldvisit.domain.usecase.AddVisit
import com.id8nxt.fieldvisit.domain.usecase.ObserveTodaysVisits
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class VisitsViewModel @Inject constructor(
    observeTodaysVisits: ObserveTodaysVisits,
    private val addVisit: AddVisit,
    private val syncScheduler: VisitSyncScheduler
) : ViewModel() {
    private val _uiState = MutableStateFlow(VisitUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeTodaysVisits().collect { visits -> _uiState.update { it.copy(visits = visits) } }
        }
    }

    fun showAddVisit() = _uiState.update { it.copy(isAddingVisit = true, errorMessage = null) }
    fun showVisits() = _uiState.update { it.copy(isAddingVisit = false, errorMessage = null) }

    fun saveVisit(shopName: String, outcome: String, note: String, photoUri: String?) {
        if (shopName.isBlank() || outcome.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                addVisit(shopName, outcome, note, photoUri)
                syncScheduler.scheduleSync()
                _uiState.update { it.copy(isSaving = false, isAddingVisit = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = error.message ?: "Couldn't save this visit") }
            }
        }
    }
}
