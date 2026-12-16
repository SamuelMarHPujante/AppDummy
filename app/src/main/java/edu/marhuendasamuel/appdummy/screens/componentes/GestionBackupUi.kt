package edu.marhuendasamuel.appdummy.screens.componentes

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import edu.marhuendasamuel.appdummy.data.repository.ResultadoImportacion

/**
 * Devuelve la lambda para lanzar el selector del sistema
 * y renderiza el AlertDialog de resumen al terminar.
 */
@Composable
fun rememberBackupLauncherYDialogo(
    resumenImportacion: ResultadoImportacion?,
    onImportarUri: (Uri) -> Unit,
    onCerrarResumen: () -> Unit
): () -> Unit {
    val launcherImportar = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportarUri(uri)
        }
    }

    if (resumenImportacion != null) {
        AlertDialog(
            onDismissRequest = onCerrarResumen,
            title = { Text("Importación completada") },
            text = {
                Text(
                    "${resumenImportacion.insertados} insertados · " +
                    "${resumenImportacion.actualizados} actualizados · " +
                    "${resumenImportacion.descartados} descartados"
                )
            },
            confirmButton = {
                TextButton(onClick = onCerrarResumen) {
                    Text("Aceptar")
                }
            }
        )
    }

    return { launcherImportar.launch(arrayOf("application/json")) }
}