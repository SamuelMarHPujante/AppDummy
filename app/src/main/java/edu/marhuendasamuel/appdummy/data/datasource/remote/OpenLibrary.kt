package edu.marhuendasamuel.appdummy.data.datasource.remote

object OpenLibrary {
    const val BASE_URL = "https://openlibrary.org/"
    const val COVERS_URL = "https://covers.openlibrary.org/b/"
    const val CAMPOS = "key,title,author_name,first_publish_year,isbn,cover_i"
    const val USER_AGENT = "AppDummy/1.0 (samuelmarhpujante@gmail.com)"

    // Tamaños disponibles: S (small), M (medium), L (large)
    fun urlCaratulaPorId(coverId: Int?, tamanyo: String = "L"): String? =
        coverId?.let { "${COVERS_URL}id/$it-$tamanyo.jpg?.default=false" }

    fun urlCaratulaPorIsbn(isbn: String?, tamanyo: String = "L"): String? =
        isbn?.takeIf { it.isNotBlank() }
            ?.let { "${COVERS_URL}isbn/$it-$tamanyo.jpg?.default=false" }
}