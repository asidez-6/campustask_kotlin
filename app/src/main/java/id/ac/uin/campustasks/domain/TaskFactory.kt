package id.ac.uin.campustasks.domain

/**
 * Membuat Task yang sah. Input divalidasi terlebih dahulu, lalu dinormalisasi:
 * - title di-trim
 * - description di-trim; null atau blank menjadi null
 * - tag di-trim, diubah ke huruf kecil, dan duplikat dibuang
 *
 * Tidak ada exception untuk input pengguna yang salah; hasilnya [CreateTaskResult.Invalid].
 */
fun createTask(
    id: Long,
    title: String,
    description: String?,
    priority: TaskPriority,
    estimatedMinutes: Int,
    tags: Set<String> = emptySet(),
): CreateTaskResult {
    val errors = TaskValidator.validate(title, estimatedMinutes, tags)
    if (errors.isNotEmpty()) return CreateTaskResult.Invalid(errors)

    return CreateTaskResult.Success(
        Task(
            id = id,
            title = title.trim(),
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            priority = priority,
            estimatedMinutes = estimatedMinutes,
            tags = tags.map { it.trim().lowercase() }.toSet(),
        ),
    )
}
