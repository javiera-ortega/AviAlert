# AviAlert 🐔🌡️

**Monitoreo de temperatura y humedad en galpones avícolas, con alertas para el personal.**
DSY1105 Desarrollo de Aplicaciones Móviles · Evaluación Parcial 4 (encargo) / Parcial 5 (defensa)

---

## 1. Nombre del proyecto
**AviAlert**: app Android (Kotlin + Jetpack Compose + Material 3) conectada a dos microservicios propios en Spring Boot (**ms-galpones** y **ms-alertas**) con base de datos PostgreSQL en **Supabase**, que además consume la API externa **Open-Meteo**.

### Contexto / problemática
En una granja avícola, si la temperatura de un galpón sube sobre **28 °C** las aves entran en estrés térmico, y sobre **32 °C** hay riesgo de mortalidad. El personal registra lecturas manualmente y no siempre se entera a tiempo. AviAlert centraliza las mediciones, calcula el estado de cada galpón, genera alertas automáticas y obliga a registrar la acción realizada. El clima exterior (API externa) ayuda a decidir si basta con ventilación natural.

## 2. Integrantes
| Integrante | Rol en el equipo | Usuario GitHub |
|---|---|---|
| _Nombre Apellido_ | _ej: app móvil + pruebas_ | _@usuario_ |
| _Nombre Apellido_ | _ej: microservicios + firma APK_ | _@usuario_ |

**Equipo N°:** _X_ · **Docente:** _nombre_ · **Trello:** _pegar enlace_

## 3. Funcionalidades
| Funcionalidad | Dónde se guarda |
|---|---|
| Registro e inicio de sesión con roles (Operario, Supervisor, Jefatura); contraseña con hash SHA-256 + salt | **Local**: Room + SharedPreferences |
| Lista de galpones con resumen Normal / Advertencia / Crítico y botón actualizar | **Remoto**: ms-galpones (cache en Room) |
| Crear, editar y **eliminar** galpón con foto (cámara) y ubicación (GPS). Solo Supervisor/Jefatura | **Remoto**: ms-galpones |
| Registrar medición: el microservicio recalcula el estado y, si corresponde, crea una alerta en ms-alertas | **Remoto**: ms-galpones → ms-alertas |
| Alertas activas y confirmación de la acción (observación obligatoria) | **Remoto**: ms-alertas |
| **Clima exterior** en la ubicación del galpón, con una recomendación | **API externa**: Open-Meteo |
| Funciona sin conexión mostrando los últimos datos guardados | **Local**: cache Room |

Requisitos de la pauta cubiertos: Material 3, formularios validados, navegación con animaciones, gestión de estado (StateFlow + MVVM), almacenamiento local, API externa con Retrofit, microservicios Spring Boot con CRUD, pruebas unitarias (JUnit + MockK + Jacoco), APK firmado y documentación.

## 4. Endpoints utilizados

### Microservicio propio: `ms-galpones` (puerto 8081)
| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/galpones` | Lista de galpones |
| GET | `/api/galpones/{id}` | Detalle |
| POST | `/api/galpones` | Crear galpón (con medición inicial) |
| PUT | `/api/galpones/{id}` | Editar galpón |
| DELETE | `/api/galpones/{id}` | Eliminar galpón (y sus mediciones/alertas) |
| GET | `/api/galpones/{id}/mediciones` | Historial |
| POST | `/api/galpones/{id}/mediciones` | Registrar medición |

### Microservicio propio: `ms-alertas` (puerto 8082)
| Método | Endpoint | Uso |
|---|---|---|
| GET | `/api/alertas?atendida=false` | Alertas activas (app) |
| GET | `/api/alertas/{id}` | Detalle |
| POST | `/api/alertas` | Crear alerta (lo llama **ms-galpones**) |
| PUT | `/api/alertas/{id}/atender` | Confirmar acción (app) |
| DELETE | `/api/alertas/{id}` | Eliminar alerta |
| DELETE | `/api/alertas/galpon/{galponId}` | Borrar alertas de un galpón (lo llama **ms-galpones**) |

### API externa: Open-Meteo (sin API key)
| Método | Endpoint |
|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&timezone=auto` |

