package com.id8nxt.fieldvisit.domain.usecase

import java.io.IOException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncPolicyTest {
    @Test fun ioErrorsAreRetried() {
        assertTrue(SyncPolicy.shouldRetry(IOException("offline")))
    }

    @Test fun nonNetworkErrorsAreNotRetried() {
        assertFalse(SyncPolicy.shouldRetry(IllegalArgumentException("invalid record")))
    }
}
