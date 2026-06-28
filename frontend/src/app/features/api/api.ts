import { Component, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { ModuleStateService } from '../../core/module/module-state.service';

interface Endpoint {
  method: 'GET' | 'POST' | 'PUT' | 'DELETE';
  path: string;
  description: string;
  params?: string;
}

interface EndpointGroup {
  label: string;
  icon: string;
  endpoints: Endpoint[];
}

/** API de integraciones: documentación de los endpoints públicos para herramientas externas. */
@Component({
  selector: 'app-api',
  standalone: true,
  templateUrl: './api.html',
  styleUrls: ['../_shared.scss', './api.scss'],
})
export class ApiPage {
  readonly moduleState = inject(ModuleStateService);
  readonly baseUrl = environment.apiBaseUrl + '/public';

  readonly groups: EndpointGroup[] = [
    {
      label: 'Sedes',
      icon: 'store',
      endpoints: [
        { method: 'GET', path: '/showrooms', description: 'Lista todas las sedes activas' },
        { method: 'GET', path: '/showrooms/{showroomId}', description: 'Detalle de una sede y su identificador' },
      ],
    },
    {
      label: 'Visitas',
      icon: 'receipt_long',
      endpoints: [
        { method: 'GET', path: '/showrooms/{showroomId}/visits', description: 'Lista todas las visitas de una sede' },
        { method: 'GET', path: '/visits/{visitId}', description: 'Detalle completo de una visita' },
      ],
    },
    {
      label: 'Leads',
      icon: 'local_fire_department',
      endpoints: [
        { method: 'GET', path: '/showrooms/{showroomId}/leads', description: 'Visitas con lead score alto', params: 'minScore (default: 50)' },
      ],
    },
    {
      label: 'Informes',
      icon: 'description',
      endpoints: [
        { method: 'GET', path: '/visits/{visitId}/report', description: 'Datos del informe generado para una visita' },
      ],
    },
    {
      label: 'Colecciones',
      icon: 'grid_view',
      endpoints: [
        { method: 'GET', path: '/collections', description: 'Catálogo completo de colecciones activas' },
        { method: 'GET', path: '/showrooms/{showroomId}/collections', description: 'Colecciones disponibles en una sede concreta' },
      ],
    },
    {
      label: 'Analítica',
      icon: 'insights',
      endpoints: [
        { method: 'GET', path: '/showrooms/{showroomId}/analytics/dashboard', description: 'Resumen: visitantes hoy, activos, hot leads y conversión' },
        { method: 'GET', path: '/showrooms/{showroomId}/analytics/funnel', description: 'Embudo de conversión por etapas' },
        { method: 'GET', path: '/showrooms/{showroomId}/analytics/audience', description: 'Distribución de perfiles de audiencia' },
        { method: 'GET', path: '/showrooms/{showroomId}/analytics/top-collections', description: 'Top colecciones por Interest Score', params: 'limit (default: 10)' },
      ],
    },
  ];
}
