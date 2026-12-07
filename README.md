# 🎟️ Boletería Central API

API REST para la cartelera de eventos de **Boletería Central**: publicar conciertos, obras y funciones, vender boletas con control de aforo y validarlas en la entrada.

Está construida con Spring Boot y PostgreSQL, organizada por capas, protegida con **JWT y roles** y documentada con Swagger.

> **Estado:** funcional y con seguridad. La cartelera se consulta sin cuenta; los clientes crean su cuenta, inician sesión y compran a su nombre; la taquilla valida en la puerta y solo el administrador maneja la cartelera.

---

## Tabla de contenido

1. [Tecnologías](#tecnologías)
2. [Requisitos](#requisitos)
3. [Cómo ejecutarla](#cómo-ejecutarla)
4. [Quién puede hacer qué](#quién-puede-hacer-qué)
5. [Endpoints](#endpoints)
6. [Reglas del negocio](#reglas-del-negocio)
7. [Errores](#errores)
8. [Estructura del proyecto](#estructura-del-proyecto)
9. [Decisiones de diseño](#decisiones-de-diseño)
10. [Probar con Swagger: un recorrido](#probar-con-swagger-un-recorrido)

---

## Tecnologías

| Tecnología | Versión | Para qué |
|---|---|---|
| Java | 17 | Lenguaje |
| Spring Boot | 4.2.0 | Framework (web, datos, validación) |
| Spring Security (resource server) | la de Spring Boot | La portería: valida el token antes de llegar a los controladores |
| JWT (firmado con HS256) | Nimbus, incluido en Spring Security | Token que identifica a quien llama |
| BCrypt | incluido en Spring Security | Hash de las contraseñas |
| Spring Data JPA + Hibernate | la de Spring Boot | Acceso a la base de datos |
| PostgreSQL | 14 o superior | Base de datos |
| Jakarta Bean Validation | la de Spring Boot | Reglas sobre los datos de entrada |
| springdoc-openapi | 3.2.0 | Swagger UI y documentación de la API |
| Maven (wrapper incluido) | 3.9 | Compilación y dependencias |

---

## Requisitos

- **JDK 17** o superior (el proyecto compila para Java 17).
- **PostgreSQL** corriendo en `localhost:5432`.
- Un IDE: IntelliJ IDEA (recomendado) o VS Code con el *Extension Pack for Java*.

No necesitas instalar Maven: el proyecto trae `mvnw` (Mac y Linux) y `mvnw.cmd` (Windows).

---

## Cómo ejecutarla

### 1. Crea la base de datos

En pgAdmin (o en `psql`):

```sql
CREATE DATABASE boleteria;
```

Las tablas no se crean a mano: Hibernate las crea al arrancar (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Revisa la configuración

En `src/main/resources/application.properties`, cambia la contraseña de la base de datos por la tuya:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/boleteria
spring.datasource.username=postgres
spring.datasource.password=<tu contraseña>
```

Ahí mismo están los datos de la seguridad:

```properties
jwt.secreto=...      # la clave con la que se firman los tokens
jwt.minutos=60       # cuánto dura un token

semilla.admin.correo=admin@boleteria.co
semilla.admin.contrasena=admin12345
semilla.taquilla.correo=taquilla@boleteria.co
semilla.taquilla.contrasena=taquilla12345
```

> ⚠️ Estos valores son **solo para desarrollo**. En producción el secreto y las contraseñas no van en el repositorio: se leen de variables de entorno.

Al arrancar, la API crea las cuentas de **administrador** y **taquilla** si todavía no existen. Las cuentas de cliente las crea cada persona con `POST /api/auth/registro`.

### 3. Arranca

- **IntelliJ:** abre `BoleteriaApiApplication` y dale ▶️ **Run**.
- **Terminal:**

```bash
./mvnw spring-boot:run        # Mac y Linux
mvnw.cmd spring-boot:run      # Windows
```

Sabrás que arrancó cuando la consola diga `Started BoleteriaApiApplication`.

### 4. Abre Swagger

👉 **http://localhost:8080/swagger-ui.html**

Desde ahí puedes probar todos los endpoints. Para los que piden sesión, usa el botón **Authorize** y pega el token que te devuelve el login.

---

## Quién puede hacer qué

Todo se decide en la portería (`SecurityConfig`), antes de llegar a los controladores.

| Quién | Qué puede hacer |
|---|---|
| Cualquiera, sin cuenta | Consultar la cartelera (`GET /api/eventos`), crear una cuenta y iniciar sesión |
| `CLIENTE` | Comprar boletas **a su nombre** y ver **sus** boletas |
| `TAQUILLA` | Validar boletas en la puerta |
| `ADMIN` | Crear, cambiar y eliminar eventos |
| Cualquier persona con sesión | Ver su propia cuenta (`GET /api/usuarios/yo`) |

La misma petición puede tener tres respuestas, según quién llama:

| Petición | Respuesta |
|---|---|
| Sin token | `401` no sé quién eres |
| Con token de un rol que no corresponde | `403` sé quién eres, pero no puedes |
| Con token del rol correcto | `200` / `201` / `204` |

---

## Endpoints

### Cuentas · `/api/auth` y `/api/usuarios`

| Método | Ruta | Quién | Qué hace | Respuesta |
|---|---|---|---|---|
| `POST` | `/api/auth/registro` | Cualquiera | Crea una cuenta de cliente | `201` · `400` |
| `POST` | `/api/auth/login` | Cualquiera | Inicia sesión y devuelve un token | `200` · `400` · `401` |
| `GET` | `/api/usuarios/yo` | Con sesión | Devuelve la cuenta dueña del token | `200` · `401` |

Cuerpo para crear una cuenta (la contraseña se guarda con BCrypt, nunca en texto plano):

```json
{
  "nombre": "Laura Gómez",
  "correo": "laura@correo.co",
  "contrasena": "laura12345"
}
```

Cuerpo para iniciar sesión, y respuesta:

```json
{ "correo": "laura@correo.co", "contrasena": "laura12345" }
```

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

El token lleva dentro el correo (`sub`), el `rol`, cuándo se emitió y cuándo vence. Se envía en cada petición así:

```text
Authorization: Bearer <token>
```

### Eventos · `/api/eventos`

| Método | Ruta | Quién | Qué hace | Respuesta |
|---|---|---|---|---|
| `GET` | `/api/eventos` | Cualquiera | Lista los eventos, del más próximo al más lejano | `200` |
| `GET` | `/api/eventos/{id}` | Cualquiera | Un evento, con las boletas disponibles | `200` · `404` |
| `POST` | `/api/eventos` | `ADMIN` | Crea un evento | `201` · `400` · `401` · `403` |
| `PUT` | `/api/eventos/{id}` | `ADMIN` | Cambia un evento | `200` · `400` · `401` · `403` · `404` |
| `DELETE` | `/api/eventos/{id}` | `ADMIN` | Elimina un evento sin boletas vendidas | `204` · `400` · `401` · `403` · `404` |

Cuerpo para crear o cambiar un evento:

```json
{
  "nombre": "Concierto de Rock al Parque",
  "descripcion": "Tres bandas locales en tarima abierta",
  "lugar": "Parque Simón Bolívar",
  "fecha": "2027-03-20T18:00:00",
  "precio": 45000,
  "aforo": 300
}
```

Respuesta (`disponibles` se calcula: aforo menos boletas vendidas):

```json
{
  "id": 1,
  "nombre": "Concierto de Rock al Parque",
  "descripcion": "Tres bandas locales en tarima abierta",
  "lugar": "Parque Simón Bolívar",
  "fecha": "2027-03-20T18:00:00",
  "precio": 45000,
  "aforo": 300,
  "disponibles": 300
}
```

### Boletas · `/api/boletas`

| Método | Ruta | Quién | Qué hace | Respuesta |
|---|---|---|---|---|
| `POST` | `/api/boletas` | `CLIENTE` | Compra una boleta a nombre de quien tiene la sesión | `201` · `400` · `401` · `403` |
| `GET` | `/api/boletas` | `CLIENTE` | Lista **sus** boletas | `200` · `401` · `403` |
| `POST` | `/api/boletas/{codigo}/validar` | `TAQUILLA` | Marca la boleta como usada en la entrada | `200` · `400` · `401` · `403` · `404` |

Cuerpo para comprar. **No lleva correo**: el comprador es el dueño del token.

```json
{
  "eventoId": 1
}
```

Respuesta:

```json
{
  "codigo": "00afbf71-8224-4110-b662-a8dcb1d94eff",
  "eventoId": 1,
  "evento": "Concierto de Rock al Parque",
  "lugar": "Parque Simón Bolívar",
  "fechaEvento": "2027-03-20T18:00:00",
  "correoComprador": "laura@correo.co",
  "fechaCompra": "2026-12-03T14:42:57",
  "usada": false
}
```

El `codigo` es lo que se presenta en la entrada (por ejemplo, como código QR).

---

## Reglas del negocio

**Cuentas**

- El correo es único: no se crean dos cuentas con el mismo correo.
- La contraseña tiene entre 8 y 72 caracteres (72 es el límite de BCrypt) y se guarda siempre con hash.
- Quien se registra queda con el rol `CLIENTE`. Los roles `TAQUILLA` y `ADMIN` no se pueden pedir desde el registro.
- Si el correo o la contraseña fallan en el login, el mensaje es el mismo («Correo o contraseña incorrectos»): no se revela cuál de los dos estaba mal.

**Eventos**

- Nombre, lugar y fecha son obligatorios; el nombre tiene máximo 80 caracteres y la descripción, 500.
- La fecha debe ser futura.
- El precio puede ser `0` (evento gratuito), pero no negativo.
- El aforo debe ser mayor que cero, y al cambiar un evento no puede quedar por debajo de las boletas ya vendidas.
- Un evento con boletas vendidas no se puede eliminar.

**Boletas**

- Solo se compra para un evento que existe y que no ha pasado.
- No se venden más boletas que el aforo.
- La boleta queda siempre a nombre de quien compra (el correo del token); nadie puede comprar ni consultar a nombre de otra persona.
- Cada boleta tiene un código único.
- Una boleta se valida una sola vez, y solo la taquilla puede hacerlo.

---

## Errores

Todos los errores tienen la misma forma:

```json
{
  "status": 400,
  "mensaje": "Hay datos inválidos en la solicitud",
  "campos": {
    "aforo": "El aforo debe ser mayor que cero",
    "fecha": "La fecha debe ser futura"
  }
}
```

| Código | Cuándo |
|---|---|
| `400` | Datos inválidos (`campos` dice cuáles), JSON mal escrito, un valor con el tipo equivocado en la URL o una regla del negocio que no se cumple |
| `401` | No se sabe quién llama: no hay token, venció o fue alterado; o el correo o la contraseña del login son incorrectos |
| `403` | Se sabe quién llama, pero su rol no tiene permiso para esa ruta |
| `404` | Lo que pide la URL no existe (un evento o una boleta) |

---

## Estructura del proyecto

```text
src/main/java/co/boleteriacentral/boleteria_api/
├── BoleteriaApiApplication.java   ← punto de arranque
├── config/
│   ├── SecurityConfig.java        ← la portería: rutas por rol, token, BCrypt, respuestas 401 y 403
│   ├── DatosIniciales.java        ← crea al administrador y a la taquilla al arrancar
│   └── OpenApiConfig.java         ← título de Swagger y botón Authorize (Bearer JWT)
├── controller/                    ← reciben HTTP y responden; no tienen reglas del negocio
│   ├── AuthController.java        ← registro y login
│   ├── UsuarioController.java     ← «quién soy»
│   ├── EventoController.java
│   └── BoletaController.java
├── dto/                           ← lo que entra y lo que sale (records)
│   ├── RegistroRequest.java · LoginRequest.java
│   ├── TokenResponse.java · UsuarioResponse.java
│   ├── EventoRequest.java · EventoResponse.java
│   ├── CompraRequest.java · BoletaResponse.java
│   └── ErrorResponse.java
├── exception/                     ← excepciones propias y un manejador global
│   ├── RecursoNoEncontradoException.java       → 404
│   ├── ReglaDeNegocioException.java            → 400
│   ├── CredencialesInvalidasException.java     → 401
│   └── ManejadorDeErrores.java
├── model/                         ← entidades JPA (tablas)
│   ├── Rol.java                   ← enum: CLIENTE, TAQUILLA, ADMIN
│   ├── Usuario.java
│   ├── Evento.java
│   └── Boleta.java
├── repository/                    ← acceso a datos (Spring Data JPA)
│   ├── UsuarioRepository.java
│   ├── EventoRepository.java
│   └── BoletaRepository.java
└── service/                       ← reglas del negocio
    ├── AuthService.java           ← registrar, iniciar sesión, buscar una cuenta
    ├── TokenService.java          ← fabrica el token
    ├── EventoService.java
    └── BoletaService.java
```

El recorrido de una petición ahora pasa primero por la portería:

```text
HTTP → SecurityConfig (¿token válido? ¿rol permitido?) → Controller → Service → Repository → PostgreSQL
              │ no sé quién eres → 401
              │ sé quién eres, no puedes → 403
              ↑ DTO de entrada (validado con @Valid)
              ↓ DTO de salida
```

---

## Decisiones de diseño

- **Las entidades nunca salen de la API.** Los controladores reciben y devuelven `record` (`EventoRequest`, `EventoResponse`…). `UsuarioResponse` no incluye la contraseña, ni siquiera cifrada.
- **Las reglas del negocio viven en los servicios.** El controlador solo traduce HTTP; si mañana la API también se usa desde otro lado, las reglas no se duplican.
- **Validación en dos niveles.** Las anotaciones del DTO revisan la forma de los datos (vacío, negativo, en el pasado). El servicio revisa lo que depende de la base (aforo, boletas vendidas, boleta ya usada, correo repetido).
- **Un solo manejador de errores.** Ningún controlador tiene `try/catch`: las excepciones viajan hasta `ManejadorDeErrores`. Los `401` y `403` que decide la portería salen con la misma forma.
- **Inyección por constructor.** Todas las dependencias son `final` y llegan por el constructor.
- **Autenticación sin sesión (`STATELESS`).** El servidor no recuerda a nadie: cada petición trae su token y se valida de nuevo. Por eso se desactiva CSRF, que protege sesiones con cookies.
- **Las contraseñas se guardan con BCrypt.** Un hash con sal que no se puede revertir; el login compara con `matches`, nunca descifra.
- **Roles con `enum`.** `Rol` tiene tres valores cerrados y se guarda como texto (`EnumType.STRING`), así reordenar el enum no corrompe la base.
- **El rol viaja en el token (claim `rol`).** La portería lo convierte en `ROLE_<rol>`, que es lo que busca `hasRole(...)`.
- **El dueño sale del token, no del cuerpo.** Comprar y consultar boletas usan el correo del token (`sub`); no existe ningún parámetro con el que pedir las de otra persona.
- **El registro nunca crea personal.** Siempre `CLIENTE`; `ADMIN` y `TAQUILLA` los crea `DatosIniciales`.
- **Mensaje único en el login.** Un correo inexistente y una contraseña equivocada responden lo mismo, para no ayudar a adivinar qué cuentas existen.
- **`disponibles` no se guarda: se calcula.** Contar las boletas vendidas evita tener dos datos que se puedan contradecir.
- **El código de la boleta es un UUID.** Es imposible de adivinar, a diferencia de un número consecutivo.

---

## Probar con Swagger: un recorrido

**Con las cuentas**

1. `POST /api/auth/registro` con `laura@correo.co` → `201`, con `"rol": "CLIENTE"`.
2. Repite el mismo registro → `400`: ya existe una cuenta con ese correo.
3. `POST /api/auth/login` con una contraseña equivocada → `401`.
4. `POST /api/auth/login` con la correcta → `200` con el `token`. Pégalo en **Authorize**.
5. `GET /api/usuarios/yo` → tu cuenta.

**Comprueba la portería**

| # | Hazlo con… | Petición | Esperado |
|---|---|---|---|
| 1 | Sin token | `GET /api/eventos` | `200` |
| 2 | Sin token | `POST /api/eventos` | `401` |
| 3 | Token de Laura (`CLIENTE`) | `POST /api/eventos` | `403` |
| 4 | Token de `admin@boleteria.co` | `POST /api/eventos` con `"aforo": 2` | `201` |
| 5 | Token de Laura | `POST /api/boletas` con `{"eventoId": 1}` | `201`, a nombre de Laura |
| 6 | Token de Laura | `GET /api/boletas` | `200`, solo las de Laura |
| 7 | Token de otra cliente | `GET /api/boletas` | `200`, sin las de Laura |
| 8 | Token de Laura | `POST /api/boletas/{codigo}/validar` | `403` |
| 9 | Token de `taquilla@boleteria.co` | `POST /api/boletas/{codigo}/validar` | `200`, `"usada": true` |
| 10 | Token de `taquilla@boleteria.co` | Repetir la validación | `400`, ya se usó |
| 11 | Token de `admin@boleteria.co` | `DELETE /api/eventos/1` | `400`, ya tiene boletas vendidas |
| 12 | Token de Laura | `POST /api/boletas` con `{"eventoId": 1}` en un evento ya lleno | `400`, no quedan boletas |

**Y un par de pruebas más**

- Cambia una letra del token y llama a `GET /api/usuarios/yo` → `401` (la firma ya no coincide).
- Espera a que venza el token (`jwt.minutos`) o baja ese valor a `1` y vuelve a probar → `401`.
