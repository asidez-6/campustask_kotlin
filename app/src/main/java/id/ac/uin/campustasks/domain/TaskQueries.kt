package id.ac.uin.campustasks.domain

// Semua query bersifat pure: list masukan tidak pernah dimutasi.

/** Tugas yang belum selesai (TODO dan IN_PROGRESS). */
fun openTasks(tasks: List<Task>): List<Task> =
    tasks.filter { it.status != TaskStatus.DONE }

/** Tugas dengan [priority] tertentu, diurutkan alfabetis menurut judul (tidak peka huruf besar/kecil). */
fun tasksByPriority(
    tasks: List<Task>,
    priority: TaskPriority,
): List<Task> = tasks
    .filter { it.priority == priority }
    .sortedBy { it.title.lowercase() }

/**
 * Mencari [keyword] pada judul atau description, tanpa peka huruf besar/kecil.
 * Keyword blank atau tidak ada yang cocok menghasilkan list kosong, bukan exception.
 */
fun searchByKeyword(
    tasks: List<Task>,
    keyword: String,
): List<Task> {
    val key = keyword.trim()
    if (key.isEmpty()) return emptyList()
    return tasks.filter {
        it.title.contains(key, ignoreCase = true) ||
            it.description?.contains(key, ignoreCase = true) == true
    }
}

/** Mengelompokkan task per status. Semua status selalu ada sebagai key (value kosong jika tidak ada task). */
fun groupByStatus(tasks: List<Task>): Map<TaskStatus, List<Task>> =
    TaskStatus.values().associateWith { status -> tasks.filter { it.status == status } }

/** Total estimasi menit untuk tugas yang belum selesai. */
fun totalOpenMinutes(tasks: List<Task>): Int =
    openTasks(tasks).sumOf { it.estimatedMinutes }
