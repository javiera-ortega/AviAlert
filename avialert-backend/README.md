# AviAlert: backend (IntelliJ IDEA)

Un solo proyecto de IntelliJ con los **tres microservicios** de AviAlert, conectados a **Supabase**.
Cada módulo se generó con [start.spring.io](https://start.spring.io): Maven · Java 17 · Spring Boot 4.2.0 · Spring Web, Spring Data JPA, Validation, PostgreSQL Driver y H2 Database.

```
avialert-backend/
├── pom.xml              Proyecto contenedor (módulos ms-alertas y ms-galpones)
├── .env                 Conexión a Supabase (solo falta DB_PASSWORD) · NO se sube a GitHub
├── .env.example         Plantilla del .env para el repositorio
├── .run/                Configuraciones de ejecución listas para IntelliJ
├── supabase/schema.sql  Tablas de la base de datos (ya creadas en Supabase)
├── ms-alertas/          Puerto 8082 · alertas
├── ms-usuarios/         Puerto 8083 · usuarios, roles, permisos y login
└── ms-galpones/         Puerto 8081 · galpones y mediciones (llama a ms-alertas)
```

## Base de datos en Supabase
- **Proyecto:** `AviAlert` · región São Paulo (`sa-east-1`) · ref `mlilyhfbkbprzastyxhv`
- **Tablas:** `galpones`, `mediciones` y `alertas`, ya creadas (ver `supabase/schema.sql`). Puedes verlas en Supabase → **Table Editor**.
- **RLS activado:** la API pública de Supabase no puede tocar los datos. Los microservicios entran directo por JDBC como `postgres`, así que RLS no los afecta.

### Única configuración que falta: la contraseña
1. Entra a <https://supabase.com/dashboard/project/mlilyhfbkbprzastyxhv/database/settings>.
2. En **Database password**, presiona **Reset database password**, genera una y cópiala.
3. Pégala en el archivo **`.env`**: `DB_PASSWORD=tu_contraseña`.
4. Comprueba el host: arriba en el panel, botón **Connect** → **Session pooler**. Si el host que aparece no es `aws-1-sa-east-1.pooler.supabase.com`, cámbialo en `DB_URL` dentro de `.env`.

## Abrir y ejecutar en IntelliJ
1. **File → Open** → carpeta **`avialert-backend`** → *Trust Project*. IntelliJ detecta los dos módulos Maven y descarga las dependencias.
2. **File → Project Structure → SDK:** Java 17 o superior.
3. Arriba a la derecha, en el selector de ejecución, elige **Backend AviAlert (ambos)** y presiona ▶. Se levantan **ms-alertas** (8082), **ms-galpones** (8081) y **ms-usuarios** (8083), cada uno en su pestaña.
   - También puedes ejecutarlos por separado con `1. ms-alertas (8082)` y luego `2. ms-galpones (8081)`.
4. Prueba en el navegador:
   - <http://localhost:8081/api/galpones>: la primera vez aparecen 3 galpones de ejemplo.
   - <http://localhost:8082/api/alertas>: alertas de los galpones 2 y 3.
   - ms-usuarios pide token: prueba en Postman `POST http://localhost:8083/api/auth/login` con `{"email":"admin@avialert.cl","password":"Admin1234"}`.
5. En Supabase → **Table Editor** verás los mismos datos.

> Para que las alertas de ejemplo se creen, **ms-alertas debe estar corriendo antes** de que ms-galpones inicie por primera vez. La configuración "ambos" los lanza en ese orden. Si ms-galpones arranca primero, los galpones se crean igual, pero sin alertas.

### Sin internet (respaldo)
Edita la configuración (**Edit Configurations**) → *Modify options → Add VM options* → `-Dspring.profiles.active=h2`. Así se usa una base de datos en memoria.

### Desde la terminal
```bash
./mvnw -pl ms-alertas spring-boot:run      # terminal 1
./mvnw -pl ms-galpones spring-boot:run     # terminal 2
./mvnw -pl ms-usuarios spring-boot:run     # terminal 3
./mvnw test                                # pruebas de ambos (usan H2, no necesitan Supabase)
```
En Windows usa `mvnw.cmd`.

## Errores comunes
| Mensaje | Solución |
|---|---|
| `password authentication failed` | La contraseña en `.env` no es la correcta: vuelve a resetearla en Supabase |
| `Tenant or user not found` | El host del pooler no coincide: cópialo desde **Connect → Session pooler** |
| `Could not resolve placeholder 'DB_PASSWORD'` | IntelliJ no encuentra `.env`: revisa que la configuración tenga *Working directory* = carpeta `avialert-backend` |
| `Connection refused` desde la app | El microservicio no está corriendo, o el celular no está en la misma red que el PC |
| El proyecto aparece **pausado** en Supabase | Los proyectos gratis se pausan tras una semana sin uso: entra al panel y presiona **Restore** |

Endpoints, arquitectura y pruebas: ver `DOCUMENTACION_TECNICA.md` en el proyecto de la app.

## ms-usuarios: tablas nuevas en Supabase
Las tablas `roles` y `usuarios` se crean solas al iniciar ms-usuarios (Hibernate `ddl-auto=update`), pero **sin RLS**.
Después del primer arranque, en Supabase → **SQL Editor**, ejecuta las dos últimas líneas de `supabase/schema.sql`:

```sql
alter table public.roles enable row level security;
alter table public.usuarios enable row level security;
```

Sin esto, la tabla `usuarios` (hashes y tokens) quedaría expuesta por la API REST pública de Supabase.
Si **ya tenías** tablas `usuarios` o `roles` con otras columnas, renómbralas o bórralas antes de iniciar ms-usuarios.
