package com.equinoterapia.app.data.providers

import com.equinoterapia.app.domain.model.PerfilOpcion
import javax.inject.Inject
import com.equinoterapia.app.R

class UsuarioProvider @Inject constructor() {
    fun getOpcionesPerfil(): List<PerfilOpcion> {
        return listOf(
            PerfilOpcion(
                titulo = "Datos Personales",
                subtitulo = "Nombres, Celular, Fecha de Nacimiento",
                icono = R.drawable.ic_perfil,
                navId = R.id.datosPersonalesFragment,
            ),
            PerfilOpcion(
                titulo = "Datos Académicos",
                subtitulo = "Universidad, Carrera",
                icono = R.drawable.ic_formacion,
                navId = R.id.datosAcademicosFragment
            ),
            PerfilOpcion(
                titulo = "Historial de Asistencia",
                subtitulo = null,
                icono = R.drawable.ic_asistencia,
                navId = R.id.historialAsistenciaFragment
            ),
            PerfilOpcion(
                titulo = "Cerrar sesión",
                subtitulo = null,
                icono = R.drawable.ic_logout,
                navId = 0
            )
        )
    }
}