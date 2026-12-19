package com.id8nxt.fieldvisit.domain.usecase

import java.io.IOException

object SyncPolicy {
    fun shouldRetry(error: Throwable): Boolean = error is IOException
}
