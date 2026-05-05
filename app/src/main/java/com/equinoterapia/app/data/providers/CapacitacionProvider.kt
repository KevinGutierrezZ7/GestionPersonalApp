package com.equinoterapia.app.data.providers

import com.equinoterapia.app.domain.model.CapacitacionInfo
import javax.inject.Inject

class CapacitacionProvider @Inject constructor(){
    fun getCapacitaciones(): List<CapacitacionInfo> {
        return listOf(
            // Módulo 1: Fundamentos y Manejo del Caballo
            CapacitacionInfo("Introducción a los Equinos", "Comportamiento y psicología equina", android.R.drawable.ic_menu_gallery),
            CapacitacionInfo("Seguridad y Prevención", "Cuidados y precauciones con caballos", android.R.drawable.ic_menu_gallery),
            CapacitacionInfo("Manejo Técnico", "Nudos, ensillado y equipo", android.R.drawable.ic_menu_gallery),
            CapacitacionInfo("Entrenamiento", "Trabajo pie a tierra y montado", android.R.drawable.ic_menu_gallery),

            // Módulo 2: Higiene y Salud
            CapacitacionInfo("Mantenimiento", "Limpieza de áreas, caballerizas y caballos", android.R.drawable.ic_menu_gallery),
            CapacitacionInfo("Primeros Auxilios", "Observación de enfermedades y cómo actuar", android.R.drawable.ic_menu_gallery),

            // Módulo 3: Especialidad en Equinoterapia
            CapacitacionInfo("Fundamentos de Equinoterapia", "Protocolos y métodos aplicados", android.R.drawable.ic_menu_gallery),
            CapacitacionInfo("Metodología", "Aplicación y preparación de sesiones", android.R.drawable.ic_menu_gallery),
            CapacitacionInfo("Gestión Terapéutica", "Roles de participantes y consentimiento informado", android.R.drawable.ic_menu_gallery),

            // Módulo 4: Gestión de Instalaciones
            CapacitacionInfo("Administración", "Manejo integral de un centro equino", android.R.drawable.ic_menu_gallery)
        )
    }

}