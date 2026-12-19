package com.id8nxt.fieldvisit.domain.usecase

import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import javax.inject.Inject

class AddVisit @Inject constructor(private val repository: VisitRepository) {
    suspend operator fun invoke(shopName: String, outcome: String, note: String, photoUri: String?) =
        repository.addVisit(shopName.trim(), outcome.trim(), note.trim(), photoUri)
}
