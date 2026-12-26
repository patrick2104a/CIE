# API CIE-10

API REST de solo lectura para consultar los **14 434 diagnósticos** en español de la Clasificación Internacional de Enfermedades (CIE-10). Permite buscar por clave o por descripción, con paginación y orden.

**[Probar la API en línea](https://TU-SERVICIO.onrender.com/swagger-ui.html)** (la primera petición puede tardar alrededor de un minuto, mientras el servidor gratuito se activa)

**Tecnologías:** Java 21 · Spring Boot 4 · Spring Data JPA · PostgreSQL · Swagger (OpenAPI) · Docker · JUnit · Render · Supabase

![Documentación de la API en Swagger](docs/swagger.png)

## Probarla en local

Solo necesitas Docker:

```bash
git clone https://github.com/patrick2104a/CIE.git
cd CIE
docker compose up --build
```

La base de datos se crea y se carga sola la primera vez. Cuando termine, abre **http://localhost:8080/swagger-ui.html**.

Si el puerto 8080 está ocupado, define la variable `API_PORT` con otro. Para borrar los contenedores y los datos: `docker compose down -v`.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/v1/cie-10/{clave}` | Devuelve un diagnóstico por su clave |
| `GET` | `/api/v1/cie-10/pagination` | Lista y busca diagnósticos |

Parámetros de `/pagination`, todos opcionales:

| Parámetro | Descripción | Por defecto |
|---|---|---|
| `search` | Texto de la descripción o inicio de la clave | – |
| `pageNumber` | Número de página, desde 1 | 1 |
| `pageSize` | Registros por página, máximo 100 | 10 |
| `orderBy` | `clave`, `descripcion` o `grupo` | – |
| `orderAsc` | `true` para orden ascendente | `false` |

### Ejemplo

```bash
curl "http://localhost:8080/api/v1/cie-10/A000"
```

```json
{
  "success": true,
  "message": "Diagnóstico obtenido correctamente",
  "errors": null,
  "data": {
    "clave": "A000",
    "descripcion": "COLERA DEBIDO A VIBRIO CHOLERAE 01, BIOTIPO CHOLERAE",
    "grupo": "CIERTAS ENFERMEDADES INFECCIOSAS Y PARASITARIAS"
  }
}
```

Los errores usan el mismo formato, con `success: false` y el código HTTP que corresponde: 400, 404, 405 o 500.

## Decisiones técnicas

- **Búsqueda tolerante:** `cólera`, `colera` y `COLERA` dan el mismo resultado. La ñ se conserva porque distingue palabras.
- **Páginas de 100 registros como máximo,** para que una sola petición no descargue todo el catálogo.
- **Esquema protegido:** Hibernate solo valida las tablas (`ddl-auto=validate`), nunca las modifica.
- **Reparación de datos:** el catálogo original tenía 383 descripciones con caracteres dañados (`TI�A` en vez de `TIÑA`). Se corrigieron con [un script transaccional](db/corregir_datos.sql) que crea un respaldo y se cancela si algo no cuadra.

## Desarrollo

```
src/main/java/com/api/cie
├── controller     Endpoints
├── service        Lógica de búsqueda y paginación
├── repositories   Acceso a datos
├── model, dto     Entidad y respuestas
└── shared         Configuración, errores y paginación
```

**Tests:** usan una base en memoria, así que no necesitan PostgreSQL. Requieren Java 21.

```bash
./mvnw test
```

**Ejecutar sin Docker:** con un PostgreSQL propio, crea la tabla y carga `db/init/enfermedades.csv` siguiendo [este script](db/init/01_crear_y_cargar.sql). Luego copia `.env.example` como `.env`, completa tus credenciales y ejecuta `./mvnw spring-boot:run`.

## Despliegue

La API corre en Render a partir del [`dockerfile`](dockerfile) y la base de datos está en Supabase. La conexión se configura con variables de entorno, así que no hay credenciales en el repositorio:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host>:5432/postgres?sslmode=require` |
| `DB_USERNAME` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña de la base de datos |

## Aviso

Proyecto educativo; no debe usarse para tomar decisiones clínicas. La CIE-10 es una publicación de la Organización Mundial de la Salud.
