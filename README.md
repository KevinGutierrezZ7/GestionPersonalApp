# App Centro Equinoterapia (Android Native) 

Aplicación móvil nativa diseñada para la gestión integral de pacientes, personal y sesiones de equinoterapia. La app consume de forma segura la API desarrollada en Spring Boot.

## Tecnologías Core
*   **Kotlin 2.2.0** con enfoque en programación reactiva.
*   **Dagger Hilt:** Inyección de dependencias para un código desacoplado y testeable.
*   **Jetpack Navigation:** Gestión centralizada de flujos de navegación y paso de argumentos.
*   **View Binding:** Interacción segura con los componentes de la interfaz.
*   **Room Database:** Almacenamiento local para persistencia de datos.

## Características Principales
*   **Control de Acceso por Roles (RBAC):** Interfaz dinámica que adapta menús y permisos en tiempo real según el perfil del usuario (ADMIN/USER).
*   **Gestión de Flujos:** Navegación personalizada que dirige a los administradores a paneles de control (Dashboards) y a usuarios a sus perfiles personales.
*   **Componentes Custom:** Implementación de Toolbar dinámica y navegación inferior personalizada.
*   **Consumo de API:** Integración con backend mediante Retrofit/OkHttp (o la librería que uses).

## Instalación
1. Clona este repositorio.
2. Abre el proyecto en **Android Studio (Ladybug o superior)**.
3. Asegúrate de que el Backend esté corriendo (vía Docker o local).
4. Configura la IP de tu servidor en la clase de constantes de red.
5. Sincroniza Gradle y ejecuta la app en un emulador o dispositivo físico.

##  Detalles Técnicos de Implementación

### Comunicación con el Backend
La aplicación consume una API REST propia mediante **Retrofit**. Se implementó un sistema dinámico de URLs para alternar entre ambientes:
*   **Desarrollo:** Acceso vía IP local (`192.168.0.8`).
*   **Producción:** Acceso vía dominio seguro con **Cloudflare Tunnels**.

### Manejo de Estado y Datos
*   **LiveData:** Se utiliza para observar cambios en el estado de la aplicación (ej. cargando, éxito o error en peticiones).
*   **View Binding:** Implementado en todos los Fragments (`GestionFragment`) para evitar el uso de `findViewById` y reducir errores en tiempo de ejecución.
*   **Seguridad en Peticiones:** Uso de `@PATCH` para actualizaciones parciales de recursos (como el estado o rol de un usuario), siguiendo las mejores prácticas de diseño de APIs.

### Gestión de Inyección (Hilt)
El proyecto utiliza un `NetworkModule` que centraliza la creación de servicios, garantizando que solo exista una instancia de Retrofit y los clientes de API en toda la aplicación (Patrón Singleton).