# Showroom Intelligence — App del visitante (Ionic + Angular 20)

App móvil que consume el backend. Se tiñe con la **marca white-label** del cliente
(`GET /branding`) y guía la visita: acceso, encuesta, escaneo QR, ficha de colección,
recorrido/mapa, objetivos e informe IA.

> Entrega 1 de 6 — Fundación + tema white-label + cliente de API. Las siguientes
> entregas añaden acceso a visita, encuesta, QR/ficha, recorrido/objetivos e informe+PDF.

## Requisitos
- Node 20+, y el **backend corriendo** en `http://localhost:8080` (perfil local/H2).

## Arrancar
```bash
cd frontend-app
npm install
npm start        # http://localhost:4200
```

El `environment.ts` apunta a `http://localhost:8080/api/v1`. Al abrir, la app llama a
`/branding` y aplica el color corporativo (por defecto cobalto `#3B6CFF`).

## Arquitectura
- **Angular 20 standalone + Ionic 8**, signals, `inject()`, rutas lazy.
- `core/brand.service.ts` — carga la marca y la aplica como variables CSS `--brand-*`.
- `core/api.service.ts` — cliente REST (QR, encuesta, visitas, colecciones, mapa, gamificación, informe).
- Tema en `global.scss` con variables white-label; SCSS + BEM por pantalla.
