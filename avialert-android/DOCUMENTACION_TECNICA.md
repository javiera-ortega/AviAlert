# AviAlert: Documentación técnica

## 1. Arquitectura general

```
┌──────────────────────── App Android (MVVM) ─────────────────────────┐
│  Screen (Compose, Material 3)                                       │
│     │ eventos ↓            ↑ StateFlow<UiState>                     │
│  ViewModel  (validación + estado)                                   │
│     │                                                               │
│  Repository (interfaz en domain, implementación en data)           │
│     ├── Retrofit ──► ms-galpones :8081 ──┐                           │
│     ├── Retrofit ──► ms-alertas  :8082 ◄─┤ (RestClient entre MS)     │
│     ├── Retrofit ──► Open-Meteo (API externa)                       │
│     └── Room (cache local) + SharedPreferences (sesión)             │
└─────────────────────────────────────────────────────────────────────┘
              ms-galpones ──► Supabase (PostgreSQL) ◄── ms-alertas
                 tablas: galpones, mediciones          tabla: alertas
```

### ¿Por qué MVVM?
- La **Screen** solo dibuja el estado y envía eventos; no tiene lógica.
- El **ViewModel** sobrevive a la rotación de pantalla, valida los datos (con `Validadores`, funciones puras) y expone un único `StateFlow<UiState>`: **gestión de estado** unidireccional.
- El **Repository** oculta de dónde vienen los datos (microservicio, Room o API externa). Por eso el ViewModel se puede probar reemplazando el repositorio por un mock.
- **Hilt** inyecta las dependencias (módulos `DatabaseModule`, `NetworkModule`, `RepositoryModule`).

### Paquetes de la app (`com.avialert`)
| Paquete | Contenido |
|---|---|
| `presentation/` | Pantallas Compose + ViewModels (`auth`, `galpones`, `alertas`), componentes y navegación |
| `domain/model` | Modelos puros: `Galpon`, `Medicion`, `Alerta`, `Usuario`, `Clima`, reglas `EstadoGalpon`, `DescripcionClima` |
| `domain/repository` | Interfaces `GalponRepository`, `AuthRepository`, `ClimaRepository` |
| `domain/validation` | `Validadores` (reglas de formularios) |
| `data/local` | Room: entidades, DAOs, `AppDatabase`; `SessionManager` |
| `data/remote/api` | Interfaces Retrofit: `GalponesApi`, `AlertasApi` (propios) y `OpenMeteoApi` (externa) |
| `data/remote/dto` | Clases que representan el JSON |
| `data/remote/mapper` | Conversión DTO ↔ entidad ↔ dominio |
| `data/repository` | Implementaciones de los repositorios |
| `device/` | Recursos nativos: cámara y ubicación |
| `di/` | Módulos Hilt |

### Paquetes de cada microservicio (`com.avialert.galpones` / `com.avialert.alertas`)
| Paquete | Responsabilidad |
|---|---|
| `controller` | `@RestController`: recibe HTTP, valida con `@Valid` y delega |
| `service` | Lógica de negocio (`@Service`, `@Transactional`) |
| `repository` | `JpaRepository`: Spring Data genera el SQL |
| `model` | Entidades `@Entity` → tablas en Supabase |
| `dto` | `record` con el cuerpo de las peticiones y sus validaciones |
| `exception` | `@RestControllerAdvice`: 404, 400 y 409 en JSON |
| `client` (ms-galpones) | `AlertasClient`: llamada HTTP a ms-alertas |
| `config` (ms-galpones) | `DataSeeder`: datos de ejemplo |

## 2. Microservicios

Ambos se generaron con **https://start.spring.io** con estas opciones:

| Opción | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 4.2.0 |
| Group / Artifact | `com.avialert` / `ms-galpones` (o `ms-alertas`) |
| Java | 17 |
| Dependencies | Spring Web, Spring Data JPA, Validation, PostgreSQL Driver, H2 Database |
| Packaging | Jar |

