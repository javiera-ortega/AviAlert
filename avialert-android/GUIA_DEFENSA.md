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
En IntelliJ ejecuta **Backend AviAlert (ambos)** (ms-alertas → ms-galpones → ms-usuarios) y después la app en Android Studio. Muestra en el navegador `localhost:8081/api/galpones`.
Explica: JDK 17, Spring Boot 4.2, Gradle con Retrofit/Room/Hilt/MockK, y `10.0.2.2` = localhost del PC desde el emulador.

## 2. Arquitectura (≈2 min)
Usa el diagrama de `DOCUMENTACION_TECNICA.md`. Frase clave: *"La pantalla solo observa un StateFlow; el ViewModel valida y llama al repositorio; el repositorio decide si los datos vienen del microservicio, de Room o de la API externa."*

## 3. Microservicios (≈2 min)
Recorre controller → service → repository → model. Muestra `GalponService.registrarMedicion()` y `AlertasClient` (comunicación entre microservicios). Muestra la tabla en el *Table Editor* de Supabase.

## 4. API externa (≈1 min)
`OpenMeteoApi` + `NetworkModule`. La diferencia con el microservicio: es de un tercero, solo lectura y sus datos no se guardan.

## 5. Persistencia remota (≈2 min)
Crea un galpón con 33 °C → aparece en Supabase y se genera una alerta → confírmala → `atendida = true` en la tabla → elimina el galpón.

## 5 b. Usuarios, roles y permisos (≈2 min)
1. Entra como **operario@avialert.cl**: no ve la pestaña Admin, no puede atender alertas ni editar galpones.
2. Cierra sesión y entra como **admin@avialert.cl** → pestaña **Admin** → crea un rol "Veterinario" con solo *Atender alertas* → crea un usuario con ese rol.
3. Muestra las tablas `roles` y `usuarios` en Supabase: la contraseña está como hash BCrypt (`$2a$...`), nunca en claro.
4. **Recuperar contraseña** desde el login: el código aparece en pantalla (modo demo) y en la consola de ms-usuarios.

Frases clave:
- *"Los privilegios dependen de los permisos, no del nombre del rol; por eso un rol nuevo funciona sin cambiar la app."*
- *"La app oculta botones según el rol, pero la seguridad real está en el backend: `exigirPermiso()` responde 403 aunque alguien llame a la API directo."*
- *"Cada login genera un token aleatorio; un interceptor de OkHttp lo agrega en el header Authorization."*

## 5 c. POO y excepciones (para IE 1.3.1)
- **Herencia**: `AuthRepositoryImpl` y `UsuarioAdminRepositoryImpl` heredan de la clase abstracta `RepositorioRemoto`.
- **try-catch con excepciones específicas**: `RepositorioRemoto.llamar()` captura `HttpException`, `IOException` y `JsonParseException` y las convierte en `AppException`.
- **Polimorfismo**: `AppException` es una clase sellada; cada subclase (`SinConexion`, `NoAutorizado`, `Conflicto`…) sobrescribe `titulo` y `reintentable`. En el backend, `ApiException` es abstracta y cada subclase devuelve su propio `status()` HTTP; el `GlobalExceptionHandler` tiene **un solo** método para todas.
- **Demostración**: apaga ms-usuarios e intenta iniciar sesión → mensaje "No se pudo conectar con el servidor" (`SinConexion`). Con la contraseña mala → "Correo o contraseña incorrectos" (401 → `NoAutorizado`).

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
| Agregar un permiso nuevo (ej. `VER_REPORTES`) | enum `Permiso` en ms-usuarios **y** en la app → propiedad en `Rol` (`puedeVerReportes`) → usarla en la pantalla |
| Nuevo campo `rut` en el usuario | `@Entity Usuario` + `UsuarioAdminRequest`/`UsuarioResponse` → `UsuarioDto`/`UsuarioEntity` (subir versión de Room) → `UsuarioFormScreen` + `Validadores.rut` |
| Que el registro exija teléfono | `Validadores.telefono` (vacío = error) + campo en `RegistroScreen`/`RegistroViewModel` + `RegistroRequest` |
| Nueva prueba | Copiar un test existente, cambiar el `coEvery` y la aserción |
| Validar que la observación no tenga solo números | `Validadores.observacion` + caso en `ValidadoresExtraTest` |

## Preguntas probables
- **¿Por qué Room si ya hay microservicio?** Como cache: la app sigue mostrando datos sin conexión y la UI reacciona sola con `Flow`.
- **¿Qué pasa si ms-alertas está caído?** La medición se guarda igual; `AlertasClient` captura el error y lo registra en el log.
- **¿Por qué `suspend` en Retrofit?** Las llamadas de red corren en corrutinas y no bloquean el hilo principal.
- **¿Qué es `@Transactional`?** Si algo falla a mitad de la operación, se deshace todo (por ejemplo, la medición y el cambio de estado).
- **¿Para qué sirve el .jks?** Identifica al autor: las actualizaciones de la app deben ir firmadas con la misma llave.
- **¿Por qué BCrypt y no SHA-256?** BCrypt es lento a propósito y trae su propio salt: dificulta los ataques de fuerza bruta.
- **¿Qué pasa si desactivo a un usuario con la sesión abierta?** El backend borra su token: en la siguiente petición recibe 401/403.
- **¿Puede el admin quedarse sin acceso?** No: no puede desactivarse, eliminarse ni quitarse el rol de administrador, y el rol Administrador no puede perder el permiso de administrar.
- **¿Dónde se guarda la foto de perfil?** Solo en el teléfono (carpeta privada de la app): es un dato del dispositivo, no del negocio.
