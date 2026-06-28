# Showroom Intelligence — Backend

API del backend, **Spring Boot 3.3 / Java 21**, con **arquitectura hexagonal**, **JWT**, **OpenAPI** y testing con **JUnit 5 + Mockito**.

> Entrega 1 de N — Fundación + Autenticación. Las siguientes entregas añaden showrooms, colecciones, visitas, leads e informe IA.

---

## Requisitos

- **JDK 21**
- **Maven 3.9+** (o el Maven embebido de IntelliJ)
- *(Opcional)* Docker, solo para usar PostgreSQL

## Arrancar en local (al instante, con H2)

El perfil por defecto es `local` y usa una base de datos **H2 en memoria** — no hay que instalar nada.

```bash
cd backend
mvn spring-boot:run
```

O desde **IntelliJ**: abre la carpeta `backend` como proyecto Maven y ejecuta la clase
`ShowroomIntelligenceApplication`.

Al arrancar se crea un usuario administrador de prueba:

| Email                 | Contraseña |
|-----------------------|------------|
| `admin@marvella.com`  | `admin123` |

## Probar la autenticación

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Consola H2:** http://localhost:8080/h2-console  (JDBC URL `jdbc:h2:mem:showroom`, user `sa`, sin contraseña)

Login por cURL:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@marvella.com","password":"admin123"}'
```

Respuesta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresInSeconds": 28800,
  "user": { "email": "admin@marvella.com", "fullName": "Elena Ruiz", "role": "ADMIN" }
}
```

Usa el token en las llamadas protegidas:

```bash
curl http://localhost:8080/api/v1/... -H "Authorization: Bearer <token>"
```

En Swagger UI: botón **Authorize** → pega el token.

## Usar PostgreSQL

```bash
docker compose up -d
SPRING_PROFILES_ACTIVE=postgres mvn spring-boot:run
```

## Tests

```bash
mvn test
```

---

## Arquitectura hexagonal

Cada contexto (`auth`, y los próximos `showroom`, `collection`, `visit`...) sigue la misma estructura:

```
auth/
├── domain/
│   ├── model/            # modelo de dominio puro (User, Role) — sin anotaciones de infra
│   └── port/
│       ├── in/           # puertos de entrada  (AuthenticateUseCase)
│       └── out/          # puertos de salida   (UserRepository, PasswordHasher, TokenProvider)
├── application/          # casos de uso (AuthService) — orquesta puertos
└── infrastructure/
    ├── in/web/           # adaptador de entrada REST (AuthController)
    ├── out/persistence/  # adaptador JPA (UserPersistenceAdapter + entidad)
    ├── out/security/     # adaptadores BCrypt y JWT
    └── security/         # SecurityConfig + JwtAuthenticationFilter
```

**Idea clave:** el dominio no conoce JPA, Spring Security ni el proveedor de IA. Todo eso son
adaptadores enchufados a puertos, así que se sustituyen sin tocar la lógica de negocio.

## Convenciones

- **Seguridad:** JWT (Bearer) en todos los endpoints **salvo** `POST /api/v1/auth/login`.
- **OpenAPI:** contrato como fuente de verdad; desde él se generará el cliente TypeScript del frontend.
- **Testing:** unitario del dominio con Mockito; el aislamiento hexagonal lo hace testeable sin infraestructura.
