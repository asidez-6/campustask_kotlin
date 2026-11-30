package id.ac.uin.campustasks.domain

/** Hasil pembuatan task: himpunan tertutup, sehingga `when` dapat dicek exhaustive oleh compiler. */
sealed interface CreateTaskResult {
    data class Success(val task: Task) : CreateTaskResult
    data class Invalid(val errors: List<String>) : CreateTaskResult
}