> start.spring.io **no crea la base de datos**: genera el esqueleto del proyecto. La conexión se configura en `application.properties` y las tablas las crea Hibernate a partir de las clases `@Entity` (`spring.jpa.hibernate.ddl-auto=update`).

### ms-galpones (8081)
- **Entidades:** `Galpon` (id, nombre, granja, temperatura, humedad, estado, fotoUri, latitud, longitud, ultimaActualizacion) y `Medicion` (id, galponId, temperatura, humedad, fechaHora).
- **Regla de negocio:** `EstadoGalpon.desdeTemperatura()`: < 28 °C Normal, ≥ 28 Advertencia, ≥ 32 Crítico.
- **Registrar medición** (`POST /api/galpones/{id}/mediciones`): guarda la medición, actualiza temperatura/humedad/estado del galpón y, si no es Normal, llama a `POST /api/alertas` de ms-alertas.
- **Eliminar** borra también las mediciones y pide a ms-alertas borrar las alertas del galpón.
- Si ms-alertas está caído, la medición **igual se guarda**: el error queda en el log (tolerancia a fallos).

### ms-alertas (8082)
- **Entidad:** `Alerta` (id, galponId, galponNombre, severidad, mensaje, fechaHora, atendida, observacion).
- **Atender** (`PUT /api/alertas/{id}/atender`): exige una observación de 10 a 200 caracteres; responde **409** si la alerta ya estaba atendida.

### ms-usuarios (8083)
Autenticación, usuarios, roles y permisos. Tablas `roles` y `usuarios` en Supabase.
- **Contraseñas** con BCrypt (`spring-security-crypto`), nunca en claro.
- **Token de sesión**: 24 bytes aleatorios (`SecureRandom`) generados en cada login; la app lo envía en `Authorization: Bearer ...` mediante un interceptor de OkHttp (`NetworkModule`).
- **Autorización**: `AuthService.exigirPermiso(token, Permiso.GESTIONAR_USUARIOS)` en cada endpoint de administración → 401 sin token, 403 sin permiso.
- **Recuperación**: código de 6 dígitos guardado como hash, vence a los 15 min y admite 5 intentos. Con `avialert.recuperacion.modo-demo=true` el código se devuelve en la respuesta (no hay servidor de correo).
- **Reglas**: el registro público crea Operarios; el admin no puede desactivarse, eliminarse ni quitarse su rol; los 4 roles base no se eliminan; un rol con usuarios asignados no se elimina (409).
- **Excepciones**: clase abstracta `ApiException` con subclases que definen su propio código HTTP (polimorfismo).

### Persistencia en Supabase
Supabase entrega un PostgreSQL administrado. Proyecto **AviAlert** (ref `mlilyhfbkbprzastyxhv`, región `sa-east-1`) con las tablas `galpones`, `mediciones` y `alertas` (script en `avialert-backend/supabase/schema.sql`).

- Los microservicios se conectan por **JDBC** a través del **Session pooler** de Supabase (IPv4, puerto 5432).
- `application.properties` importa el archivo `.env` (`spring.config.import=optional:file:.env[.properties]`), que trae `DB_URL`, `DB_USER` y `DB_PASSWORD`. El `.env` no se sube a GitHub; se sube `.env.example`.
- **RLS** está activado sin políticas: la API REST pública de Supabase (anon key) no puede leer ni escribir. Los microservicios entran como `postgres`, así que la única puerta a los datos es nuestro backend.
- `ddl-auto=update`: si agregas un campo a una `@Entity`, Hibernate agrega la columna en Supabase al reiniciar.
- En **Table Editor** se ven los cambios cuando se inserta, edita o elimina desde la app.

Para trabajar sin internet existe el perfil `h2` (base en memoria): `-Dspring.profiles.active=h2`.

### Ejemplos para Postman
```http
POST http://localhost:8081/api/galpones
Content-Type: application/json

{ "nombre": "Galpón 4", "granja": "Los Aromos", "temperatura": 30.5, "humedad": 70, "latitud": -33.69, "longitud": -71.21 }
```
```http
POST http://localhost:8081/api/galpones/1/mediciones
Content-Type: application/json

{ "temperatura": 33.2, "humedad": 72 }
```
```http
PUT http://localhost:8082/api/alertas/1/atender
Content-Type: application/json

{ "observacion": "Se activaron los nebulizadores del galpón" }
```

