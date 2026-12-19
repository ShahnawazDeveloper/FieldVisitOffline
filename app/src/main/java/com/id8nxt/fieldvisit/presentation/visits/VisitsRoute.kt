package com.id8nxt.fieldvisit.presentation.visits

import androidx.compose.runtime.Composable

/** Connects screen state and user actions to the presentation layer. */
@Composable
fun VisitsRoute(
    state: VisitUiState,
    onAddVisit: () -> Unit,
    onCancel: () -> Unit,
    onSave: (String, String, String, String?) -> Unit
) {
    if (state.isAddingVisit) {
        VisitFormScreen(
            isSaving = state.isSaving,
            errorMessage = state.errorMessage,
            onCancel = onCancel,
            onSave = onSave
        )
    } else {
        VisitListScreen(visits = state.visits, onAddVisit = onAddVisit)
    }
}
