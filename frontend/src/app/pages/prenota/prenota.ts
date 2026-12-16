import { CurrencyPipe, DatePipe, NgFor, NgIf } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, messaggioErrore } from '../../core/api.service';
import { Medico, Prestazione, Slot, Specialita } from '../../core/models';

@Component({
  selector: 'app-prenota',
  imports: [NgFor, NgIf, FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './prenota.html',
  styleUrl: './prenota.css',
})
export class PrenotaPage {
  api = inject(ApiService);
  router = inject(Router);

  oggi = new Date().toISOString().slice(0, 10);
  elencoSpecialita = toSignal(this.api.specialita(), { initialValue: [] as Specialita[] });

  specialita = signal<Specialita | null>(null);
  prestazioni = signal<Prestazione[]>([]);
  prestazione = signal<Prestazione | null>(null);
  medici = signal<Medico[]>([]);
  medico = signal<Medico | null>(null);
  data = signal<string>('');
  slots = signal<Slot[]>([]);
  slot = signal<Slot | null>(null);
  caricamentoSlot = signal(false);
  invio = signal(false);
  errore = signal<string | null>(null);
  note = '';

  riepilogo = computed(() => {
    const prestazione = this.prestazione();
    const medico = this.medico();
    const slot = this.slot();
    return prestazione && medico && slot ? { prestazione, medico, slot } : null;
  });

  protected scegliSpecialita(spec: Specialita): void {
    this.specialita.set(spec);
    this.prestazione.set(null);
    this.medico.set(null);
    this.resetSlot();
    this.api.prestazioni(spec.id).subscribe((elenco) => this.prestazioni.set(elenco));
    this.api.medici(spec.id).subscribe((elenco) => this.medici.set(elenco));
  }

  protected scegliPrestazione(prest: Prestazione): void {
    this.prestazione.set(prest);
    this.caricaSlot();
  }

  protected scegliMedico(id: number): void {
    this.medico.set(this.medici().find((medico) => medico.id === id) ?? null);
    this.caricaSlot();
  }

  protected scegliData(data: string): void {
    this.data.set(data);
    this.caricaSlot();
  }

  private resetSlot(): void {
    this.slot.set(null);
    this.slots.set([]);
  }

  private caricaSlot(): void {
    this.resetSlot();
    const medico = this.medico();
    const prest = this.prestazione();
    const data = this.data();
    if (!medico || !prest || !data) {
      return;
    }
    this.caricamentoSlot.set(true);
    this.api.disponibilita(medico.id, prest.id, data).subscribe({
      next: (elenco) => {
        this.slots.set(elenco);
        this.caricamentoSlot.set(false);
      },
      error: (err) => {
        this.errore.set(messaggioErrore(err));
        this.caricamentoSlot.set(false);
      },
    });
  }

  protected conferma(): void {
    const riepilogo = this.riepilogo();
    if (!riepilogo) {
      return;
    }
    this.invio.set(true);
    this.errore.set(null);
    this.api
      .prenota({
        medicoId: riepilogo.medico.id,
        prestazioneId: riepilogo.prestazione.id,
        dataOraInizio: riepilogo.slot.inizio,
        note: this.note || undefined,
      })
      .subscribe({
        next: (app) => this.router.navigate(['/appuntamenti'], { queryParams: { nuovo: app.id } }),
        error: (err) => {
          this.errore.set(messaggioErrore(err));
          this.invio.set(false);
          this.caricaSlot();
        },
      });
  }
}
