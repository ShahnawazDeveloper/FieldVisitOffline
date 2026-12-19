package com.id8nxt.fieldvisit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.id8nxt.fieldvisit.presentation.visits.VisitsRoute
import com.id8nxt.fieldvisit.presentation.visits.VisitsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: VisitsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                VisitsRoute(
                    state = uiState,
                    onAddVisit = viewModel::showAddVisit,
                    onCancel = viewModel::showVisits,
                    onSave = viewModel::saveVisit
                )
            }
        }
    }
}
