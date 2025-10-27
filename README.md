# Looprex E-commerce App

## Descripción del Proyecto

**Looprex** es una aplicación de comercio electrónico para Android desarrollada como proyecto académico. La aplicación permite a los usuarios explorar productos, gestionar un carrito de compras, realizar pedidos y administrar su perfil. También incluye un panel de administración para gestionar productos, categorías, usuarios y ubicaciones. La interfaz de usuario está construida con **Jetpack Compose** y utiliza **Room** como base de datos local para persistencia de datos.

---

## Estudiante

* **Giuliano Lopresti**

---

## Funcionalidades Implementadas

### Funcionalidades para Clientes:

* **Autenticación:** Registro e inicio de sesión de usuarios.
* **Catálogo de Productos:**
    * Visualización de productos en una cuadrícula.
    * Búsqueda de productos.
    * Filtrado de productos por categoría.
    * Vista detallada de cada producto.
* **Carrito de Compras:**
    * Añadir productos al carrito.
    * Modificar la cantidad de productos en el carrito.
    * Eliminar productos del carrito.
    * Visualización del resumen del carrito antes del checkout.
* **Proceso de Compra (Checkout):**
    * Revisión de datos de facturación (personales y dirección).
    * Selección de método de pago.
    * Confirmación y realización del pedido.
    * Visualización del detalle de la orden post-compra.
* **Gestión de Perfil:**
    * Visualización y edición de datos personales (RUT, nombre, apellido, teléfono).
    * Gestión de dirección de envío (incluye selección de región y comuna, y opción de usar ubicación actual).
    * Actualización de foto de perfil (usando la cámara).
    * Cambio de contraseña y correo electrónico.
    * Cierre de sesión.
* **Mis Pedidos:** Visualización del historial de compras del usuario con sus detalles y estado.

### Funcionalidades para Administradores:

* **Panel de Administración:** Interfaz con pestañas para gestionar diferentes aspectos de la aplicación.
* **Gestión de Productos:** Crear, ver, editar y eliminar productos (nombre, descripción, precio, stock, categoría).
* **Gestión de Categorías:** Crear, ver, editar y eliminar categorías de productos.
* **Gestión de Usuarios:** Ver lista de usuarios registrados y detalles individuales (datos personales, dirección, historial de pedidos).
* **Gestión de Ubicaciones:** Crear, ver, editar y eliminar regiones y comunas.
* **Gestión de Pedidos:** Visualizar todas las órdenes y actualizar su estado (Pendiente, En envío, Completado, Cancelado).

---

## Tecnologías y Dependencias Utilizadas

* **Lenguaje:** Kotlin
* **UI (Jetpack Compose):**
    * `androidx.compose.material3`
    * `androidx.compose.ui`
    * `androidx.activity:activity-compose`
    * `androidx.compose.material:material-icons-extended`
    * `androidx.compose.material3:material3-window-size-class`
* **Navegación:**
    * `androidx.navigation:navigation-compose:2.9.5`
* **Gestión de Estado y Ciclo de Vida:**
    * `androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4`
    * `androidx.lifecycle:lifecycle-runtime-compose:2.9.4`
* **Base de Datos Local (Room):**
    * `androidx.room:room-runtime:2.6.1`
    * `androidx.room:room-ktx:2.6.1`
    * Procesador de anotaciones: `ksp("androidx.room:room-compiler:2.6.1")`
* **Asincronía:**
    * `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2`
* **Gestión de Sesión (DataStore):**
    * `androidx.datastore:datastore-preferences:1.1.1`
* **Carga de Imágenes:**
    * `io.coil-kt:coil-compose:2.7.0`
* **Servicios de Ubicación:**
    * `com.google.android.gms:play-services-location:21.3.0`
* **Splash Screen:**
    * `androidx.core:core-splashscreen:1.0.1`

---

## Pasos para Ejecutar el Proyecto

1.  **Clonar el Repositorio:**
    ```bash
    git clone <URL_DEL_REPOSITORIO>
    cd e-commerce-app/Looprex
    ```
2.  **Abrir en Android Studio:** Abre el proyecto `Looprex` con Android Studio.
3.  **Configurar SDK:** Asegúrate de tener instalado el SDK de Android necesario (minSdk 24, targetSdk 36, compileSdk 36). Android Studio generalmente te guiará si falta algo.
4.  **Sincronizar Gradle:** Espera a que Android Studio sincronice y descargue las dependencias de Gradle.
5.  **Ejecutar:** Selecciona un emulador o conecta un dispositivo físico y ejecuta la aplicación desde Android Studio (Run > Run 'app').

---

## Información Adicional Importante

* **Base de Datos Local:** La aplicación utiliza una base de datos Room que se crea localmente en el dispositivo.
* **Datos Iniciales (Seed):** Al crear la base de datos por primera vez, se insertan datos iniciales (roles, estados, regiones, comunas, un usuario admin, usuarios de ejemplo, categorías y productos) para facilitar las pruebas.
    * **Usuario Admin:** `admin@looprex.cl` / `Admin123!`.
    * **Usuarios Cliente:** `user1@gmail.com` / `User123!` y `user2@gmail.com` / `User123!`.
* **Validaciones:** Se incluyen validaciones para los campos de entrada en formularios como registro, datos personales, dirección, etc..
* **Permisos:** La funcionalidad de "Usar mi ubicación actual" requiere permisos de ubicación. La aplicación solicitará estos permisos si es necesario. La funcionalidad de cambio de foto de perfil usa la cámara y el almacenamiento temporal.