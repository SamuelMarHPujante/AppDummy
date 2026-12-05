package edu.marhuendasamuel.appdummy.data.repository

data class ResultadoSincronizacion (
    val actualizados: Int = 0,
    val sinCambios: Int = 0,
    val error: String? = null
) {
    val comprobados: Int get() = actualizados + sinCambios
    val haFallado: Boolean get() = error != null
}