## 3. Consumo de API externa vs. microservicio propio

| | Microservicios propios | API externa (Open-Meteo) |
|---|---|---|
| Quién la controla | Nosotros (código, BD, endpoints) | Un tercero |
| Operaciones | CRUD completo (GET/POST/PUT/DELETE) | Solo lectura (GET) |
| Datos | Se guardan en Supabase y en la cache Room | No se guardan; se muestran en una tarjeta aparte |
| Interfaz Retrofit | `GalponesApi`, `AlertasApi` | `OpenMeteoApi` |
| Repositorio | `GalponRepositoryImpl` | `ClimaRepositoryImpl` |
| Si falla | Se muestran los datos guardados + aviso | Solo la tarjeta de clima muestra "Reintentar" |

**RetrofitService:** en `di/NetworkModule.kt` se crea un `OkHttpClient` compartido (timeouts + `HttpLoggingInterceptor`, cuyas peticiones se ven en Logcat filtrando por `okhttp`) y un `Retrofit` por cada URL base con `GsonConverterFactory`. Las URLs vienen de `BuildConfig` (definidas en `app/build.gradle.kts`). Las funciones de las interfaces son `suspend`, así que se llaman desde corrutinas del ViewModel sin bloquear la UI.

## 4. Flujo de datos (ejemplo: registrar medición)
1. `GalponDetailScreen`: el usuario escribe temperatura/humedad → `viewModel.registrarMedicion()`.
2. `GalponDetailViewModel` valida con `Validadores`. Si hay error, lo muestra en el campo y no envía nada.
3. `GalponRepositoryImpl.registrarMedicion()` → `POST /api/galpones/{id}/mediciones` (Retrofit).
4. `ms-galpones` guarda en Supabase, recalcula el estado y, si es Advertencia/Crítico, llama a `ms-alertas`.
5. El repositorio vuelve a pedir el galpón, sus mediciones y las alertas, y actualiza **Room**.
6. Room emite por `Flow` → el ViewModel actualiza su `StateFlow` → la pantalla se redibuja con el nuevo estado y aparece la alerta en la pestaña Alertas.

## 5. Almacenamiento local
- **Room** (`avialert_p2.db`, versión 3): cache de `galpones`, `mediciones`, `alertas`, `usuarios` y `roles` (panel de administración). Ya no guarda contraseñas: la autenticación la hace ms-usuarios.
- **SharedPreferences** (`SessionManager`): token de sesión y datos del usuario con su rol y permisos (sin contraseña). En otro archivo, la ruta de la foto de perfil (no se borra al cerrar sesión).
- **Archivos privados** (`filesDir/fotos`): fotos de galpones y de perfil (cámara o copia desde la galería).
- Las escrituras de galpones/alertas van **primero al microservicio**; Room solo se actualiza si el servidor respondió bien.

## 6. Pruebas unitarias
Herramientas: **JUnit 4**, **MockK** (mocks en Kotlin), **kotlinx-coroutines-test** (`runTest`, `MainDispatcherRule`) y **Jacoco** (cobertura). En los microservicios: **JUnit 5 + Mockito** (incluidos en los starters de test que agrega start.spring.io).

