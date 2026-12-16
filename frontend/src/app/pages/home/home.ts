import { CurrencyPipe, NgFor, NgIf } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-home',
  imports: [NgFor, NgIf, RouterLink, CurrencyPipe],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class HomePage {
  api = inject(ApiService);
  auth = inject(AuthService);

  specialita = toSignal(this.api.specialita(), { initialValue: [] });
  medici = toSignal(this.api.medici(), { initialValue: [] });
  prestazioni = toSignal(this.api.prestazioni(), { initialValue: [] });
  filtro = signal<number | null>(null);

  prestazioniFiltrate = computed(() => {
    const filtro = this.filtro();
    return filtro === null ? this.prestazioni() : this.prestazioni().filter((prest) => prest.specialitaId === filtro);
  });
}
