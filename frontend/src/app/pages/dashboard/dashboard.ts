import { CurrencyPipe, DecimalPipe, NgFor, NgIf } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, messaggioErrore } from '../../core/api.service';
import { Dashboard, Voce } from '../../core/models';

@Component({
  selector: 'app-dashboard',
  imports: [NgFor, NgIf, CurrencyPipe, DecimalPipe, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class DashboardPage implements OnInit {
  api = inject(ApiService);
  dati = signal<Dashboard | null>(null);
  errore = signal<string | null>(null);
  da = '';
  al = '';

  maxMensile = computed(() => this.max(this.dati()?.ricaviMensili ?? []));

  ngOnInit(): void {
    this.carica();
  }

  protected carica(): void {
    this.errore.set(null);
    this.api.dashboard(this.da || undefined, this.al || undefined).subscribe({
      next: (dati) => {
        this.dati.set(dati);
        this.da = dati.da;
        this.al = dati.a;
      },
      error: (err) => this.errore.set(messaggioErrore(err)),
    });
  }

  protected max(voci: Voce[]): number {
    return Math.max(1, ...voci.map((voce) => Number(voce.valore)));
  }

  protected perc(voce: Voce, max: number): number {
    return (Number(voce.valore) / max) * 100;
  }
}
