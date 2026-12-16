import { DatePipe, NgIf } from '@angular/common';
import { Component, HostListener, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService, messaggioErrore } from '../../core/api.service';
import { Appuntamento, Referto } from '../../core/models';

@Component({
  selector: 'app-referto-modale',
  imports: [NgIf, ReactiveFormsModule, DatePipe],
  templateUrl: './referto-modale.html',
  styleUrl: './referto-modale.css',
})
export class RefertoModale {
  private readonly api = inject(ApiService);

  readonly app = input.required<Appuntamento>();

  readonly chiusa = output<void>();
  
  readonly emesso = output<Referto>();

  protected readonly errore = signal<string | null>(null);
  protected readonly invio = signal(false);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    diagnosi: ['', [Validators.required, Validators.maxLength(4000)]],
    terapia: ['', Validators.maxLength(4000)],
    note: ['', Validators.maxLength(1000)],
  });

  @HostListener('document:keydown.escape')
  protected chiudi(): void {
    if (!this.invio()) {
      this.chiusa.emit();
    }
  }

  protected invia(): void {
    const { diagnosi, terapia, note } = this.form.getRawValue();
    this.invio.set(true);
    this.errore.set(null);
    this.api.emettiReferto(this.app().id, diagnosi, terapia || undefined, note || undefined).subscribe({
      next: (referto) => this.emesso.emit(referto),
      error: (err) => {
        this.errore.set(messaggioErrore(err));
        this.invio.set(false);
      },
    });
  }
}
