package edu.marhuendasamuel.appdummy.data.datasource.remote

import edu.marhuendasamuel.appdummy.data.datasource.remote.dto.toLibro
import edu.marhuendasamuel.appdummy.data.datasource.remote.dto.toLibros
import edu.marhuendasamuel.appdummy.data.model.Libro

class RemoteDataSource(private val apiService: OpenLibraryApiService) {
    suspend fun buscarPorTitulo(titulo: String, limite: Int = 10): List<Libro> =
        apiService.buscarPorTitulo(titulo = titulo, limite = limite)
            .docs
            .orEmpty()
            .toLibros()

    suspend fun buscarPorIsbn(isbn: String): Libro? =
        apiService.buscar(consulta = "isbn:$isbn", limite = 1)
            .docs
            ?.firstOrNull()
            ?.toLibro(isbnBuscado = isbn)
}