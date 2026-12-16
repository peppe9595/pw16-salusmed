import { DatePipe, NgIf } from '@angular/common';
import { Component, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService, messaggioErrore } from '../../core/api.service';
import { Referto } from '../../core/models';

@Component({
  selector: 'app-referto-dettaglio',
  imports: [NgIf, DatePipe, RouterLink],
  templateUrl: './referto-dettaglio.html',
  styleUrl: './referto-dettaglio.css',
})
export class RefertoDettaglioPage implements OnInit {
  api = inject(ApiService);
  id = input.required<string>();
  referto = signal<Referto | null>(null);
  errore = signal<string | null>(null);

  ngOnInit(): void {
    this.api.referto(+this.id()).subscribe({
      next: (referto) => this.referto.set(referto),
      error: (err) => this.errore.set(messaggioErrore(err)),
    });
  }

  protected stampa(): void {
    window.print();
  }
}
