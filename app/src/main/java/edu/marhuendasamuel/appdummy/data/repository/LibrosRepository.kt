package edu.marhuendasamuel.appdummy.data.repository

import android.net.Uri
import edu.marhuendasamuel.appdummy.data.datasource.backup.toLibro
import edu.marhuendasamuel.appdummy.data.datasource.backup.BackupDataSource
import edu.marhuendasamuel.appdummy.data.datasource.local.LocalDataSource
import edu.marhuendasamuel.appdummy.data.datasource.remote.RemoteDataSource
import edu.marhuendasamuel.appdummy.data.model.Libro
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.sin
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource,
    private val backupDataSource: BackupDataSource
) {
    companion object {
        private val PERIODO_VALIDEZ = 7.days
        private const val MAXIMO_POR_SINCRONIZACION = 20
        private val PAUSA_ENTRE_PETICIONES = 1_100.milliseconds
    }

    // ─── Lectura local
    fun observarLibros(): Flow<List<Libro>> = localDataSource.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()
    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)

    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(texto)

    fun observarUltimaSincronizacion(): Flow<Long?> =
        localDataSource.observarUltimaSincronizacion()

    // ─── Escritura local

    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)
    suspend fun obtenerAutores(): List<String>? = localDataSource.obtenerAutores()
    suspend fun obtenerPorId(id: String): Libro? = localDataSource.obtenerPorId(id)
    suspend fun guardarLibro(libro: Libro) = localDataSource.guardar(libro)
    suspend fun insertarIgnorando(libros: List<Libro>) = localDataSource.insertarIgnorado(libros)

    // ─── Escritura remota

    suspend fun buscarEnApiPorTitulo(titulo: String): Result<List<Libro>> =
        ejecutarPeticion { remoteDataSource.buscarPorTitulo(titulo) }

    suspend fun buscarEnApiPorIsbn(isbn: String): Result<Libro?> =
        ejecutarPeticion { remoteDataSource.buscarPorIsbn(isbn) }

    // ─── Sincronización offline-first

    suspend fun sincronizarBiblioteca(forzar: Boolean = false): ResultadoSincronizacion {
        val ahora = System.currentTimeMillis()
        val limite = if (forzar) ahora else ahora - PERIODO_VALIDEZ.inWholeMilliseconds

        val pendientes = localDataSource.obtenerCaducados(limite, MAXIMO_POR_SINCRONIZACION)
        if (pendientes.isEmpty()) return ResultadoSincronizacion()

        var actualizados = 0
        var sinCambios = 0

        for ((indice, libro) in pendientes.withIndex()) {
            if (indice > 0) delay(PAUSA_ENTRE_PETICIONES)
            val remoto = ejecutarPeticion { remoteDataSource.buscarPorIsbn(libro.isbn) }
                .getOrElse { error ->
                    return ResultadoSincronizacion(actualizados, sinCambios, error.message)
                }

            val instante = System.currentTimeMillis()

            if (remoto == null) {
                localDataSource.marcarComprobado(libro.id, instante)
                sinCambios++
            } else {
                localDataSource.refrescarDesdeRed(
                    id = libro.id,
                    datos = remoto.copy(isbn = remoto.isbn.ifBlank { libro.isbn }),
                    instante = instante
                )
                actualizados++
            }
        }

        return ResultadoSincronizacion(actualizados, sinCambios)
    }

    // ─── Traducción de excepciones a Result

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

    // ─── Copia de seguridad

    suspend fun exportarBiblioteca(): Result<Uri> = runCatching {
        val libros = observarLibros().first()
        backupDataSource.exportarAJson(libros)
    }

    suspend fun importarBiblioteca(uri: Uri): Result<ResultadoImportacion> = runCatching {
        val dtos = backupDataSource.leerDesdeJson(uri)
        val libros = dtos.map { it.toLibro() }
        localDataSource.fusionarBackup(libros)
    }
}