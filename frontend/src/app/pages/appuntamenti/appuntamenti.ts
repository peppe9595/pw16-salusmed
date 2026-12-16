import { CurrencyPipe, DatePipe, NgFor, NgIf } from '@angular/common';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, messaggioErrore } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Appuntamento, Referto, StatoAppuntamento } from '../../core/models';
import { RefertoModale } from '../../shared/referto-modale/referto-modale';
import { StatoBadge } from '../../shared/stato-badge/stato-badge';

type Vista = 'prossimi' | 'passati' | 'tutti';

@Component({
  selector: 'app-appuntamenti',
  imports: [NgFor, NgIf, DatePipe, CurrencyPipe, RouterLink, StatoBadge, RefertoModale],
  templateUrl: './appuntamenti.html',
  styleUrl: './appuntamenti.css',
})
export class AppuntamentiPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  readonly nuovo = input<string>();

  ruolo = this.auth.ruolo;
  appuntamenti = signal<Appuntamento[]>([]);
  vista = signal<Vista>('prossimi');
  messaggio = signal<{ testo: string; errore: boolean; refertoId?: number } | null>(null);

  daRefertare = signal<Appuntamento | null>(null);

  protected readonly titolo = computed(() =>
    this.ruolo() === 'MEDICO' ? 'La mia agenda' : this.ruolo() === 'ADMIN' ? 'Tutti gli appuntamenti' : 'I miei appuntamenti',
  );

  protected readonly filtrati = computed(() => {
    const adesso = Date.now();
    const lista = this.appuntamenti();
    switch (this.vista()) {
      case 'prossimi':
        return lista
          .filter(
            (app) =>
              new Date(app.dataOraFine).getTime() >= adesso ||
              app.stato === 'CONFERMATO',
          )
          .sort((primo, secondo) => primo.dataOraInizio.localeCompare(secondo.dataOraInizio));
      case 'passati':
        return lista
          .filter((app) => new Date(app.dataOraFine).getTime() < adesso)
          .sort((primo, secondo) => secondo.dataOraInizio.localeCompare(primo.dataOraInizio));
      default:
        return lista;
    }
  });

  ngOnInit(): void {
    this.carica();
  }

  private carica(): void {
    this.api.appuntamenti().subscribe((elenco) => this.appuntamenti.set(elenco));
  }

  protected puo(app: Appuntamento, stato: StatoAppuntamento): boolean {
    return app.transizioniAmmesse.includes(stato);
  }

  protected iniziato(app: Appuntamento): boolean {
    return new Date(app.dataOraInizio).getTime() <= Date.now();
  }

  protected cambia(app: Appuntamento, stato: StatoAppuntamento, motivo?: string): void {
    this.api.cambiaStato(app.id, stato, motivo).subscribe({
      next: (agg) => {
        this.appuntamenti.update((elenco) => elenco.map((app) => (app.id === agg.id ? agg : app)));
        const quando = new Date(agg.dataOraInizio).toLocaleString('it-IT', { dateStyle: 'medium', timeStyle: 'short' });
        this.messaggio.set({ testo: `Appuntamento del ${quando} di ${agg.pazienteNome}: ${agg.stato.toLowerCase()}`, errore: false });
      },
      error: (err) => this.messaggio.set({ testo: messaggioErrore(err), errore: true }),
    });
  }

  protected refertoEmesso(referto: Referto): void {
    this.daRefertare.set(null);
    this.appuntamenti.update((elenco) =>
      elenco.map((app) => (app.id === referto.appuntamentoId ? { ...app, stato: 'COMPLETATO', transizioniAmmesse: [], refertoId: referto.id } : app)),
    );
    this.messaggio.set({
      testo: `Visita completata: referto ${referto.codice} emesso per ${referto.pazienteNome}`,
      errore: false,
      refertoId: referto.id,
    });
  }

  protected annulla(app: Appuntamento): void {
    const motivo = prompt('Motivo dell’annullamento (facoltativo):');
    if (motivo === null) {
      return;
    }
    this.cambia(app, 'ANNULLATO', motivo || undefined);
  }
}
