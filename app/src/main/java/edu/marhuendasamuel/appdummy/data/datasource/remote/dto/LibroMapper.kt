package edu.marhuendasamuel.appdummy.data.datasource.remote.dto

import edu.marhuendasamuel.appdummy.data.datasource.remote.OpenLibrary
import edu.marhuendasamuel.appdummy.data.model.Libro

fun LibroDto.toLibro(isbnBuscado: String? = null): Libro? {
    val idObra = key ?: return null
    val tituloObra = title?.takeIf { it.isNotBlank() } ?: return null

    val isbn13 = isbnBuscado
        ?: isbn?.firstOrNull { it.length == 13 }
        ?: isbn?.firstOrNull()
        ?: ""

    return Libro(
        id = idObra,
        titulo = tituloObra,
        autor = authorName
            ?.filter { it.isNotBlank() }
            ?.joinToString(", ")
            ?.takeIf { it.isNotBlank() }
            ?: "Autor desconocido",
        year = firstPublishYear,
        isbn = isbn13,
        cover = OpenLibrary.urlCaratulaPorId(coverId)
            ?: OpenLibrary.urlCaratulaPorIsbn(isbn13)
    )
}

fun List<LibroDto>.toLibros(): List<Libro> = mapNotNull { it.toLibro() }