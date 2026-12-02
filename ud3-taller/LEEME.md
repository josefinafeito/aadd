# El taller de reservas · paso 3 · el mismo repositorio, detrás de una API

Código de referencia de AD-UD3 y **servidor que consumen DI-UD3 (React) y PMDM-UD3 (React Native)**.
Probado el 03/10/2026 con Java 21, Maven, PostgreSQL 16 en Docker y H2: las 14 pruebas del contrato de
la API pasan **con el perfil `jpa` y con el perfil `jdbc`**, y el servidor arrancado contra PostgreSQL
responde a GET, POST (201/400/409) y DELETE (204/404).

- `taller-api/` — el servidor Spring Boot. Es lo que el alumnado recibe entero. Trae 20 pruebas: 14 del contrato
  (7 × 2 perfiles) en verde y 6 en `@Disabled`, que esperan a las actividades 2, 5 y 6.
- `odoo/` — el conector con Odoo por XML-RPC (actividad 3), ya como proyecto Maven: `Main` se autentica y lista
  contactos, y `Actividad3Test` (3 pruebas en `@Disabled`) juzga la sincronización que escribe el agente. Funciona
  contra `odoo_simulado.py` o contra el Odoo de SGE (variables `ODOO_URL`, `ODOO_DB`, `ODOO_USER`, `ODOO_PASSWORD`).
- Las soluciones del profesor están en `../soluciones/`, fuera de esta carpeta, que va entera al alumnado.
  Comprobadas el 04/10: con ellas puestas pasan las 20 pruebas del servidor y las 3 del conector.

## Ponerlo en marcha

```bash
cd taller-api
docker compose up -d                  # el mismo PostgreSQL de la UD2 (DB_PORT=5433 si el 5432 está ocupado)
mvn spring-boot:run                   # perfil jpa: http://localhost:8080/api/reservas · contrato en /swagger-ui.html
mvn spring-boot:run -Dspring-boot.run.profiles=jdbc    # la MISMA API sobre el repositorio JDBC de la UD2
mvn test                              # 14 pruebas × 2 perfiles, con H2, sin Docker
```

**Sin Docker** (equipos donde no funciona): el mismo servidor con H2, una base de datos dentro del proyecto
(carpeta `datos-h2/`), con las mismas migraciones y los mismos datos:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=jpa,h2     # o jdbc,h2 · tablas en http://localhost:8080/h2-console
```

La primera vez Maven descarga Spring Boot: minutos. Si la tabla `reserva` está vacía al arrancar,
carga las 180 reservas de la UD1 (`datos/reservas.json`).

## La API

| Ruta | Qué hace | Respuestas |
|---|---|---|
| `GET /api/reservas` | Todas, o `?fecha=2026-11-05` las de un día | 200 |
| `GET /api/reservas/R042` | Una | 200 · 404 |
| `POST /api/reservas` | Crear: descuenta las plazas del día e inserta, todo o nada | 201 · 400 (no valida) · 409 (sin plazas o referencia repetida) |
| `DELETE /api/reservas/R042` | Anular: borra y devuelve las plazas | 204 · 404 |
| `GET /api/plazas/2026-11-05` | Plazas libres ese día (30 si no hay reservas) | 200 |

## El mapa del código, en el orden en que se lee

| Fichero | Qué es | Bloque |
|---|---|---|
| `TallerApplication.java` | El arranque. Lo que Spring Boot hace solo y antes hacíamos a mano (pool, Flyway, Tomcat, inyección) | T13 |
| `application.yml` | Credenciales del entorno, Flyway sí, Hibernate no toca el esquema, perfil por defecto `jpa` | T13 |
| `dominio/` | `Reserva` (el mismo record), `Repositorio` (la misma frontera, con `deFecha`), `OperacionesReserva` y las excepciones | T13 |
| `api/ReservasController.java` | Las cinco rutas. Solo conoce las dos interfaces del dominio | T13 |
| `api/ReservaPeticion.java` | El DTO de entrada, con sus reglas de validación | T14 · T11 |
| `api/ErroresApi.java` | Qué responde la API cuando algo falla: 400, 409, 500 | T14 |
| `api/Cors.java` | Para que la web de React (puerto 5173) pueda llamar | T13 |
| `jdbc/` | El repositorio y las operaciones de la UD2, tal cual, como beans del perfil `jdbc` | T13 (S07) |
| `jpa/ClienteEntidad` · `ReservaEntidad` · `PlazasEntidad` | Las tablas como clases; `@ManyToOne` LAZY | T3 · T5 |
| `jpa/ReservaJpa` · `ClienteJpa` · `PlazasJpa` | Spring Data: consultas derivadas, `@Query` con `JOIN FETCH` (el N+1), `@Lock` | T6 · T7 · T9 |
| `jpa/RepositorioReservasJpa` · `OperacionesJpa` | El mismo Repositorio con JPA y las transacciones con `@Transactional` | T4 · T9 |
| `src/test/ApiContrato.java` | Las 14 pruebas del contrato, escritas una vez; `ApiJpaTest` y `ApiJdbcTest` las heredan | T14 |

**La idea entera en una frase:** el controlador no cambia cuando el repositorio pasa de JDBC a JPA, y las
pruebas lo demuestran. Por eso la UD3 empieza por la API (S07–S08, con React en DI) y el ORM llega después.

## Las pruebas que esperan a cada actividad

| Actividad | Prueba | Sin resolver falla con | Qué hay que hacer |
|---|---|---|---|
| A2 · tocar | `Actividad2Test` (2) | 404: la ruta no existe | `GET /api/resumen/{fecha}` en `ReservasController` |
| A3 · dirigir | `odoo/Actividad3Test` (3) | `pendiente: actividad 3` | `SincronizarClientes.sincronizar`, sin duplicar |
| A5 · tocar | `Actividad5Test` (1) | «Hibernate ha enviado 22 consultas» | `JOIN FETCH` en la consulta de `ReservaJpa` |
| A6 · dirigir | `Actividad6Test` (2) y `Actividad6JdbcTest` (1) | 404 | `GET /api/ocupacion?top=N` con JPQL, solo en el perfil `jpa` |
