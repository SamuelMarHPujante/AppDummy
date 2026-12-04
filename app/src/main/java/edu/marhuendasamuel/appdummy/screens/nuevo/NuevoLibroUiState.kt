package edu.marhuendasamuel.appdummy.screens.nuevo

import edu.marhuendasamuel.appdummy.data.model.Libro

data class NuevoLibroUiState (
    val titulo: String = "",
    val autor: String = "",
    val year: String = "",
    val isbn: String = "",
    val cover: String? = null,

    val idOpenLibrary: String? = null,

    val sugerencias: List<Libro> = emptyList(),

    val buscando: Boolean = false,
    val mensaje: String? = null,
    val guardado: Boolean = false
) {
    val puedeGuardar: Boolean
        get() = titulo.isNotBlank() && autor.isNotBlank() && !buscando
}