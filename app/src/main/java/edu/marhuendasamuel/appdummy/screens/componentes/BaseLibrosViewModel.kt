package edu.marhuendasamuel.appdummy.screens.componentes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import edu.marhuendasamuel.appdummy.data.repository.ResultadoImportacion
import edu.marhuendasamuel.appdummy.data.model.Libro
import edu.marhuendasamuel.appdummy.data.repository.LibrosRepository
import edu.marhuendasamuel.appdummy.data.repository.ResultadoSincronizacion
import edu.marhuendasamuel.appdummy.utils.ObservadorConectividad
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
abstract class BaseLibrosViewModel(
    protected val repository: LibrosRepository,
    observadorConectividad: ObservadorConectividad,
    flujoPrincipal: Flow<List<Libro>>
) : ViewModel() {

    // ─── Texto de búsqueda
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // ─── Estado de la sincronización
    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando: StateFlow<Boolean> = _estaSincronizando.asStateFlow()

    // ─── Eventos de un solo consumo (Snackbar)
    private val _eventos = MutableSharedFlow<LibrosEvento>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    private val _autores = MutableStateFlow(listOf("Todos"))
    val autores: StateFlow<List<String>> = _autores.asStateFlow()

    // ─── Búsqueda por autor
    private val _autorSeleccionado = MutableStateFlow("Todos")
    val autorSeleccionado: StateFlow<String> = _autorSeleccionado.asStateFlow()

    // ─── Conectividad
    val hayConexion: StateFlow<Boolean> = observadorConectividad.hayConexion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    // ─── Resumen de importación para el AlertDialog
    private val _resumenImportacion = MutableStateFlow<ResultadoImportacion?>(null)
    val resumenImportacion: StateFlow<ResultadoImportacion?> = _resumenImportacion.asStateFlow()

    // ─── Instante de la última sincronización
    val ultimaSincronizacion: StateFlow<Long?> = repository.observarUltimaSincronizacion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ─── Estado principal
    val uiState: StateFlow<LibrosUiState> = _busqueda
        .debounce(300.milliseconds)      // no consultar en cada pulsación
        .distinctUntilChanged()
        .flatMapLatest { texto ->
            if (texto.isBlank()) flujoPrincipal
            else repository.observarPorTitulo(texto)
        }
        .map<List<Libro>, LibrosUiState> {
            cargarAutores()
            LibrosUiState.Exito(it)
        }
        .catch { error -> emit(LibrosUiState.Error(error.message ?: "Error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibrosUiState.Cargando
        )

    init {
        sincronizar(forzar = true)
    }

    fun cargarAutores() {
        viewModelScope.launch {
            val autores = repository.obtenerAutores() ?: emptyList()
            _autores.value = listOf("Todos") + autores
        }
    }

    fun actualizarAutorSeleccionado(autor: String) { _autorSeleccionado.value = autor }

    fun actualizarBusqueda(texto: String) { _busqueda.value = texto }

    fun toggleFavorito(libro: Libro) {
        viewModelScope.launch {
            repository.toggleFavorito(libro.id)
            _eventos.emit(
                LibrosEvento.MostrarSnackbar(
                    if (libro.esFavorito) "\"${libro.titulo}\" eliminado de favoritos"
                    else "\"${libro.titulo}\" añadido a favoritos"
                )
            )
        }
    }

    fun toggleLeido(libro: Libro) {
        viewModelScope.launch {
            repository.toggleLeido(libro.id)
            _eventos.emit(
                LibrosEvento.MostrarSnackbar(
                    if (libro.leido) "\"${libro.titulo}\" marcado como no leído"
                    else "\"${libro.titulo}\" marcado como leído"
                )
            )
        }
    }

    // ─── Sincronización
    fun sincronizar(forzar: Boolean = true) {
        if (_estaSincronizando.value) return

        viewModelScope.launch {
            if (!hayConexion.value) {
                _eventos.emit(
                    LibrosEvento.MostrarSnackbar("Sin conexión: se muestran los datos guardados.")
                )
                return@launch
            }

            _estaSincronizando.value = true
            try {
                val resultado = repository.sincronizarBiblioteca(forzar)
                if (forzar || resultado.comprobados > 0 || resultado.haFallado) {
                    _eventos.emit(LibrosEvento.MostrarSnackbar(mensajeDe(resultado)))
                }
            } finally {
                _estaSincronizando.value = false
            }
        }
    }

    private fun mensajeDe(resultado: ResultadoSincronizacion): String = when {
        resultado.haFallado -> resultado.error ?: "No se ha podido sincronizar."
        resultado.comprobados == 0 -> "La biblioteca ya está actualizada."
        resultado.actualizados == 0 -> "Comprobados ${resultado.comprobados} libros, sin cambios."
        else -> "Actualizados ${resultado.actualizados} de ${resultado.comprobados} libros."
    }

    // ─── Copia de seguridad
    fun cerrarResumenImportacion() {
        _resumenImportacion.value = null
    }

    fun exportarBackup() {
        viewModelScope.launch {
            repository.exportarBiblioteca()
                .onSuccess { uri ->
                    _eventos.emit(LibrosEvento.CompartirBackup(uri))
                }
                .onFailure { error ->
                    _eventos.emit(
                        LibrosEvento.MostrarSnackbar(
                            error.message ?: "Error al exportar la biblioteca"
                        )
                    )
                }
        }
    }

    fun importarBackup(uri: Uri) {
        viewModelScope.launch {
            repository.importarBiblioteca(uri)
                .onSuccess { resultado ->
                    _resumenImportacion.value = resultado
                }
                .onFailure { error ->
                    _eventos.emit(
                        LibrosEvento.MostrarSnackbar(
                            "Error al importar: ${error.message ?: "fichero no válido"}"
                        )
                    )
                }
        }
    }
}
