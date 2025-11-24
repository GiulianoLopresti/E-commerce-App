# Looprex E-commerce App

## Descripción del Proyecto

**Looprex** es una aplicación de comercio electrónico completa para Android desarrollada como proyecto académico. El sistema implementa una arquitectura moderna de microservicios, con un frontend móvil construido en Kotlin con Jetpack Compose y un backend distribuido desarrollado en Java con Spring Boot.

La aplicación permite a los usuarios explorar productos, gestionar un carrito de compras, realizar pedidos y administrar su perfil. Incluye un panel de administración completo para gestionar productos, categorías, usuarios, ubicaciones y órdenes de compra.

---

## Estudiante

* **Giuliano Lopresti**

---

## Arquitectura del Sistema

### Frontend - Aplicación Android
* **Lenguaje:** Kotlin
* **Framework UI:** Jetpack Compose con Material Design 3
* **Arquitectura:** MVVM (Model-View-ViewModel)
* **Comunicación HTTP:** Retrofit 2 + OkHttp3
* **Gestión de Estado:** Kotlin Coroutines + StateFlow/SharedFlow

### Backend - Microservicios Spring Boot
* **Lenguaje:** Java 21
* **Framework:** Spring Boot 3.5.7
* **Persistencia:** Spring Data JPA + Hibernate
* **Base de Datos:** MySQL 8.4.3 (Laragon)
* **Seguridad:** Spring Security + BCrypt

### Microservicios Implementados

| Microservicio | Puerto | Responsabilidades |
|---------------|--------|-------------------|
| **MS1: Users** | 8081 | Autenticación, gestión de usuarios, roles y perfiles |
| **MS2: Geography** | 8082 | Gestión de regiones, comunas y direcciones |
| **MS3: Products** | 8083 | Catálogo de productos, categorías y stock |
| **MS4: Shopping** | 8084 | Procesamiento de órdenes, detalles y estados |

---

## Funcionalidades Implementadas

### Para Clientes:

#### Autenticación y Perfil
* Registro e inicio de sesión con validaciones
* Gestión completa de perfil (datos personales, foto, contraseña, email)
* Sistema de roles (ADMIN/USER)
* Persistencia de sesión con DataStore

#### Catálogo de Productos
* Visualización en cuadrícula responsiva
* Búsqueda en tiempo real
* Filtrado por categoría
* Vista detallada con stock disponible
* Formato de precios en pesos chilenos

#### Carrito de Compras
* Agregar/modificar/eliminar productos
* Validación de stock en tiempo real
* Badge animado con cantidad
* Cálculo automático de subtotales

#### Proceso de Compra
* Revisión de datos de facturación y dirección
* Selección de método de pago (Tarjeta/Transferencia)
* Cálculo automático de IVA y envío
* Generación de número de orden único
* Actualización automática de stock
* Confirmación y detalle post-compra

#### Gestión de Direcciones
* Crear y editar dirección de envío
* Selección jerárquica de región y comuna
* Opción de usar ubicación GPS actual

#### Historial de Pedidos
* Visualización de todas las órdenes
* Detalles completos por orden
* Estados actualizados (Pendiente, En envío, Completado, Cancelado)

### Para Administradores:

#### Panel de Administración Completo
* **Productos:** CRUD completo con stock y categorías
* **Categorías:** Crear, editar y eliminar categorías
* **Usuarios:** Vista de usuarios y detalles completos
* **Ubicaciones:** CRUD de regiones y comunas
* **Pedidos:** Visualización y actualización de estados
* **Actualizaciones en tiempo real** mediante EventBus

---

## Tecnologías y Dependencias

### Frontend Android

#### Core
* **Lenguaje:** Kotlin
* **JDK Target:** 17
* **Min SDK:** 24 (Android 7.0)
* **Target SDK:** 36
* **Compile SDK:** 36

#### UI y Navegación
* Jetpack Compose (Material3, UI, Activity)
* Material Icons Extended
* Navigation Compose 2.9.5
* Window Size Class para responsive design

#### Arquitectura y Estado
* Lifecycle ViewModel Compose 2.9.4
* Lifecycle Runtime Compose 2.9.4
* Kotlin Coroutines 1.10.2
* DataStore Preferences 1.1.1

