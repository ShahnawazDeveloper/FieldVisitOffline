package com.id8nxt.fieldvisit.data.remote

import com.id8nxt.fieldvisit.domain.model.Visit
import javax.inject.Inject

interface VisitRemoteDataSource {
    suspend fun upload(visit: Visit)
}

/** Local fake API for the take-home; replace this binding with an HTTP implementation later. */
class FakeVisitRemoteDataSource @Inject constructor() : VisitRemoteDataSource {
    override suspend fun upload(visit: Visit) {
        require(visit.id.isNotBlank())
    }
}
