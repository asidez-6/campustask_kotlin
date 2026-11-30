package id.ac.uin.campustasks.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskValidatorTest {

    @Test
    fun `valid input returns no error`() {
        assertTrue(TaskValidator.validate("Belajar Kotlin", 45).isEmpty())
    }

    @Test
    fun `blank title returns title error`() {
        val errors = TaskValidator.validate("   ", 30)
        assertEquals(listOf(TaskValidator.TITLE_ERROR), errors)
    }

    @Test
    fun `title with exactly 3 characters is valid`() {
        assertTrue(TaskValidator.validate("abc", 30).isEmpty())
    }

    @Test
    fun `title with 2 characters is invalid`() {
        assertTrue(TaskValidator.validate("ab", 30).contains(TaskValidator.TITLE_ERROR))
    }

    @Test
    fun `title with exactly 80 characters is valid`() {
        assertTrue(TaskValidator.validate("a".repeat(80), 30).isEmpty())
    }

    @Test
    fun `title with 81 characters is invalid`() {
        assertTrue(TaskValidator.validate("a".repeat(81), 30).contains(TaskValidator.TITLE_ERROR))
    }

    @Test
    fun `title length is measured after trim`() {
        // 2 karakter bermakna + spasi di sekitarnya => tetap invalid
        assertTrue(TaskValidator.validate("  ab  ", 30).contains(TaskValidator.TITLE_ERROR))
    }

    @Test
    fun `estimate of exactly 5 minutes is valid`() {
        assertTrue(TaskValidator.validate("Kotlin", 5).isEmpty())
    }

    @Test
    fun `estimate of 4 minutes is invalid`() {
        assertTrue(TaskValidator.validate("Kotlin", 4).contains(TaskValidator.MINUTES_ERROR))
    }

    @Test
    fun `estimate of exactly 480 minutes is valid`() {
        assertTrue(TaskValidator.validate("Kotlin", 480).isEmpty())
    }

    @Test
    fun `estimate of 481 minutes is invalid`() {
        assertTrue(TaskValidator.validate("Kotlin", 481).contains(TaskValidator.MINUTES_ERROR))
    }

    @Test
    fun `blank tag is invalid`() {
        val errors = TaskValidator.validate("Kotlin", 30, listOf("ok", "   "))
        assertEquals(listOf(TaskValidator.TAG_ERROR), errors)
    }

    @Test
    fun `all errors are reported together`() {
        val errors = TaskValidator.validate("", 0, listOf(""))
        assertEquals(
            listOf(TaskValidator.TITLE_ERROR, TaskValidator.MINUTES_ERROR, TaskValidator.TAG_ERROR),
            errors,
        )
    }
}
