package com.equinoterapia.app.core

object Constants {
    // 1. MODO DESARROLLO
    // Usas el puerto 8082 porque es donde estás programando y probando cambios rápidos.
    const val BASE_URL_DEV = "http://192.168.0.8:8082/"


    //const val BASE_URL = "https://gabrielle-runtish-rowan.ngrok-free.dev"  //Porduccion
    // PRODUCCIÓN
    //const val BASE_URL_PROD = "https://gabrielle-runtish-rowan.ngrok-free.dev/"
    const val BASE_URL_PROD = "https://api.nzequinoterapia.site"

    // AQUÍ ELIGES CUÁL USAR ACTUALMENTE:
    const val BASE_URL = BASE_URL_DEV
}