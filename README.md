# CampusTasks - Kotlin Domain Model

Tugas Individu Pertemuan 2, Mobile Programming.
Nama / NIM: **[isi nama]** / 240605110199  |  Branch: `assignment/kotlin-domain-240605110199`

Pada tahap ini belum ada UI, database, atau network. Fokusnya adalah model domain
yang aman terhadap null, tidak mengubah input, dan dibuktikan lewat unit test.

## Aturan Domain

1. Setiap `Task` punya `id`, `title`, `description?`, `priority`, `status`, `estimatedMinutes`, dan `tags: Set<String>`.
2. `title` wajib 3-80 karakter **setelah trim**.
3. `description` boleh tidak ada (`String?`). Description null atau blank disimpan sebagai `null`.
4. `estimatedMinutes` harus 5-480 menit (batas termasuk).
5. Tag tidak boleh blank. Tag dinormalisasi: di-trim, diubah ke huruf kecil, duplikat dibuang.
6. Task baru berstatus `TODO`. `markInProgress()` dan `markDone()` mengembalikan salinan baru; instance lama tidak berubah.
7. Semua query (`openTasks`, `tasksByPriority`, `searchByKeyword`, `groupByStatus`) tidak mengubah list masukan.
8. Hasil pembuatan task adalah `CreateTaskResult.Success` atau `CreateTaskResult.Invalid` (memuat **semua** pesan error, bukan hanya yang pertama).
9. `searchByKeyword` tidak peka huruf besar/kecil, mencari di title dan description. Keyword blank atau tanpa hasil menghasilkan list kosong, bukan exception.
10. `findById` bersifat generic (`T : Identifiable`) dan mengembalikan `null` jika id tidak ditemukan.

## Struktur

```
app/src/main/java/id/ac/uin/campustasks/domain/
  Identifiable.kt      interface + generic findById
  TaskPriority.kt      enum LOW, MEDIUM, HIGH
  TaskStatus.kt        enum TODO, IN_PROGRESS, DONE
  Task.kt              data class + markInProgress / markDone
  CreateTaskResult.kt  sealed interface Success / Invalid
  TaskValidator.kt     aturan validasi, mengembalikan semua error
  TaskFactory.kt       createTask(): validasi + normalisasi
  TaskQueries.kt       openTasks, tasksByPriority, searchByKeyword, groupByStatus, totalOpenMinutes
app/src/test/java/id/ac/uin/campustasks/domain/
  TaskValidatorTest.kt  TaskFactoryTest.kt  TaskQueriesTest.kt
```

Jika nama package project Anda berbeda dari `id.ac.uin.campustasks`, ubah baris `package` di setiap file
(atau gunakan Refactor > Rename pada package di Android Studio).

## Cara Menjalankan Test

- **Android Studio:** klik kanan folder `app/src/test/java/.../domain` > *Run Tests in 'domain'*.
- **Gradle (macOS/Linux):** `./gradlew testDebugUnitTest`
- **Gradle (Windows):** `gradlew.bat testDebugUnitTest`
- Laporan HTML: `app/build/reports/tests/testDebugUnitTest/index.html`

Dependency yang dibutuhkan (template Empty Activity biasanya sudah menyertakannya):
`testImplementation("junit:junit:4.13.2")`.

## Pemetaan Test Case Minimum

| ID | Skenario | Test |
|----|----------|------|
| T01 | Title dan estimasi valid | `TaskFactoryTest.T01 ...` |
| T02 | Title blank | `TaskFactoryTest.T02 ...` |
| T03 | Title tepat 3 karakter | `TaskFactoryTest.T03 ...`, `TaskValidatorTest` |
| T04 | Title 81 karakter | `TaskFactoryTest.T04 ...`, `TaskValidatorTest` |
| T05 | Estimasi tepat 5 | `TaskFactoryTest.T05 ...`, `TaskValidatorTest` |
| T06 | Estimasi 481 | `TaskFactoryTest.T06 ...`, `TaskValidatorTest` |
| T07 | Description blank menjadi null | `TaskFactoryTest.T07 ...` |
| T08 | Tag whitespace dan duplikat | `TaskFactoryTest.T08 ...` |
| T09 | `markDone` menghasilkan instance baru | `TaskQueriesTest.T09 ...` |
| T10 | Search tanpa hasil | `TaskQueriesTest.T10 ...` |

Total 39 test: happy path, failure path, dan boundary (3, 80, 81, 5, 480, 481 serta title yang dihitung setelah trim).

## Refleksi

> Draf awal. Ganti dengan pengalaman Anda sendiri sebelum dikumpulkan.

Bagian yang paling mengubah cara saya memodelkan data adalah memisahkan "input yang boleh salah" dari
"model yang selalu sah". Sebelumnya saya cenderung melempar exception ketika judul kosong. Sekarang
kesalahan pengguna menjadi `CreateTaskResult.Invalid`, sehingga compiler memaksa pemanggil menangani
kedua kemungkinan lewat `when` yang exhaustive. Compiler paling membantu pada null safety: karena
`description` bertipe `String?`, saya tidak bisa lupa menangani kasus kosong, dan saya tidak perlu
memakai `!!` sama sekali. Test boundary juga mengubah kebiasaan. Menulis test untuk panjang title 3, 80,
dan 81 membuat saya sadar bahwa aturan "3-80 karakter" ambigu jika spasi ikut dihitung, sehingga saya
memutuskan panjang diukur setelah trim dan mengujinya. Bagian yang masih rawan adalah normalisasi tag.
Saya memilih huruf kecil agar "Kotlin" dan "kotlin" dianggap sama, tetapi keputusan itu berasal dari
asumsi saya sendiri dan bukan dari spesifikasi. Jika kebutuhan aplikasi berubah, aturan itu harus
didiskusikan dulu lalu diubah bersama testnya. Pelajaran terbesarnya: aturan yang tidak ditulis sebagai
test akan mudah berubah diam-diam saat kode dirapikan.

## Penggunaan AI

| Item | Keterangan |
|------|------------|
| Tool | Claude (Anthropic) |
| Prompt ringkas | Diberi teks modul Pertemuan 2 dan diminta membantu mengerjakan tugas individu CampusTasks |
| Bagian yang dipengaruhi | Draf seluruh source di `domain/`, seluruh unit test, draf README dan refleksi |
| Verifikasi yang dilakukan | Source dan test dikompilasi dengan compiler Kotlin 2.0.21 (`-Werror`, tanpa warning) dan dijalankan dengan JUnit 4.13.2: 39 test lulus. Pencarian `!!`, `TODO()`, catch kosong, dan `@Ignore` tidak menemukan apa pun. **[Isi: verifikasi Anda sendiri di Android Studio / Gradle]** |
| Perubahan setelah verifikasi | **[Isi: apa yang Anda ubah, atau tulis "tidak ada"]** |
