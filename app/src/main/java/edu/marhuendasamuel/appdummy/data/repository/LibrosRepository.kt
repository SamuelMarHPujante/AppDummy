package edu.marhuendasamuel.appdummy.data.repository

import edu.marhuendasamuel.appdummy.data.datasource.local.LocalDataSource
import edu.marhuendasamuel.appdummy.data.datasource.remote.RemoteDataSource
import edu.marhuendasamuel.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    // ─── Lectura local
    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()
    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)

    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)
    suspend fun insertarIgnorando(libros: List<Libro>) = localDataSource.insertarIgnorado(libros)
    suspend fun obtenerAutores(): List<String>? = localDataSource.obtenerAutores()
    suspend fun obtenerPorId(id: String): Libro? = localDataSource.obtenerPorId(id)

    // ─── Escritura local
    suspend fun guardarLibro(libro: Libro) = localDataSource.guardar(libro)

    // ─── Escritura remota
    suspend fun buscarEnApiPorTitulo(titulo: String): Result<List<Libro>> =
        ejecutarPeticion { remoteDataSource.buscarPorTitulo(titulo) }

    suspend fun buscarEnApiPorIsbn(isbn: String): Result<Libro?> =
        ejecutarPeticion { remoteDataSource.buscarPorIsbn(isbn) }

    private suspend fun <T> ejecutarPeticion(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión a internet. Comprueba la red."))
        } catch (e: HttpException) {
            Result.failure(Exception(mensajeDeError(e.code())))
        }

    private fun mensajeDeError(codigo: Int): String = when (codigo) {
        403 -> "Acceso denegado: se ha superado el límite de peticiones."
        404 -> "Recurso no encontrado en Open Library."
        429 -> "Demasiadas peticiones. Inténtalo dentro de unos segundos."
        in 500..599 -> "Error del servidor de Open Library ($codigo)."
        else -> "Error HTTP $codigo"
    }


    // ─── Código temporal
    private val libros = listOf(
        Libro(
            id = "1",
            titulo = "Proyecto Hail Mary",
            autor = "Andy Weir",
            year = 2021,
            isbn = "9788418037016",
            cover = "https://covers.openlibrary.org/b/isbn/9788418037016-L.jpg",
            esFavorito = true,
            leido = false
        ),
        Libro(
            id = "2",
            titulo = "Juego de tronos",
            autor = "George R.R. Martin",
            year = 1996,
            isbn = "9780307951182",
            cover = "https://covers.openlibrary.org/b/isbn/9780307951182-L.jpg",
            esFavorito = true,
            leido = true
        ),
        Libro("3", "Festín de cuervos", "George R.R. Martin", 2005, "9780307951212", "https://covers.openlibrary.org/b/isbn/9780307951212-L.jpg", false, false),
        Libro("4", "Cementerio de Animales", "Stephen King", 1983, "9788401499845", "https://covers.openlibrary.org/b/isbn/9788401499845-L.jpg", false, true),
        Libro("5", "El juego de Ender", "Orson Scott Card", 1985, "9788498720068", "https://covers.openlibrary.org/b/isbn/9788498720068-L.jpg", false, true)
    )

    // Se modifica para hacer una carga inicial.
    fun getLibros(): List<Libro> {
        return libros
    }
}