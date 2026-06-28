import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface QrResult { content: string; pngBase64: string; }

/** Generación de QR (sede / colección) — backend ZXing. */
@Injectable({ providedIn: 'root' })
export class QrService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/branding/qr`;

  forCollection(showroomId: string, collectionId: string) {
    return this.http.get<QrResult>(`${this.base}/collection`, { params: { showroomId, collectionId } });
  }
  forShowroom(showroomId: string) {
    return this.http.get<QrResult>(`${this.base}/showroom/${showroomId}`);
  }

  /** Abre una ventana con el QR para imprimir. */
  print(pngBase64: string, title: string): void {
    const w = window.open('', '_blank', 'width=420,height=520');
    if (!w) return;
    w.document.write(`<html><head><title>${title}</title></head>
      <body style="display:flex;flex-direction:column;align-items:center;justify-content:center;height:100vh;margin:0;font-family:sans-serif;">
      <h3 style="margin:0 0 16px;">${title}</h3>
      <img src="data:image/png;base64,${pngBase64}" style="width:300px;height:300px;" />
      <script>window.onload=()=>{window.print();}<\/script></body></html>`);
    w.document.close();
  }
}
