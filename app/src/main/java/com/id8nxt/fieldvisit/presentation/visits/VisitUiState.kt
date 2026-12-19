package com.id8nxt.fieldvisit.presentation.visits

import com.id8nxt.fieldvisit.domain.model.Visit

data class VisitUiState(
    val visits: List<Visit> = emptyList(),
    val isAddingVisit: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)
