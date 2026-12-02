package edu.marhuendasamuel.appdummy.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName

data class LibroDto(
    @SerializedName("key")
    val key: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("author_name")
    val authorName: List<String>? = null,

    @SerializedName("first_publish_year")
    val firstPublishYear: Int? = null,

    @SerializedName("isbn")
    val isbn: List<String>? = null,

    @SerializedName("cover_id")
    val coverId: Int? = null
)