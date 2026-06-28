# Showroom Intelligence — Backoffice (Angular 20)

Frontend del backoffice. **Angular 20** standalone, **signals**, **guards** e **interceptores** funcionales, **SCSS con BEM**. Consume el backend Spring Boot.

> Entrega 1 de N — Fundación + Autenticación. Las siguientes añaden dashboard, visitantes/leads, colecciones, etc.

## Requisitos
- **Node 20+** y **npm**
- El **backend** corriendo en `http://localhost:8080` (perfil local con H2 basta)

## Arrancar
```bash
cd frontend-backoffice
npm install
npm start
```
Abre **http://localhost:4200**. Login de prueba (seed del backend): `admin@marvella.com` / `admin123`.

> La base del API se configura en `src/environments/environment.ts` (`apiBaseUrl`).

## Qué incluye esta entrega
- Proyecto Angular 20 (build con `@angular/build`, standalone, sin NgModules).
- **AuthService** con **signals** (`user`, `isAuthenticated`, `role`), persistencia en localStorage.
- **authInterceptor**: inyecta el JWT y gestiona el 401 (cierra sesión → login).
- **authGuard / roleGuard**: protección de rutas y por rol.
- **Login** funcional contra `POST /auth/login`.
- **Shell**: barra lateral con navegación filtrada por rol + logout.
- **Dashboard** inicial.

## Estructura (convenciones)
```
src/app/
├── core/
│   ├── auth/        # auth.service (signals), interceptor, guards
│   └── models/      # interfaces tipadas (espejo del contrato OpenAPI)
├── layout/shell/    # barra lateral + outlet
└── features/        # login, dashboard, … (una carpeta por vista, lazy)
```

**Convenciones:** componentes standalone, `signal()`/`computed()` para estado, control de flujo `@if`/`@for`, `inject()`, guards/interceptores funcionales, y SCSS por componente con nomenclatura BEM (`bloque__elemento--modificador`).
