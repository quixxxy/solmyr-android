package com.quix.solmyr.viewmodel

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for ChecklistViewModel
 */
class ChecklistViewModelTest {

    private lateinit var viewModel: ChecklistViewModel

    @Before
    fun setup() {
        viewModel = ChecklistViewModel()
    }

    @Test
    fun `initial state has 5 tasks`() {
        assertEquals(5, viewModel.getTotalCount())
    }

    @Test
    fun `initial state has 0 completed tasks`() {
        assertEquals(0, viewModel.getCompletedCount())
    }

    @Test
    fun `initial progress is 0`() {
        assertEquals(0f, viewModel.getProgress(), 0.01f)
    }

    @Test
    fun `updating one item increases completed count`() {
        viewModel.updateItem(1, true)
        assertEquals(1, viewModel.getCompletedCount())
    }

    @Test
    fun `progress is correct after completing tasks`() {
        viewModel.updateItem(1, true)
        viewModel.updateItem(2, true)
        assertEquals(0.4f, viewModel.getProgress(), 0.01f)
    }

    @Test
    fun `areAllCompleted returns false initially`() {
        assertFalse(viewModel.areAllCompleted())
    }

    @Test
    fun `areAllCompleted returns true when all completed`() {
        for (i in 1..5) {
            viewModel.updateItem(i, true)
        }
        assertTrue(viewModel.areAllCompleted())
    }

    @Test
    fun `resetAll sets all tasks to incomplete`() {
        // Complete all tasks
        for (i in 1..5) {
            viewModel.updateItem(i, true)
        }

        // Reset
        viewModel.resetAll()

        assertEquals(0, viewModel.getCompletedCount())
        assertFalse(viewModel.areAllCompleted())
    }

    @Test
    fun `updating non-existent item does nothing`() {
        val initialCount = viewModel.getCompletedCount()
        viewModel.updateItem(999, true)
        assertEquals(initialCount, viewModel.getCompletedCount())
    }

    @Test
    fun `uncompleting a completed task decreases count`() {
        viewModel.updateItem(1, true)
        assertEquals(1, viewModel.getCompletedCount())

        viewModel.updateItem(1, false)
        assertEquals(0, viewModel.getCompletedCount())
    }
}
