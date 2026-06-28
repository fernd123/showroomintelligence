import { HttpInterceptorFn } from '@angular/common/http';

/** Inserta el token de visita (si existe) en las llamadas; pass-through simple. */
export const brandInterceptor: HttpInterceptorFn = (req, next) => next(req);
