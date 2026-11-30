package id.ac.uin.campustasks.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskFactoryTest {

    private fun successOf(result: CreateTaskResult): Task = when (result) {
        is CreateTaskResult.Success -> result.task
        is CreateTaskResult.Invalid -> throw AssertionError("Diharapkan Success, tetapi Invalid: ${result.errors}")
    }

    private fun errorsOf(result: CreateTaskResult): List<String> = when (result) {
        is CreateTaskResult.Invalid -> result.errors
        is CreateTaskResult.Success -> throw AssertionError("Diharapkan Invalid, tetapi Success")
    }

    @Test
    fun `T01 valid title and estimate returns Success with trimmed title`() {
        val task = successOf(createTask(1, "  Belajar Kotlin  ", null, TaskPriority.HIGH, 45))
        assertEquals("Belajar Kotlin", task.title)
        assertEquals(TaskPriority.HIGH, task.priority)
        assertEquals(45, task.estimatedMinutes)
        assertEquals(TaskStatus.TODO, task.status)
    }

    @Test
    fun `T02 blank title returns Invalid with title message`() {
        val errors = errorsOf(createTask(1, "   ", null, TaskPriority.LOW, 30))
        assertTrue(errors.any { it.contains("Judul") })
    }

    @Test
    fun `T03 title with exactly 3 characters is accepted`() {
        val task = successOf(createTask(1, "abc", null, TaskPriority.LOW, 30))
        assertEquals("abc", task.title)
    }

    @Test
    fun `T04 title with 81 characters returns Invalid`() {
        val errors = errorsOf(createTask(1, "a".repeat(81), null, TaskPriority.LOW, 30))
        assertTrue(errors.contains(TaskValidator.TITLE_ERROR))
    }

    @Test
    fun `T05 estimate of exactly 5 minutes is accepted`() {
        val task = successOf(createTask(1, "Kotlin", null, TaskPriority.LOW, 5))
        assertEquals(5, task.estimatedMinutes)
    }

    @Test
    fun `T06 estimate of 481 minutes returns Invalid`() {
        val errors = errorsOf(createTask(1, "Kotlin", null, TaskPriority.LOW, 481))
        assertTrue(errors.contains(TaskValidator.MINUTES_ERROR))
    }

    @Test
    fun `T07 blank description becomes null`() {
        val task = successOf(createTask(1, "Kotlin", "   ", TaskPriority.LOW, 30))
        assertNull(task.description)
    }

    @Test
    fun `description is trimmed when present`() {
        val task = successOf(createTask(1, "Kotlin", "  baca bab 3  ", TaskPriority.LOW, 30))
        assertEquals("baca bab 3", task.description)
    }

    @Test
    fun `T08 tags are trimmed and unique`() {
        val task = successOf(
            createTask(1, "Kotlin", null, TaskPriority.LOW, 30, setOf(" kotlin ", "kotlin", "Kotlin", " android")),
        )
        assertEquals(setOf("kotlin", "android"), task.tags)
    }

    @Test
    fun `blank tag returns Invalid`() {
        val errors = errorsOf(createTask(1, "Kotlin", null, TaskPriority.LOW, 30, setOf("ok", " ")))
        assertTrue(errors.contains(TaskValidator.TAG_ERROR))
    }

    @Test
    fun `multiple violations are all returned`() {
        val errors = errorsOf(createTask(1, "", null, TaskPriority.LOW, 0))
        assertEquals(2, errors.size)
    }
}
