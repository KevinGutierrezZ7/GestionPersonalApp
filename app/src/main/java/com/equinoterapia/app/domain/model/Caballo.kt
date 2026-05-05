package com.equinoterapia.app.domain.model

import com.google.gson.annotations.SerializedName

data class Caballo (
    val id: Int? = null,
    val nombre: String,
    val edad: Int,
    val sexo: String,
    val historia: String,
    val imagenUrl: String?=null
)