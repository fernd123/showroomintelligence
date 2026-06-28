import { Component, signal, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService, Branding as BrandingModel } from '../../core/admin/admin.service';

/** Marca white-label: logo, fondo, color corporativo e idioma. */
@Component({
  selector: 'app-branding',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './branding.html',
  styleUrls: ['../_shared.scss', './branding.scss'],
})
export class Branding implements OnInit {
  private readonly admin = inject(AdminService);
  readonly model = signal<BrandingModel | null>(null);
  readonly saved = signal(false);

  readonly swatches = ['#3B6CFF', '#E5484D', '#1F8A5B', '#7C3AED', '#F76808', '#0EA5E9'];
  readonly bgSwatches = ['#0F0F11', '#FFFFFF', '#1A1D24', '#F6F7F9', '#101826'];
  readonly textSwatches = ['#FFFFFF', '#0F0F11', '#1A1D24', '#E8ECF3'];

  ngOnInit(): void {
    this.admin.branding().subscribe((b) => this.model.set(b));
  }

  setColor(color: string): void {
    const m = this.model();
    if (m) this.model.set({ ...m, primaryColor: color });
  }

  /** Lee un fichero (logo o fondo) como data-URI y lo guarda en el campo indicado. */
  upload(ev: Event, key: 'logoUrl' | 'backgroundUrl'): void {
    const input = ev.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => this.patch(key, reader.result as string);
    reader.readAsDataURL(file);
  }

  patch<K extends keyof BrandingModel>(key: K, value: BrandingModel[K]): void {
    const m = this.model();
    if (m) this.model.set({ ...m, [key]: value });
  }

  save(): void {
    const m = this.model();
    if (!m) return;
    this.admin.updateBranding(m).subscribe(() => {
      this.saved.set(true);
      setTimeout(() => this.saved.set(false), 2000);
    });
  }
}