#### Networking
* Retrofit 2.11.0
* Gson Converter 2.11.0
* OkHttp3 Logging Interceptor 4.12.0

#### Persistencia y Utilidades
* Room 2.6.1 (en migración a microservicios)
* Coil Compose 2.7.0 (carga de imágenes)
* Play Services Location 21.3.0
* Core Splashscreen 1.0.1

#### Testing
* JUnit 4.13.2
* MockK 1.13.12
* Kotlinx Coroutines Test 1.10.2
* Compose UI Test JUnit4
* Robolectric 4.14.1
* **Cobertura:** 257 unit tests en 26 archivos (>80%)

### Backend Spring Boot

#### Core
* Java 21 (LTS)
* Spring Boot 3.5.7
* Spring Web
* Spring Data JPA
* Hibernate ORM

#### Base de Datos
* MySQL Connector 8.0
* MySQL 8.4.3 (gestionado con Laragon)

#### Seguridad y Validación
* Spring Security
* BCrypt para hash de contraseñas
* JWT (en implementación)
* Jakarta Validation

#### Utilidades
* Lombok (reducción de boilerplate)
* Swagger/OpenAPI (documentación de APIs)

---

## Configuración y Ejecución

### Requisitos Previos
* Java Development Kit (JDK) 21 o superior
* Android Studio (última versión estable)
* Visual Studio Code con extensiones de Java
* Laragon (incluye MySQL 8.4.3)
* Git

### Backend - Microservicios

#### 1. Clonar Repositorio
```bash
git clone https://github.com/GiulianoLopresti/Backend_E-commerce.git
cd Backend_E-commerce
```

#### 2. Configurar Bases de Datos
1. Iniciar Laragon y MySQL
2. Crear las siguientes bases de datos en phpMyAdmin:
   - `db_users` (MS1)
   - `db_geography` (MS2)
   - `db_products` (MS3)
   - `db_shopping` (MS4)

#### 3. Configurar application.properties
En cada microservicio, configurar:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/[nombre_db]
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

#### 4. Configurar Puertos en VS Code
Configurar túneles públicos para los siguientes puertos:
- **8081:** MS1 (Users)
- **8082:** MS2 (Geography)
- **8083:** MS3 (Products)
- **8084:** MS4 (Shopping)

Obtendrás URLs similares a: `https://[id]-8081.brs.devtunnels.ms/`

#### 5. Ejecutar Microservicios
Ejecutar cada microservicio desde VS Code y verificar que inicien correctamente.

### Frontend - Android

#### 1. Clonar Repositorio
```bash
git clone https://github.com/GiulianoLopresti/E-commerce-App.git
cd E-commerce-App/Looprex
```

#### 2. Abrir en Android Studio
1. Abrir Android Studio
2. Seleccionar 'Open an Existing Project'
3. Navegar a la carpeta Looprex
4. Sincronizar Gradle

#### 3. Configurar URLs de Microservicios
Editar `app/src/main/java/com/example/looprex/data/remote/RemoteModule.kt`:

```kotlin
private const val BASE_URL_USERS = "https://tu-url-8081/"
private const val BASE_URL_GEOGRAPHY = "https://tu-url-8082/api/"
private const val BASE_URL_PRODUCTS = "https://tu-url-8083/api/"
private const val BASE_URL_SHOPPING = "https://tu-url-8084/api/"
```

**Nota:** MS2, MS3 y MS4 incluyen `/api/` en la URL base.

#### 4. Ejecutar Aplicación
1. Conectar dispositivo Android o iniciar emulador
2. Verificar que los microservicios estén en ejecución
3. Hacer clic en 'Run' o presionar Shift+F10

---

## Credenciales de Prueba

### Administrador
* **Email:** `admin@looprex.cl`
* **Contraseña:** `Admin123!`

### Usuarios Cliente
* **Usuario 1:** `user1@gmail.com` / `User123!`
* **Usuario 2:** `user2@gmail.com` / `User123!`

---

## Estructura del Proyecto

