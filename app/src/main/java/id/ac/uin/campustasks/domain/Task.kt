package id.ac.uin.campustasks.domain

/**
 * Tugas kuliah. Seluruh property bertipe val dan tags bertipe Set read-only,
 * sehingga perubahan state dilakukan lewat salinan baru ([copy]).
 */
data class Task(
    override val id: Long,
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val estimatedMinutes: Int = 30,
    val tags: Set<String> = emptySet(),
) : Identifiable

/** Mengembalikan salinan baru berstatus IN_PROGRESS; instance asal tidak berubah. */
fun Task.markInProgress(): Task = copy(status = TaskStatus.IN_PROGRESS)

/** Mengembalikan salinan baru berstatus DONE; instance asal tidak berubah. */
fun Task.markDone(): Task = copy(status = TaskStatus.DONE)
