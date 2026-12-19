package com.id8nxt.fieldvisit.presentation.visits

import androidx.lifecycle.ViewModelStore
import com.id8nxt.fieldvisit.domain.model.SyncStatus
import com.id8nxt.fieldvisit.domain.model.Visit
import com.id8nxt.fieldvisit.domain.repository.VisitRepository
import com.id8nxt.fieldvisit.domain.sync.VisitSyncScheduler
import com.id8nxt.fieldvisit.domain.usecase.AddVisit
import com.id8nxt.fieldvisit.domain.usecase.ObserveTodaysVisits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VisitsViewModelTest {
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
    private lateinit var store: ViewModelStore

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        if (::store.isInitialized) store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun observesRepositoryVisitsInUiState() = runTest(dispatcher) {
        val visit = Visit("v1", "Corner Shop", "Order placed", "", 100L, SyncStatus.PENDING)
        val repository = FakeRepository(initialVisits = listOf(visit))
        val viewModel = createViewModel(repository, FakeScheduler())

        advanceUntilIdle()

        assertEquals(listOf(visit), viewModel.uiState.value.visits)
    }

    @Test
    fun screenActionsSwitchBetweenListAndForm() = runTest(dispatcher) {
        val viewModel = createViewModel(FakeRepository(), FakeScheduler())

        viewModel.showAddVisit()
        assertTrue(viewModel.uiState.value.isAddingVisit)

        viewModel.showVisits()
        assertFalse(viewModel.uiState.value.isAddingVisit)
    }

    @Test
    fun validSavePersistsVisitAndSchedulesSync() = runTest(dispatcher) {
        val repository = FakeRepository()
        val scheduler = FakeScheduler()
        val viewModel = createViewModel(repository, scheduler)
        viewModel.showAddVisit()

        viewModel.saveVisit("Corner Shop", "Order placed", "Call next week", "content://photo/1")
        advanceUntilIdle()

        assertEquals("Corner Shop", repository.savedShopName)
        assertEquals("Order placed", repository.savedOutcome)
        assertEquals("Call next week", repository.savedNote)
        assertEquals("content://photo/1", repository.savedPhotoUri)
        assertEquals(1, scheduler.scheduledCount)
        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.isAddingVisit)
    }

    @Test
    fun blankRequiredFieldsDoNotSaveOrSchedule() = runTest(dispatcher) {
        val repository = FakeRepository()
        val scheduler = FakeScheduler()
        val viewModel = createViewModel(repository, scheduler)
        viewModel.showAddVisit()

        viewModel.saveVisit("  ", "Order placed", "", null)
        advanceUntilIdle()

        assertEquals(0, repository.saveCount)
        assertEquals(0, scheduler.scheduledCount)
        assertTrue(viewModel.uiState.value.isAddingVisit)
    }

    @Test
    fun saveFailureIsShownAndKeepsFormOpen() = runTest(dispatcher) {
        val repository = FakeRepository(saveError = IllegalStateException("database unavailable"))
        val viewModel = createViewModel(repository, FakeScheduler())
        viewModel.showAddVisit()

        viewModel.saveVisit("Corner Shop", "Order placed", "", null)
        advanceUntilIdle()

        assertEquals("database unavailable", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.isAddingVisit)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    private fun createViewModel(repository: FakeRepository, scheduler: FakeScheduler): VisitsViewModel {
        val viewModel = VisitsViewModel(ObserveTodaysVisits(repository), AddVisit(repository), scheduler)
        store = ViewModelStore().apply { put("visits", viewModel) }
        return viewModel
    }

    private class FakeRepository(
        initialVisits: List<Visit> = emptyList(),
        private val saveError: Throwable? = null
    ) : VisitRepository {
        private val visits = MutableStateFlow(initialVisits)
        var saveCount = 0
            private set
        var savedShopName: String? = null
            private set
        var savedOutcome: String? = null
            private set
        var savedNote: String? = null
            private set
        var savedPhotoUri: String? = null
            private set

        override fun observeTodaysVisits(): Flow<List<Visit>> = visits

        override suspend fun addVisit(shopName: String, outcome: String, note: String, photoUri: String?) {
            saveCount++
            saveError?.let { throw it }
            savedShopName = shopName
            savedOutcome = outcome
            savedNote = note
            savedPhotoUri = photoUri
        }

        override suspend fun syncPendingVisits() = Unit
    }

    private class FakeScheduler : VisitSyncScheduler {
        var scheduledCount = 0
        override fun scheduleSync() { scheduledCount++ }
    }
}
