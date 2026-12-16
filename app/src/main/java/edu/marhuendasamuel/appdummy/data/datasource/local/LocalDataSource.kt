package edu.marhuendasamuel.appdummy.data.datasource.local

import edu.marhuendasamuel.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val dao: LibrosDao) {
    fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()
    fun observarPorTitulo(busqueda: String): Flow<List<Libro>> = dao.observarPorTitulo(busqueda)
    fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)

    // ─── Escritura

    suspend fun upsertconservandoFavorito(libros: List<Libro>, instante: Long) =
        dao.upsertConservandoFavorito(libros, instante)

    suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = dao.toggleLeido(id)
    suspend fun insertarIgnorado(libros: List<Libro>) = dao.insertarIgnorado(libros)
    suspend fun obtenerAutores(): List<String>? = dao.obtenerAutores()
    suspend fun obtenerPorId(id: String): Libro? = dao.obtenerPorId(id)
    suspend fun guardar(libro: Libro) = dao.upsert(libro)

    // ─── Sincronización

    suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro> =
        dao.obtenerCaducados(anteriorA, maximo)

    fun observarUltimaSincronizacion(): Flow<Long?> = dao.observarUltimaSincronizacion()

    suspend fun marcarComprobado(id: String, instante: Long) =
        dao.marcarComprobado(id, instante)

    suspend fun refrescarDesdeRed(id: String, datos: Libro, instante: Long) =
        dao.actualizarDesdeRed(
            id = id,
            titulo = datos.titulo,
            autor = datos.autor,
            year = datos.year,
            isbn = datos.isbn,
            cover = datos.cover,
            actualizadoEn = instante
        )

    // ─── Importación de copia de seguridad

    suspend fun fusionarBackup(libros: List<Libro>) = dao.fusionarBackup(libros)
}