# AviAlert – EP4 DSY1105

Monitoreo de temperatura de galpones avícolas con alertas por estado (Normal / Advertencia / Crítico).

| Carpeta | Qué es | Se abre con |
|---|---|---|
| [`avialert-android/`](avialert-android) | App Android (Kotlin, Jetpack Compose, Material 3, MVVM, Hilt, Room, Retrofit, Open-Meteo, WorkManager) | Android Studio |
| [`avialert-backend/`](avialert-backend) | Microservicios Spring Boot `ms-galpones` (8081) y `ms-alertas` (8082) con base de datos en Supabase (PostgreSQL) | IntelliJ IDEA |

Cada carpeta tiene su propio README con las instrucciones para ejecutarla.

**Credenciales:** no están en el repositorio. El backend las lee de `avialert-backend/.env` (ver `.env.example`) y la firma del APK usa `keystore.properties`, que también queda fuera de Git.
