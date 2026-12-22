package edu.marhuendasamuel.appdummy.screens.favoritos

import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.marhuendasamuel.appdummy.screens.componentes.MuestraLibros
import edu.marhuendasamuel.appdummy.screens.componentes.LibrosEvento
import edu.marhuendasamuel.appdummy.screens.componentes.rememberBackupLauncherYDialogo
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun PantallaFavoritos(
    viewModel: FavoritosViewModel = viewModel(factory = FavoritosViewModel.Factory),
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
        tituloApp = "AppDummy - Favoritos",
        placeholderBusqueda = "Buscar en mis favoritos...",
        onNavegaADetalle = onNavegaADetalle,
        onNavegaANuevoLibro = onNavegaANuevoLibro,

        iconoVacio = Icons.Default.FavoriteBorder,
        tituloVacio = "Aún no tienes favoritos",
        subtituloVacio = "Pulsa el corazón en cualquier libro de tu catálogo para guardarlo aquí.",
        mostrarBotonAnyadir = false,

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
fun PantallaFavoritosPreview() {
    MaterialTheme {
        PantallaFavoritos()
    }
}
