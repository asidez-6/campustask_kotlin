package id.ac.uin.campustasks.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskQueriesTest {

    private val kotlin = Task(1, "Kotlin dasar", "Baca null safety", TaskPriority.HIGH, TaskStatus.TODO, 45)
    private val ui = Task(2, "desain UI", null, TaskPriority.MEDIUM, TaskStatus.DONE, 30)
    private val testing = Task(3, "Unit Testing", "Tulis unit test Kotlin", TaskPriority.HIGH, TaskStatus.IN_PROGRESS, 60)
    private val api = Task(4, "API", null, TaskPriority.LOW, TaskStatus.TODO, 20)
    private val all = listOf(kotlin, ui, testing, api)

    // --- markInProgress / markDone ---

    @Test
    fun `T09 markDone returns new DONE instance and keeps the original`() {
        val completed = kotlin.markDone()
        assertEquals(TaskStatus.TODO, kotlin.status)
        assertEquals(TaskStatus.DONE, completed.status)
        assertNotSame(kotlin, completed)
        assertEquals(kotlin.title, completed.title)
    }

    @Test
    fun `markInProgress returns new IN_PROGRESS instance and keeps the original`() {
        val started = kotlin.markInProgress()
        assertEquals(TaskStatus.TODO, kotlin.status)
        assertEquals(TaskStatus.IN_PROGRESS, started.status)
    }

    // --- openTasks ---

    @Test
    fun `openTasks excludes DONE and does not mutate input`() {
        val snapshot = all.toList()
        val result = openTasks(all)
        assertEquals(listOf(kotlin, testing, api), result)
        assertEquals(snapshot, all)
    }

    // --- tasksByPriority ---

    @Test
    fun `tasksByPriority filters and sorts by title ignoring case`() {
        val result = tasksByPriority(all, TaskPriority.HIGH)
        assertEquals(listOf("Kotlin dasar", "Unit Testing"), result.map { it.title })
    }

    @Test
    fun `tasksByPriority sorts lowercase titles together with uppercase ones`() {
        val a = Task(10, "banana", priority = TaskPriority.LOW)
        val b = Task(11, "Apel", priority = TaskPriority.LOW)
        val c = Task(12, "cherry", priority = TaskPriority.LOW)
        assertEquals(listOf("Apel", "banana", "cherry"), tasksByPriority(listOf(a, b, c), TaskPriority.LOW).map { it.title })
    }

    // --- searchByKeyword ---

    @Test
    fun `searchByKeyword matches title or description ignoring case`() {
        val result = searchByKeyword(all, "KOTLIN")
        assertEquals(listOf(kotlin, testing), result)
    }

    @Test
    fun `T10 searchByKeyword with no match returns empty list`() {
        assertTrue(searchByKeyword(all, "zzz-tidak-ada").isEmpty())
    }

    @Test
    fun `searchByKeyword with blank keyword returns empty list`() {
        assertTrue(searchByKeyword(all, "   ").isEmpty())
    }

    @Test
    fun `searchByKeyword handles tasks without description`() {
        assertEquals(listOf(ui), searchByKeyword(all, "desain"))
    }

    // --- groupByStatus ---

    @Test
    fun `groupByStatus groups tasks and includes every status`() {
        val grouped = groupByStatus(all)
        assertEquals(listOf(kotlin, api), grouped[TaskStatus.TODO])
        assertEquals(listOf(testing), grouped[TaskStatus.IN_PROGRESS])
        assertEquals(listOf(ui), grouped[TaskStatus.DONE])
    }

    @Test
    fun `groupByStatus on empty list returns empty groups for every status`() {
        val grouped = groupByStatus(emptyList())
        assertEquals(TaskStatus.values().size, grouped.size)
        assertTrue(grouped.values.all { it.isEmpty() })
    }

    // --- totalOpenMinutes ---

    @Test
    fun `totalOpenMinutes sums only open tasks`() {
        assertEquals(45 + 60 + 20, totalOpenMinutes(all))
    }

    // --- findById (generic, Identifiable) ---

    @Test
    fun `findById returns matching task`() {
        assertSame(testing, findById(all, 3))
    }

    @Test
    fun `findById returns null when id is missing`() {
        assertNull(findById(all, 999))
    }

    @Test
    fun `findById works for any Identifiable type`() {
        data class Course(override val id: Long, val name: String) : Identifiable
        val courses = listOf(Course(1, "Mobile"), Course(2, "Data Mining"))
        assertEquals("Data Mining", findById(courses, 2)?.name)
    }
}
