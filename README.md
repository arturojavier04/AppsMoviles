# Explora2 — Sistema de Apoyo Didáctico Digital

**Caso institucional:** Escuela Escritora Marcela Paz (MPAZ PRO), segundo básico.

**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC.

**Entrega:** Evaluación Parcial 4.

## Integrantes

* Javier Cruz

* Kevis Gonzalez

## Descripción

Explora2 es un MVP educativo nativo para Android que apoya la creación, autorización y asignación de actividades pedagógicas, así como la participación de estudiantes de segundo básico. Utiliza datos ficticios y de demostración académica integrados con backend REST, persistencia local y consumo de API externa.

## Funcionalidades

| Perfil | Funciones | 
| ----- | ----- | 
| Docente | Crear, consultar, editar/actualizar y eliminar planificaciones según su estado; enviar solicitudes a UTP; asignar actividades autorizadas; revisar respuestas; configurar intentos, fechas y versión de la evaluación. | 
| UTP | Consultar solicitudes enviadas, revisar detalle y autorizar planificaciones pedagógicas. | 
| Alumno | Consultar actividades asignadas, entregar respuestas y rendir una evaluación con control de disponibilidad e intentos. | 
| Administrador | Gestionar acceso y credenciales de soporte, roles y vistas administrativas. | 

La aplicación incorpora navegación por perfiles y cuentas (inicio de sesión, registro, recuperación de contraseña y modificación de perfil/avatar), recursos nativos del dispositivo (síntesis de voz y vibración/multimedia), consumo visual de PokeAPI vía Retrofit y persistencia local de preferencias, intentos y último puntaje mediante DataStore. Las planificaciones y la configuración del examen se gestionan mediante el backend REST.

## Arquitectura y tecnologías

* Android: Kotlin, Jetpack Compose, Material 3, MVVM, StateFlow y corrutinas.

* Comunicación: Retrofit y Gson; Coil para imágenes.

* Backend: Java 21, Spring Boot, Spring Data JPA, Hibernate, MySQL/MariaDB mediante XAMPP.

* Pruebas: JUnit, Kotest (`FunSpec`), MockK, `kotlinx-coroutines-test` y JaCoCo.

* Control de versiones: Git y GitHub; planificación colaborativa: Trello.

```
Pantallas Compose -> ViewModel -> Repository -> Retrofit
                                              |-> Spring Boot -> MySQL/MariaDB
                                              |-> PokeAPI (HTTPS)
                               -> DataStore (persistencia local)

```

Paquetes principales bajo `app/src/main/java/com/example/explora2/`:

| Paquete | Responsabilidad | 
| ----- | ----- | 
| `ui/` | Pantallas, componentes y recursos de interfaz. | 
| `navigation/` | Rutas y navegación entre pantallas. | 
| `viewmodel/`, `viewModel/` | Estado y comportamiento de las vistas. | 
| `repository/` | Acceso a servicios remotos y persistencia local. | 
| `model/` | Estados de interfaz y modelos locales. | 
| `data/model/` | DTO y modelos de respuestas REST. | 
| `data/remote/` | Interfaces y clientes Retrofit. | 

## Repositorios

