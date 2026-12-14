package edu.marhuendasamuel.appdummy.data.datasource.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import edu.marhuendasamuel.appdummy.data.model.Libro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class BackupDataSource(private val context: Context) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportarAJson(libros: List<Libro>): Uri = withContext(Dispatchers.IO) {
        val dtos = libros.map { it.toBackupDto() }
        val contenidoJson = json.encodeToString(dtos)

        val archivoBackup = File(context.cacheDir, "appdummy_backup.json")
        archivoBackup.writeText(contenidoJson, Charsets.UTF_8)

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivoBackup
        )
    }

    suspend fun leerDesdeJson(uri: Uri): List<BackupLibroDto> = withContext(Dispatchers.IO) {
        val contenido = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
        } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado")

        if (contenido.isBlank()) {
            throw IllegalArgumentException("El archivo JSON está vacío")
        }

        json.decodeFromString<List<BackupLibroDto>>(contenido)
    }
}