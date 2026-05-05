package com.equinoterapia.app.domain.model

import androidx.annotation.DrawableRes

data class PerfilOpcion (
    val titulo: String,
    val subtitulo: String? = null,
    @DrawableRes val icono: Int,
    val navId: Int
)

