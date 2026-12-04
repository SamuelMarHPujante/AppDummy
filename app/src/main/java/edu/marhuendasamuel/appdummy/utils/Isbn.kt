package edu.marhuendasamuel.appdummy.utils

object Isbn {
    fun normalizar(texto: String): String = texto.filter { it.isDigit() }
    fun esValido13(texto: String): Boolean {
        val digitos = normalizar(texto)
        if (digitos.length != 13) return false

        val suma = digitos.mapIndexed { indice, caracter ->
            (caracter - '0') * if (indice % 2 == 0) 1 else 3
        }.sum()

        return suma % 10 == 0
    }
}