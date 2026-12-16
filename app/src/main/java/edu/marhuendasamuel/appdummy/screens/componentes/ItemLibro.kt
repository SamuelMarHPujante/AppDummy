package edu.marhuendasamuel.appdummy.screens.common

import android.text.format.DateUtils
import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import edu.marhuendasamuel.appdummy.R
import edu.marhuendasamuel.appdummy.data.model.Libro
import edu.marhuendasamuel.appdummy.screens.componentes.LibrosUiState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuestraLibros(
    tituloApp: String = "AppDummy",
    placeholderBusqueda: String = "Buscar en mi biblioteca...",
    onNavegaADetalle: (String) -> Unit,
    onNavegaANuevoLibro: () -> Unit = {},

    iconoVacio: ImageVector = Icons.AutoMirrored.Filled.MenuBook,
    tituloVacio: String = "Tu biblioteca está vacía",
    subtituloVacio: String = "Puedes buscarlo en Open Library y añadirlo a tu biblioteca.",
    mostrarBotonAnyadir: Boolean = true,

    uiState: LibrosUiState,
    busqueda: String,
    autorSeleccionado: String,
    autores: List<String>,
    estaSincronizando: Boolean,
    hayConexion: Boolean,
    ultimaSincronizacion: Long?,

    onBusquedaChanged: (String) -> Unit,
    onAutorSelected: (String) -> Unit,
    onToggleFavorito: (Libro) -> Unit,
    onToggleLeido: (Libro) -> Unit,

    onSincronizar: (Boolean) -> Unit,
    onPerfilClick: () -> Unit = {},
    onExportarBackup: () -> Unit = {},
    onImportarBackup: () -> Unit = {},
    snackbarHostState: SnackbarHostState
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(tituloApp)
                        Text(
                            text = textoUltimaSincronizacion(ultimaSincronizacion),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    var menuAbierto by remember { mutableStateOf(false) }

                    IconButton(
                        onClick = { onSincronizar(true) },
                        enabled = !estaSincronizando
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                    }
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(Icons.Default.Backup, contentDescription = "Opciones de copia de seguridad")
                        }
                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Exportar biblioteca (JSON)") },
                                leadingIcon = { Icon(Icons.Default.Upload, contentDescription = null) },
                                onClick = {
                                    menuAbierto = false
                                    onExportarBackup()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Importar biblioteca (JSON)") },
                                leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                onClick = {
                                    menuAbierto = false
                                    onImportarBackup()
                                }
                            )
                        }
                    }
                    IconButton(onClick = onPerfilClick) { // no hace nada de momento
                        Icon(Icons.Default.AccountCircle, contentDescription = "Perfil")
                    }
                }
            )
        },
        floatingActionButton = {
            if (snackbarHostState.currentSnackbarData == null)
                AnimatedVisibility(snackbarHostState.currentSnackbarData == null) {
                    FloatingActionButton(onClick = onNavegaANuevoLibro) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir libro")
                    }
                }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            // ─── Avisdo de falta de conexión
            AnimatedVisibility(visible = !hayConexion) { BannerSinConexion() }

            // ─── Barra de búsqueda
            OutlinedTextField(
                value = busqueda,
                onValueChange = onBusquedaChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(placeholderBusqueda) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    AnimatedVisibility(visible = busqueda.isNotEmpty()) {
                        IconButton(onClick = { onBusquedaChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                singleLine = true
            )

            // ─── Chips de autores
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(autores) { autor ->
                    FilterChip(
                        selected = autor == autorSeleccionado,
                        onClick = { onAutorSelected(autor) },
                        label = { Text(autor) }
                    )
                }
            }

            // ─── Contenido
            PullToRefreshBox(
                isRefreshing = estaSincronizando,
                onRefresh = { onSincronizar(true) },
                modifier = Modifier.weight(1f)
            ) {
                when (val estado = uiState) {
                    is LibrosUiState.Cargando ->
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }

                    is LibrosUiState.Error ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(estado.mensaje)
                        }

                    is LibrosUiState.Exito -> {
                        val librosFiltrados = estado.libros.filter {
                            val coincideBusqueda =
                                busqueda.isBlank() || it.titulo.contains(
                                    busqueda,
                                    ignoreCase = true
                                )
                            val coincideAutor =
                                autorSeleccionado == "Todos" || it.autor == autorSeleccionado
                            coincideBusqueda && coincideAutor
                        }

                        if (librosFiltrados.isEmpty()) {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                item {
                                    EstadoVacio(
                                        busqueda = busqueda,
                                        iconoVacio = iconoVacio,
                                        tituloVacio = tituloVacio,
                                        subtituloVacio = subtituloVacio,
                                        mostrarBotonAnyadir = mostrarBotonAnyadir,
                                        onAnyadir = onNavegaANuevoLibro
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(librosFiltrados, key = { it.id }) { libro ->
                                    ItemLibro(
                                        libro = libro,
                                        onClickItem = { onNavegaADetalle(libro.id) },
                                        onToggleFavorito = { onToggleFavorito(libro) },
                                        onToggleLeido = { onToggleLeido(libro) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemLibro(
    libro: Libro,
    onClickItem: () -> Unit = {},
    onToggleFavorito: (String) -> Unit = {},
    onToggleLeido: (String) -> Unit = {}
) {
    Card(onClick = onClickItem, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text(libro.titulo, style = MaterialTheme.typography.titleSmall)
            if (Patterns.WEB_URL.matcher(libro.cover).matches())
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(libro.cover)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Portada de ${libro.titulo}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.width(200.dp)
                )
            else // Si no es una URL válida, se muestra una imagen por defecto
                AsyncImage(
                    model = R.drawable.nocover,
                    contentDescription = "Portada de ${libro.titulo}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.width(200.dp)
                )

            Text(
                text = listOfNotNull(libro.autor, libro.year?.toString()).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(0.5f),
                    onClick = { onToggleLeido(libro.id) }) {
                    Icon(
                        imageVector = if (libro.leido) Icons.Default.BookmarkAdded
                        else Icons.Default.BookmarkBorder,
                        contentDescription = if (libro.leido) "Quitar leído" else "Marcar como leído",
                        tint = if (libro.leido) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(0.5f),
                    onClick = { onToggleFavorito(libro.id) }) {
                    Icon(
                        imageVector = if (libro.esFavorito) Icons.Default.Favorite
                        else Icons.Default.FavoriteBorder,
                        contentDescription = if (libro.esFavorito) "Quitar favorito" else "Añadir favorito",
                        tint = if (libro.esFavorito) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerSinConexion() {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = "Sin conexión. Se muestran los datos guardados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
private fun EstadoVacio(
    busqueda: String,
    iconoVacio: ImageVector,
    tituloVacio: String,
    subtituloVacio: String,
    mostrarBotonAnyadir: Boolean,
    onAnyadir: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
    ) {
        Icon(
            imageVector = iconoVacio,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (busqueda.isBlank()) tituloVacio
            else "Ningún libro coincide con \"$busqueda\"",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtituloVacio,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (mostrarBotonAnyadir) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAnyadir) { Text("Añadir libro") }
        }
    }
}

private fun textoUltimaSincronizacion(instante: Long?): String =
    if (instante == null || instante == 0L) "Sin sincronizar"
    else "Actualizado ${DateUtils.getRelativeTimeSpanString(instante)}"