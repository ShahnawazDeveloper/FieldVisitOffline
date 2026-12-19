package com.id8nxt.fieldvisit.domain.usecase

import com.id8nxt.fieldvisit.domain.model.Visit
import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTodaysVisits @Inject constructor(private val repository: VisitRepository) {
    operator fun invoke(): Flow<List<Visit>> = repository.observeTodaysVisits()
}
