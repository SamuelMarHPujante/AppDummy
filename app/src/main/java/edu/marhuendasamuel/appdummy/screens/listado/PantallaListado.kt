package edu.marhuendasamuel.appdummy.screens.listado

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.marhuendasamuel.appdummy.screens.componentes.MuestraLibros
import edu.marhuendasamuel.appdummy.screens.componentes.LibrosEvento
import edu.marhuendasamuel.appdummy.screens.componentes.rememberBackupLauncherYDialogo

@Composable
fun PantallaListado(
    viewModel: LibrosViewModel = viewModel(factory = LibrosViewModel.Factory),
    onNavegaADetalle: (String) -> Unit = {},
    onNavegaANuevoLibro: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val autorSeleccionado by viewModel.autorSeleccionado.collectAsStateWithLifecycle()
    val autores by viewModel.autores.collectAsStateWithLifecycle()
    val estaSincronizando by viewModel.estaSincronizando.collectAsStateWithLifecycle()
    val hayConexion by viewModel.hayConexion.collectAsStateWithLifecycle()
    val ultimaSincronizacion by viewModel.ultimaSincronizacion.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    val context = LocalContext.current
    val resumenImportacion by viewModel.resumenImportacion.collectAsStateWithLifecycle()

    val abrirSelectorImportacion = rememberBackupLauncherYDialogo(
        resumenImportacion = resumenImportacion,
        onImportarUri = viewModel::importarBackup,
        onCerrarResumen = viewModel::cerrarResumenImportacion
    )

    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is LibrosEvento.MostrarSnackbar -> {
                    snackbarJob?.cancel()
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarJob = scope.launch {
                        snackbarHostState.showSnackbar(evento.mensaje)
                    }
                }
                is LibrosEvento.NavegarADetalle -> { /* navController.navigate(ruta tipada — ver T3) */ }
                is LibrosEvento.CompartirBackup -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_STREAM, evento.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val chooser = Intent.createChooser(sendIntent, "Compartir copia de seguridad")
                    context.startActivity(chooser)
                }
            }
        }
    }

    MuestraLibros(
        tituloApp = "AppDummy - Biblioteca",
        placeholderBusqueda = "Buscar en mi biblioteca...",
        onNavegaADetalle = onNavegaADetalle,
        onNavegaANuevoLibro = onNavegaANuevoLibro,

        iconoVacio = Icons.AutoMirrored.Filled.MenuBook,
        tituloVacio = "Tu biblioteca está vacía",
        subtituloVacio = "Puedes buscarlo en Open Library y añadirlo a tu biblioteca.",
        mostrarBotonAnyadir = true,

        uiState = uiState,
        busqueda = busqueda,
        autorSeleccionado = autorSeleccionado,
        autores = autores,
        estaSincronizando = estaSincronizando,
        hayConexion = hayConexion,
        ultimaSincronizacion = ultimaSincronizacion,

        onBusquedaChanged = viewModel::actualizarBusqueda,
        onAutorSelected = viewModel::actualizarAutorSeleccionado,
        onToggleFavorito = { viewModel.toggleFavorito(it) },
        onToggleLeido = { viewModel.toggleLeido(it) },

        onSincronizar = viewModel::sincronizar,
        onExportarBackup = viewModel::exportarBackup,
        onImportarBackup = abrirSelectorImportacion,
        snackbarHostState = snackbarHostState
    )
}

@Preview(showBackground = true)
@Composable
fun PantallaListadoPreview() {
    MaterialTheme {
        PantallaListado()
    }
}
