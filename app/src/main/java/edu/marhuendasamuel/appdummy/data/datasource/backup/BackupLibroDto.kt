package edu.marhuendasamuel.appdummy.data.datasource.backup

import edu.marhuendasamuel.appdummy.data.model.Libro
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BackupLibroDto(
    val id: String,
    val titulo: String,
    val autor: String,
    val year: Int? = 1900,
    val isbn: String = "",
    val cover: String? = null,
    @SerialName("es_favorito")
    val esFavorito: Boolean = false,
    val leido: Boolean = false,
    )

fun Libro.toBackupDto() = BackupLibroDto(
    id = id,
    titulo = titulo,
    autor = autor,
    year = year,
    isbn = isbn,
    cover = cover,
    esFavorito = esFavorito,
    leido = leido
)

fun BackupLibroDto.toLibro() = Libro(
    id = id,
    titulo = titulo,
    autor = autor,
    year = year,
    isbn = isbn,
    cover = cover,
    esFavorito = esFavorito,
    leido = leido
)