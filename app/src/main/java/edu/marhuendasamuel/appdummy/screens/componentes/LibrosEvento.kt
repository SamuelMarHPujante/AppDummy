package edu.marhuendasamuel.appdummy.screens.componentes

import android.net.Uri

sealed class LibrosEvento {
    data class MostrarSnackbar(val mensaje: String) : LibrosEvento()
    data class NavegarADetalle(val id: String) : LibrosEvento()
    data class CompartirBackup(val uri: Uri) : LibrosEvento()
}