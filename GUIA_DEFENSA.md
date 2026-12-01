# Guía para la defensa individual (EP5, 15 min)

Sigue el orden de la pauta. Practícalo **sin ayuda** (durante la defensa no se permite IA). El ítem que más pesa es el **3.1.3: modificación en tiempo real (40 %)**. Ensaya los cambios del punto 9.

## Antes de entrar
- [ ] Supabase activo (el proyecto gratuito se pausa tras 1 semana sin uso: entra al panel el día antes).
- [ ] `DB_PASSWORD` puesta en `avialert-backend/.env` y la configuración **Backend AviAlert (ambos)** probada.
- [ ] Perfil `h2` probado como respaldo si no hay internet.
- [ ] Emulador creado y la app instalada.
- [ ] Postman con las peticiones de ejemplo guardadas.
- [ ] Reporte de Jacoco generado, el APK en `entrega/` y GitHub/Trello abiertos en el navegador.

## 1. Inicio y entorno (≈1 min)
En IntelliJ ejecuta **Backend AviAlert (ambos)** (ms-alertas → ms-galpones) y después la app en Android Studio. Muestra en el navegador `localhost:8081/api/galpones`.
Explica: JDK 17, Spring Boot 4.2, Gradle con Retrofit/Room/Hilt/MockK, y `10.0.2.2` = localhost del PC desde el emulador.

## 2. Arquitectura (≈2 min)
Usa el diagrama de `DOCUMENTACION_TECNICA.md`. Frase clave: *"La pantalla solo observa un StateFlow; el ViewModel valida y llama al repositorio; el repositorio decide si los datos vienen del microservicio, de Room o de la API externa."*

## 3. Microservicios (≈2 min)
Recorre controller → service → repository → model. Muestra `GalponService.registrarMedicion()` y `AlertasClient` (comunicación entre microservicios). Muestra la tabla en el *Table Editor* de Supabase.

## 4. API externa (≈1 min)
`OpenMeteoApi` + `NetworkModule`. La diferencia con el microservicio: es de un tercero, solo lectura y sus datos no se guardan.

## 5. Persistencia remota (≈2 min)
Crea un galpón con 33 °C → aparece en Supabase y se genera una alerta → confírmala → `atendida = true` en la tabla → elimina el galpón.

## 6. Pruebas (≈2 min)
Ejecuta `GalponDetailViewModelTest` (botón ▶ verde). Explica el patrón: **mock → coEvery → acción → assert/coVerify**. Muestra el reporte de Jacoco.

## 7. APK firmado (≈1 min)
Muestra `entrega/app-release.apk`, `keystore/avialert-release.jks` y el `signingConfig` del gradle. Explica el asistente *Generate Signed APK*.

## 8. Colaboración (≈1 min)
Muestra tus commits (`git log --author="tu nombre"`), tus ramas y tus tarjetas de Trello.

## 9. Modificaciones en tiempo real: practica estas
| Cambio pedido | Dónde tocar |
|---|---|
| Cambiar el umbral crítico a 30 °C | `EstadoGalpon` en la app **y** en ms-galpones; ajustar `EstadoGalponTest` |
| Nuevo endpoint "alertas de un galpón" | ms-alertas: `findByGalponId` en el repositorio → método en el service → `@GetMapping("/galpon/{id}")` → `AlertasApi` en la app |
| Nuevo campo `capacidad` (n° de aves) | `@Entity Galpon` + `GalponRequest` → `GalponDto`/`GalponEntity` (subir versión de Room) → formulario + validador |
| Mostrar otra variable del clima (p. ej. `apparent_temperature`) | Parámetro `current` en `OpenMeteoApi` → `ClimaActualDto` → `Clima` → tarjeta `ClimaExterior` |
| Nueva prueba | Copiar un test existente, cambiar el `coEvery` y la aserción |
| Validar que la observación no tenga solo números | `Validadores.observacion` + caso en `ValidadoresExtraTest` |

## Preguntas probables
- **¿Por qué Room si ya hay microservicio?** Como cache: la app sigue mostrando datos sin conexión y la UI reacciona sola con `Flow`.
- **¿Qué pasa si ms-alertas está caído?** La medición se guarda igual; `AlertasClient` captura el error y lo registra en el log.
- **¿Por qué `suspend` en Retrofit?** Las llamadas de red corren en corrutinas y no bloquean el hilo principal.
- **¿Qué es `@Transactional`?** Si algo falla a mitad de la operación, se deshace todo (por ejemplo, la medición y el cambio de estado).
- **¿Para qué sirve el .jks?** Identifica al autor: las actualizaciones de la app deben ir firmadas con la misma llave.
