package edu.marhuendasamuel.appdummy.screens.nuevo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.marhuendasamuel.appdummy.AppDummyApplication
import edu.marhuendasamuel.appdummy.data.model.Libro
import edu.marhuendasamuel.appdummy.data.repository.LibrosRepository
import edu.marhuendasamuel.appdummy.utils.Isbn
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
class NuevoLibroViewModel (
    private val repository: LibrosRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NuevoLibroUiState())
    val uiState: StateFlow<NuevoLibroUiState> = _uiState.asStateFlow()

    private val consultaTitulo = MutableStateFlow("")

    init {
        viewModelScope.launch {
            consultaTitulo
                .debounce(500.milliseconds)
                .distinctUntilChanged()
                .filter { it.length >= 3 }
                .collectLatest { texto -> buscarSugerencias(texto) }
        }
    }

    // ─── Actualización de los campos del formulario

    fun actualizarTitulo(texto: String) {
        _uiState.update { it.copy(titulo = texto, mensaje = null) }
        consultaTitulo.value = texto
    }

    fun actualizarAutor(texto: String) = _uiState.update { it.copy(autor = texto) }
    fun actualizarYear(texto: String) =
        _uiState.update { it.copy(year = texto.filter { c -> c.isDigit() }.take(4)) }

    fun actualizarIsbn(texto: String) =
        _uiState.update { it.copy(isbn = Isbn.normalizar(texto).take(13), mensaje = null) }


    // ─── Búsqueda por ISBN: se dispara al pulsar la lupa

    fun buscarPorIsbn() {
        val isbn = _uiState.value.isbn

        if (!Isbn.esValido13(isbn)) {
            _uiState.update { it.copy(mensaje = "El ISBN-13 no es válido.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(buscando = true, mensaje = null) }

            repository.buscarEnApiPorIsbn(isbn)
                .onSuccess { libro ->
                    if (libro == null) {
                        _uiState.update {
                            it.copy(
                                buscando = false,
                                mensaje = "Sin resultados para el ISBN $isbn."
                            )
                        }
                    } else {
                        rellenarCon(libro)
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(buscando = false, mensaje = error.message) }
                }
        }
    }


    // ─── Búsqueda por título: la lanza el debounce del init

    private suspend fun buscarSugerencias(titulo: String) {
        _uiState.update { it.copy(buscando = true, mensaje = null) }

        repository.buscarEnApiPorTitulo(titulo)
            .onSuccess { libros ->
                _uiState.update { it.copy(buscando = false, sugerencias = libros) }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(buscando = false, sugerencias = emptyList(), mensaje = error.message)
                }
            }
    }

    fun seleccionarSugerencia(libro: Libro) = rellenarCon(libro)

    private fun rellenarCon(libro: Libro) {
        _uiState.update { estado ->
            estado.copy(
                titulo = libro.titulo,
                autor = libro.autor,
                year = libro.year?.toString().orEmpty(),
                isbn = libro.isbn.ifBlank { estado.isbn },
                cover = libro.cover,
                idOpenLibrary = libro.id,
                sugerencias = emptyList(),
                buscando = false,
                mensaje = null
            )
        }

        consultaTitulo.value = libro.titulo
    }


    // ─── Alta en Room

    fun guardar() {
        val estado = _uiState.value
        if (!estado.puedeGuardar) return

        viewModelScope.launch {
            val libro = Libro(
                id = estado.idOpenLibrary ?: "/local/${UUID.randomUUID()}",
                titulo = estado.titulo.trim(),
                autor = estado.autor.trim(),
                year = estado.year.toIntOrNull(),
                isbn = estado.isbn,
                cover = estado.cover
            )
            repository.guardarLibro(libro)
            _uiState.update { it.copy(guardado = true) }
        }
    }

    fun limpiarMensaje() = _uiState.update { it.copy(mensaje = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication
                NuevoLibroViewModel(app.container.librosRepository)
            }
        }
    }
}