## 5. Pasos para ejecutar

### Requisitos
- Android Studio (Koala o superior) con JDK 17.
- IntelliJ IDEA (Community sirve) o VS Code con Extension Pack for Java, para los microservicios.
- Un proyecto en [Supabase](https://supabase.com) (gratis).

### 5.1 Base de datos (Supabase)
Ya existe el proyecto **AviAlert** en Supabase (región São Paulo) con las tablas `galpones`, `mediciones` y `alertas`. Solo falta la contraseña:
Supabase → *Project Settings → Database → Reset database password* → pégala en `avialert-backend/.env` (`DB_PASSWORD=`).

### 5.2 Microservicios (proyecto `avialert-backend` en IntelliJ)
1. *File → Open* → carpeta `avialert-backend` (contiene `ms-alertas` y `ms-galpones`).
2. Selector de ejecución → **Backend AviAlert (ambos)** → ▶ (levanta ms-alertas y luego ms-galpones).
3. Prueba: <http://localhost:8081/api/galpones> y <http://localhost:8082/api/alertas>.

Detalles y errores comunes en el `README.md` de `avialert-backend`.

### 5.3 App móvil
1. Abre la carpeta `app-movil` en Android Studio y espera la sincronización de Gradle.
2. Ejecuta en un **emulador**: la app usa `http://10.0.2.2:8081/` y `:8082/` (= localhost del PC).
3. **Celular físico:** en `app-movil/gradle.properties` descomenta `avialert.msGalponesUrl` / `avialert.msAlertasUrl` con la IP de tu PC (misma red Wi-Fi).
4. Regístrate con rol **Supervisor** para ver crear/editar/eliminar.

### 5.4 Pruebas unitarias
```bash
# App (desde app-movil/)
./gradlew testDebugUnitTest        # ejecuta las pruebas
./gradlew jacocoTestReport         # reporte de cobertura -> app/build/reports/jacoco/jacocoTestReport/html/index.html
# Microservicios (desde ms-galpones/ o ms-alertas/)
mvn test
```
En Android Studio también puedes hacer clic derecho sobre `app/src/test` → **Run 'Tests in avialert' with Coverage**.

### 5.5 Generar el APK firmado
`./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (la firma usa `keystore/avialert-release.jks` y `keystore.properties`). Copia el APK a `app-movil/entrega/`. Paso a paso en [DOCUMENTACION_TECNICA.md](DOCUMENTACION_TECNICA.md#7-firma-y-generación-del-apk).

## 6. Captura del APK firmado y .jks
> _Pegar aquí las capturas:_
> 1. Carpeta `app-movil/entrega/` con `app-release.apk`.
> 2. Carpeta `app-movil/keystore/` con `avialert-release.jks`.
> 3. Resultado de `keytool -printcert -jarfile app-release.apk` (muestra el certificado CN=AviAlert).

## Estructura (2 proyectos separados)
```
avialert-android/              App Android (Kotlin + Compose) → Android Studio
├── app/src/main/...           data (local, remote, repository) · di · domain · presentation · device
├── app/src/test/...           Pruebas unitarias (JUnit 4 + MockK + coroutines-test)
├── keystore/                  avialert-release.jks
├── keystore.properties        Datos de la firma
├── entrega/                   APK release firmado
├── DOCUMENTACION_TECNICA.md   Arquitectura, flujo de datos, pruebas, firma
└── GUIA_DEFENSA.md            Guion para la defensa individual (EP5)

avialert-backend/              Proyecto IntelliJ (Spring Boot 4.2, start.spring.io) + conexión a Supabase
├── ms-alertas/                Puerto 8082
└── ms-galpones/               Puerto 8081
```
