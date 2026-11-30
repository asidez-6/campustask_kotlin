package id.ac.uin.campustasks.domain

/** Kontrak untuk objek domain yang memiliki identifier numerik unik. */
interface Identifiable {
    val id: Long
}

/**
 * Mencari objek pertama dengan [id] yang sama.
 *
 * Mengembalikan null (bukan exception) jika tidak ada yang cocok, sehingga
 * pemanggil wajib menangani kemungkinan data tidak ditemukan.
 */
fun <T : Identifiable> findById(
    items: List<T>,
    id: Long,
): T? = items.firstOrNull { it.id == id }
