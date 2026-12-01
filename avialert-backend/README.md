# AviAlert: backend (IntelliJ IDEA)

Un solo proyecto de IntelliJ con los **dos microservicios** de AviAlert, conectados a **Supabase**.
Cada módulo se generó con [start.spring.io](https://start.spring.io): Maven · Java 17 · Spring Boot 4.2.0 · Spring Web, Spring Data JPA, Validation, PostgreSQL Driver y H2 Database.

```
avialert-backend/
├── pom.xml              Proyecto contenedor (módulos ms-alertas y ms-galpones)
├── .env                 Conexión a Supabase (solo falta DB_PASSWORD) · NO se sube a GitHub
├── .env.example         Plantilla del .env para el repositorio
├── .run/                Configuraciones de ejecución listas para IntelliJ
├── supabase/schema.sql  Tablas de la base de datos (ya creadas en Supabase)
├── ms-alertas/          Puerto 8082 · alertas
└── ms-galpones/         Puerto 8081 · galpones y mediciones (llama a ms-alertas)
```

## Base de datos en Supabase
- **Proyecto:** `AviAlert` · región São Paulo (`sa-east-1`) · ref `mlilyhfbkbprzastyxhv`
- **Tablas:** `galpones`, `mediciones` y `alertas`, ya creadas (ver `supabase/schema.sql`). Puedes verlas en Supabase → **Table Editor**.
- **RLS activado:** la API pública de Supabase no puede tocar los datos. Los microservicios entran directo por JDBC como `postgres`, así que RLS no los afecta.

### Única configuración que falta: la contraseña
1. Entra a <https://supabase.com/dashboard/project/mlilyhfbkbprzastyxhv/database/settings>.
2. En **Database password**, presiona **Reset database password**, genera una y cópiala.
3. Pégala en el archivo **`.env`**: `DB_PASSWORD=<contraseña del rol avialert_app>`.
4. Comprueba el host: arriba en el panel, botón **Connect** → **Session pooler**. Si el host que aparece no es `aws-1-sa-east-1.pooler.supabase.com`, cámbialo en `DB_URL` dentro de `.env`.

## Abrir y ejecutar en IntelliJ
1. **File → Open** → carpeta **`avialert-backend`** → *Trust Project*. IntelliJ detecta los dos módulos Maven y descarga las dependencias.
2. **File → Project Structure → SDK:** Java 17 o superior.
3. Arriba a la derecha, en el selector de ejecución, elige **Backend AviAlert (ambos)** y presiona ▶. Se levantan **ms-alertas** (8082) y **ms-galpones** (8081), cada uno en su pestaña.
   - También puedes ejecutarlos por separado con `1. ms-alertas (8082)` y luego `2. ms-galpones (8081)`.
4. Prueba en el navegador:
   - <http://localhost:8081/api/galpones>: la primera vez aparecen 3 galpones de ejemplo.
   - <http://localhost:8082/api/alertas>: alertas de los galpones 2 y 3.
5. En Supabase → **Table Editor** verás los mismos datos.

> Para que las alertas de ejemplo se creen, **ms-alertas debe estar corriendo antes** de que ms-galpones inicie por primera vez. La configuración "ambos" los lanza en ese orden. Si ms-galpones arranca primero, los galpones se crean igual, pero sin alertas.

### Sin internet (respaldo)
Edita la configuración (**Edit Configurations**) → *Modify options → Add VM options* → `-Dspring.profiles.active=h2`. Así se usa una base de datos en memoria.

### Desde la terminal
```bash
./mvnw -pl ms-alertas spring-boot:run      # terminal 1
./mvnw -pl ms-galpones spring-boot:run     # terminal 2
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