| Archivo de prueba | Qué lógica prueba | Qué se mockea |
|---|---|---|
| `ValidadoresTest`, `ValidadoresExtraTest` | Todas las reglas de los formularios | Nada (funciones puras) |
| `EstadoGalponTest`, `DescripcionClimaTest` | Umbrales 28/32 °C, permisos por rol, códigos de clima | Nada |
| `RemoteMappersTest` | Conversión JSON → entidad → dominio | Nada |
| `GalponRepositoryImplTest` | CRUD contra el microservicio y sincronización de la cache | `GalponesApi`, `AlertasApi`, DAOs de Room |
| `ClimaRepositoryImplTest` | Consumo de Open-Meteo y manejo de errores | `OpenMeteoApi` |
| `AuthRepositoryImplTest` | Hash de contraseña, login correcto/incorrecto, sesión | `UsuarioDao`, `SessionManager` |
| `LoginViewModelTest`, `RegistroViewModelTest` | Validación y estados de los formularios | `AuthRepository` |
| `GalponesListViewModelTest` | Sincronización, conteo de estados, modo sin conexión | `GalponRepository`, `AuthRepository` |
| `GalponDetailViewModelTest` | Medición, alertas, clima externo, eliminación | `GalponRepository`, `ClimaRepository`, `AuthRepository` |
| `GalponFormViewModelTest` | Crear/editar, ubicación, permisos | `GalponRepository`, `UbicacionProvider` |
| `AlertasViewModelTest` | Confirmación de alertas y errores | `GalponRepository` |
| `GalponServiceTest` (ms-galpones) | Estado, medición, alerta entre microservicios, 404 | Repositorios JPA, `AlertasClient` |
| `AlertaServiceTest` (ms-alertas) | Atender, doble atención (409), filtros | `AlertaRepository` |

**Cómo se mockea (ejemplo):**
```kotlin
private val repo = mockk<GalponRepository>(relaxed = true)       // 1. crear el mock
coEvery { repo.refrescarDetalle(1) } returns Result.success(Unit) // 2. definir la respuesta
vm.registrarMedicion()                                            // 3. ejecutar la lógica
coVerify { repo.registrarMedicion(1, 33.5, 70.0) }                // 4. verificar la llamada
```
Se usa `coEvery`/`coVerify` (con "co") porque las funciones son `suspend`.

**Cobertura:** `./gradlew jacocoTestReport` mide solo la lógica (ViewModels, repositorios, mappers, validadores y reglas de dominio), no las pantallas Compose, que se validan en el emulador. Objetivo: **≥ 80 %**.

**Cómo aportan a la calidad:** detectan regresiones al modificar código (por ejemplo, si alguien cambia el umbral crítico), aseguran que datos inválidos nunca lleguen al servidor, comprueban que la app no se cae sin conexión y documentan el comportamiento esperado de cada clase.

## 7. Firma y generación del APK

### Opción A: desde Android Studio (recomendada para explicarla en la defensa)
1. **Build → Generate Signed App Bundle / APK…** → elegir **APK** → *Next*.
2. *Create new…* para crear la llave (o *Choose existing…* → `keystore/avialert-release.jks`):
   - Key store path, contraseña del almacén, **alias** (`avialert`), contraseña de la llave, validez (25 años) y datos del certificado (nombre, organización, país).
3. Elegir la variante **release** → *Create*.
4. El APK queda en `app/release/app-release.apk` (o `app/build/outputs/apk/release/`).

### Opción B: configuración en Gradle (ya incluida en el proyecto)
1. La llave se generó con:
   ```bash
   keytool -genkeypair -v -keystore keystore/avialert-release.jks -storetype JKS \
     -alias avialert -keyalg RSA -keysize 2048 -validity 10000
   ```
2. `keystore.properties` guarda la ruta, el alias y las contraseñas.
3. `app/build.gradle.kts` las lee y define `signingConfigs.release`, asignado a `buildTypes.release`.
4. Ejecutar `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.
5. Verificar la firma: `keytool -printcert -jarfile app-release.apk` (o `apksigner verify --print-certs app-release.apk`).

> En un proyecto real el `.jks` y `keystore.properties` **no se suben** a GitHub. Aquí se incluyen porque la pauta EP4 lo exige.

## 8. Control de versiones y planificación
- **GitHub:** rama `main` estable y ramas por funcionalidad (`feature/ms-galpones`, `feature/ms-alertas`, `feature/retrofit`, `feature/tests`, `feature/firma-apk`), integradas por Pull Request. Commits pequeños y descriptivos, por cada integrante.
- **Trello:** columnas *Backlog / En progreso / En revisión / Hecho*, con tarjetas asignadas por integrante (una por microservicio, integración, API externa, pruebas, firma y documentación).
