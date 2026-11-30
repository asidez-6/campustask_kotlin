package id.ac.uin.campustasks.domain

/** Memeriksa aturan domain dan mengembalikan SELURUH pesan kesalahan (bukan hanya yang pertama). */
object TaskValidator {
    const val MIN_TITLE_LENGTH = 3
    const val MAX_TITLE_LENGTH = 80
    const val MIN_MINUTES = 5
    const val MAX_MINUTES = 480

    const val TITLE_ERROR = "Judul harus terdiri dari 3-80 karakter"
    const val MINUTES_ERROR = "Estimasi harus berada pada 5-480 menit"
    const val TAG_ERROR = "Tag tidak boleh kosong"

    /** List kosong berarti input valid. Panjang judul dihitung setelah trim. */
    fun validate(
        title: String,
        estimatedMinutes: Int,
        tags: Collection<String> = emptyList(),
    ): List<String> {
        val cleanTitle = title.trim()
        return buildList {
            if (cleanTitle.length !in MIN_TITLE_LENGTH..MAX_TITLE_LENGTH) add(TITLE_ERROR)
            if (estimatedMinutes !in MIN_MINUTES..MAX_MINUTES) add(MINUTES_ERROR)
            if (tags.any { it.isBlank() }) add(TAG_ERROR)
        }
    }
}
