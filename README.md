# Pichincha Challenge

API de conversión de monedas implementada como dos microservicios reactivos en Spring Boot 3 (WebFlux).

## Arquitectura

```
┌──────────┐   JWT    ┌─────────────────┐   REST    ┌────────────────┐   R2DBC   ┌────────────┐
│ Cliente  │ ───────► │  experience     │ ────────► │  support       │ ────────► │ PostgreSQL │
│ (Postman)│          │  :8080 (BFF)    │           │  :8081 (datos) │           │  :5432     │
└──────────┘          └────────┬────────┘           └────────────────┘           └────────────┘
                               │
                               ▼
                       https://gorest.co.in
                       (valida usuario, obtiene nombre)
```

### `experience` — API de experiencia (puerto 8080)

API pública orientada al cliente. Responsabilidades:

- **Autenticación JWT** — emite tokens HS256 vía `POST /auth/login`.
- **Validación de usuario** — antes de cada conversión, llama a `gorest.co.in` para verificar que el usuario existe y obtener su nombre real.
- **Integración con servicio interno** — invoca al servicio `support` para resolver la tasa de cambio y registrar la auditoría.

### `support` — API de soporte (puerto 8081)

API interna, no expuesta al cliente. Responsabilidades:

- CRUD de tipos de cambio (`exchange_rate`).
- Cálculo de la conversión y persistencia de la auditoría funcional (`exchange_audit`).
- Acceso reactivo a PostgreSQL vía R2DBC.

### Flujo de una conversión

1. Cliente hace `POST /auth/login` con `{username, password}` → recibe JWT con el `gorestUserId` del usuario en sesión como claim.
2. Cliente hace `POST /exchange-rates/convert` enviando `Authorization: Bearer <token>`.
3. `experience` extrae el `gorestUserId` del JWT y consulta `gorest.co.in` para obtener el nombre.
4. `experience` llama a `support /exchange-rates/convert` con el nombre del usuario.
5. `support` busca la tasa, calcula la conversión y graba la auditoría.
6. La respuesta vuelve al cliente.

## Requisitos

- Java 17
- Docker + Docker Compose (para PostgreSQL)

## Cómo levantar el entorno

Desde la raíz del repositorio:

```bash
# 1. Base de datos
docker compose up -d

# 2. API de soporte (puerto 8081)
cd support && ./mvnw spring-boot:run

# 3. API de experiencia (puerto 8080) — en otra terminal
cd experience && ./mvnw spring-boot:run
```

Servicios disponibles tras el arranque:

| URL                              | Descripción                       |
|----------------------------------|-----------------------------------|
| http://localhost:8080            | experience API (cliente la usa)   |
| http://localhost:8080/swagger    | Swagger UI de experience          |
| http://localhost:8081            | support API (interna)             |
| http://localhost:8081/swagger    | Swagger UI de support             |
| http://localhost:8090            | Adminer (admin de PostgreSQL)     |

## Probar la API con Postman

En la raíz del repositorio está la colección **`Pichincha Challenge.postman_collection.json`**. Impórtala en Postman:

1. Abre Postman → **Import** → selecciona el archivo `.json`.
2. Ejecuta primero el request **Login** — guarda automáticamente el JWT en la variable de colección `{{token}}`.
3. Luego ejecuta **Convert currency** — usa el token automáticamente como Bearer.

Credenciales por defecto (definidas en `experience/src/main/resources/application.properties`):

```
username: client
password: client123
```

### Sembrar una tasa de cambio antes de convertir

`experience` solo expone `/auth/login` y `/exchange-rates/convert`. Para cargar tasas hay que llamar directo a `support`:

```bash
curl -X POST http://localhost:8081/exchange-rates \
  -H 'Content-Type: application/json' \
  -d '{"sourceCurrency":"USD","targetCurrency":"PEN","rate":3.75}'
```

Después ya puedes probar el endpoint `Convert currency` desde Postman.

## Configuración relevante

Archivo `experience/src/main/resources/application.properties`:

| Propiedad                       | Significado                                                    |
|---------------------------------|----------------------------------------------------------------|
| `support.base-url`              | URL del servicio `support`                                     |
| `gorest.base-url`               | Endpoint público de gorest                                     |
| `spring.security.user.name/password` | Credenciales del único usuario en memoria                 |
| `app.session.gorest-user-id`    | ID de gorest asociado a la sesión del usuario                  |
| `jwt.secret`                    | Clave HMAC para firmar/validar los JWT                         |
| `jwt.expiration-minutes`        | Vigencia del token                                             |

> **Nota:** gorest rota sus usuarios públicos. Si `app.session.gorest-user-id` deja de existir, busca uno actual con `curl 'https://gorest.co.in/public/v2/users?per_page=1'` y actualiza el valor.