* [Aplicación Android](https://github.com/arturojavier04/AppsMoviles)

* [Backend Spring Boot](https://github.com/kevishowardgonzalez/Explora2-backend)

## API propia

Base desde el computador: `http://localhost:8089/`.

Base desde el emulador Android: `http://10.0.2.2:8089/`.

Swagger: `http://localhost:8089/swagger-ui/index.html`.

| Método | Endpoint | Operación | Respuesta esperada | 
| ----- | ----- | ----- | ----- | 
| GET | `/api/planificaciones` | Listar planificaciones | 200 | 
| GET | `/api/planificaciones/{id}` | Consultar una planificación | 200 | 
| POST | `/api/planificaciones` | Crear planificación | 201 | 
| PUT | `/api/planificaciones/{id}` | Actualizar planificación, autorización, asignación o respuesta | 200 | 
| DELETE | `/api/planificaciones/{id}` | Eliminar planificación | 204 | 
| GET | `/api/configuracion-examen` | Consultar configuración global | 200 | 
| PUT | `/api/configuracion-examen` | Crear o actualizar configuración global | 200 | 

Las operaciones POST y PUT utilizan JSON. Los PUT de planificación envían el objeto completo. La configuración contiene los campos `intentosPermitidos`, `fechaInicio`, `fechaFin` y `version`; las fechas se expresan como `dd/MM/yyyy`.

## API externa: PokeAPI

* Base: `https://pokeapi.co/api/v2/`.

* Endpoint: `GET /pokemon/{id}` (relativo a la base).

* Ejemplo: `https://pokeapi.co/api/v2/pokemon/25`.

* La aplicación consulta mediante Retrofit datos de Pokémon y muestra imágenes y nombres en su interfaz, sin modificar los registros pedagógicos del backend ni interferir con DataStore.

## Pasos para ejecutar (Windows)

### 1. Backend

Requisitos: JDK 21, XAMPP con MySQL/MariaDB activo en el puerto 3306, conexión a internet para descargar dependencias cuando corresponda.

```
git clone https://github.com/kevishowardgonzalez/Explora2-backend.git
cd Explora2-backend
java -version
.\gradlew.bat bootRun

```

La base `explora2_db` se crea si no existe y las tablas se actualizan mediante Hibernate según la configuración del servicio. Revisar `application.properties` y usar credenciales locales adecuadas; pueden suministrarse mediante las variables `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.

Mantener el backend ejecutándose y, en otra terminal, comprobar:

```
curl.exe -i http://localhost:8089/api/planificaciones
curl.exe -i http://localhost:8089/api/configuracion-examen

```

Ambas consultas deben devolver HTTP 200. Una colección vacía puede devolver `[]`.

### 2. Aplicación Android

Requisitos: Android Studio, JDK 17 para Gradle de Android, SDK 36 y emulador Android (API 24 o superior).

```
git clone https://github.com/arturojavier04/AppsMoviles.git
cd AppsMoviles
.\gradlew.bat :app:assembleDebug

```

Abrir el proyecto en Android Studio, sincronizar Gradle, iniciar un emulador o conectar dispositivo, y ejecutar la configuración `app`. Mantener XAMPP y Spring Boot activos. La dirección `10.0.2.2` corresponde al equipo anfitrión del emulador; para teléfono físico puede requerirse `adb reverse tcp:8089 tcp:8089` o IP local alcanzable en la red con `android:usesCleartextTraffic="true"`.

### 3. Generación e instalación del APK firmado

Configurar la firma en `build.gradle` (y opcionalmente un archivo local no versionado `keystore.properties` con `storeFile`, `storePassword`, `keyAlias` y `keyPassword`), o generar el APK desde Android Studio (`Build > Generate Signed App Bundle / APK > APK`, variante `release`).

```
.\gradlew.bat :app:assembleRelease

```

El APK release se genera en `app/build/outputs/apk/release/` (o en la ruta configurada del repositorio para la entrega). Para instalarlo en el emulador o dispositivo vía ADB:

```
$env:Path += ";$env:LOCALAPPDATA\Android\Sdk\platform-tools"
adb devices
adb install -r app\build\outputs\apk\release\app-release.apk
adb shell am start -n com.example.appmpazpro2/com.example.explora2.MainActivity

```

Nota: no publicar claves privadas ni contraseñas en un repositorio público; entregar o indicar su ubicación según las instrucciones del curso.

## Pruebas unitarias y cobertura

```
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:createDebugUnitTestCoverageReport
Start-Process app\build\reports\tests\testDebugUnitTest\index.html
Start-Process app\build\reports\coverage\test\debug\index.html

```

Se cubrieron validaciones de usuario y recuperación/perfil, flujos de gestión (crear, editar, actualizar, autorizar, asignar, entregar, eliminar y concurrencia), configuración de examen, repositorios, PokeAPI y persistencia DataStore.

* Pruebas ejecutadas: 89.

* Pruebas aprobadas: 89.

* Fallos: 0.

* Tasa de éxito: 100%.

* Cobertura de líneas combinada en `viewmodel`: 81,1% (699/862 líneas).

## Evidencias de entrega y entrega en AVA

Agregar las capturas reales en `evidencias/` antes del commit final:

* [APK firmado y archivo JKS](evidencias/apk-jks.png)

* [Verificación de firma](evidencias/firma-apk.png)

* [Resultados de pruebas unitarias](evidencias/pruebas-unitarias.png)

* [Planificación en Trello](evidencias/trello.png)

Recordar realizar la **entrega grupal** y el **formulario/activación individual** en AVA dentro del plazo, sin realizar commits en GitHub después de la fecha límite.

## Alcance y limitaciones

MVP académico para ejecución local con datos ficticios y backend Spring Boot en entorno de desarrollo. La conexión HTTP sin cifrar está prevista para pruebas locales/emulador; un despliegue productivo requiere HTTPS y controles de seguridad adicionales.
