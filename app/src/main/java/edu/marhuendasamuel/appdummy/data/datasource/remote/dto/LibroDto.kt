package edu.marhuendasamuel.appdummy.data.datasource.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LibroDto(
    val key: String?,
    val title: String?,
    @SerialName("author_name")          val authorName: List<String>? = emptyList(),
    @SerialName("first_publish_year")   val firstPublishYear: Int? = null,
    @SerialName("isbn")                 val isbn: List<String>? = emptyList(),
    @SerialName("cover_i")              val coverId: Int? = null
)