### Frontend Android
```
Looprex/
├── app/src/main/java/com/example/looprex/
│   ├── data/
│   │   ├── remote/          # APIs, DTOs, Retrofit
│   │   ├── repository/      # Repositorios por dominio
│   │   └── local/           # Room (en migración)
│   ├── ui/
│   │   ├── screens/         # Pantallas de la app
│   │   ├── components/      # Componentes reutilizables
│   │   └── viewmodel/       # ViewModels por feature
│   ├── navigation/          # Sistema de navegación
│   ├── storage/             # SessionManager (DataStore)
│   └── validators/          # Validaciones de formularios
└── app/src/test/            # 257 unit tests (>80% cobertura)
```

### Backend Microservicios
```
[microservicio]/
├── controller/              # Endpoints REST
├── service/                 # Lógica de negocio
├── repository/              # Acceso a datos (JPA)
├── entity/                  # Entidades JPA
└── dto/                     # Data Transfer Objects
```

---

## Decisiones Técnicas Clave

### 1. Arquitectura de Microservicios
* Escalabilidad independiente por servicio
* Despliegue sin afectar otros servicios
* Separación clara por dominio de negocio

### 2. Base de Datos por Servicio
* Desacoplamiento completo
* Optimización específica por dominio
* Facilita escalado independiente

### 3. MVVM en Android
* Separación UI y lógica de negocio
* Sobrevive cambios de configuración
* Facilita testing unitario

### 4. Repository Pattern
* Abstracción de fuentes de datos
* Facilita migración Room → APIs
* Simplifica testing con fakes

### 5. DTOs Equivalentes
* Previene errores de mapeo
* Facilita debugging
* Mantiene consistencia de datos

---

## Testing

### Frontend
* **Unit Tests:** 257 tests en 26 archivos
* **Cobertura:** >80%
* **Framework:** JUnit 4, MockK, Robolectric
* **Fake APIs:** FakeUsersApi, FakeGeographyApi, FakeProductsApi, FakeShoppingApi
* **UI Tests:** Compose Testing con backends mockeados

### Backend
* **Unit Tests:** JUnit 5
* **Integration Tests:** Spring Boot Test
* **Mock MVC:** Testing de controllers
* **Patrón establecido en MS1** para replicar en otros microservicios

---

## Validaciones Implementadas

### Formularios
* Validación de RUT chileno con dígito verificador
* Email con formato válido
* Contraseñas con requisitos de seguridad (mayúsculas, números, caracteres especiales)
* Teléfono con formato chileno
* Campos obligatorios en direcciones

### Negocio
* Validación de stock antes de agregar al carrito
* Prevención de stock negativo
* Validación de datos de usuario únicos (email, RUT)
* Control de estados válidos en órdenes

---

## Permisos Requeridos

* **Internet:** Comunicación con microservicios
* **Ubicación (ACCESS_FINE_LOCATION):** Función "Usar mi ubicación actual"
* **Cámara:** Actualización de foto de perfil

---

## Trabajo Futuro

### Backend
* Implementación completa de JWT
* Service Discovery (Eureka)
* API Gateway (Spring Cloud Gateway)
* Circuit Breaker para resiliencia
* Distributed Tracing (Zipkin)
* Cache distribuido (Redis)

### Frontend
* Migración completa de Room a APIs
* Cache local para offline-first
* Push notifications
* Pasarela de pago real
* Sistema de reseñas y calificaciones
* Wishlist de productos

### Infraestructura
* Containerización con Docker
* Orquestación con Kubernetes
* CI/CD pipeline
* Monitoreo (Prometheus/Grafana)
* Logging centralizado (ELK Stack)

---

## Repositorios

* **Frontend:** [E-commerce-App](https://github.com/GiulianoLopresti/E-commerce-App)
* **Backend:** [Backend_E-commerce](https://github.com/GiulianoLopresti/Backend_E-commerce)

---

## Documentación Adicional

* **Manual de Configuración:** Guía detallada paso a paso para instalar y configurar el sistema completo
* **Documentación Técnica:** Análisis profundo de arquitectura, tecnologías y decisiones de diseño

---

## Contacto

**Giuliano Lopresti**
* GitHub: [@GiulianoLopresti](https://github.com/GiulianoLopresti)

---

## Licencia

Proyecto académico - Todos los derechos reservados
