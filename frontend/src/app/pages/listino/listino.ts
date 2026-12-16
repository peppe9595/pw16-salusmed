import { CurrencyPipe, NgFor, NgIf } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService, messaggioErrore } from '../../core/api.service';
import { Prestazione, Specialita } from '../../core/models';

@Component({
  selector: 'app-listino',
  imports: [NgFor, NgIf, ReactiveFormsModule, CurrencyPipe],
  templateUrl: './listino.html',
  styleUrl: './listino.css',
})
export class ListinoPage implements OnInit {
  api = inject(ApiService);
  specialita = toSignal(this.api.specialita(), { initialValue: [] as Specialita[] });
  prestazioni = signal<Prestazione[]>([]);
  inModifica = signal<Prestazione | null | undefined>(undefined);
  messaggio = signal<{ testo: string; errore: boolean } | null>(null);

  form = inject(FormBuilder).nonNullable.group({
    nome: ['', Validators.required],
    descrizione: [''],
    specialitaId: [1, Validators.required],
    durataMinuti: [30, [Validators.required, Validators.min(10), Validators.max(240)]],
    prezzo: [0, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.carica();
  }

  private carica(): void {
    this.api.prestazioni().subscribe((prest) => this.prestazioni.set(prest));
  }

  protected nuova(): void {
    this.form.reset({ nome: '', descrizione: '', specialitaId: this.specialita()[0]?.id ?? 1, durataMinuti: 30, prezzo: 0 });
    this.inModifica.set(null);
  }

  protected modifica(prest: Prestazione): void {
    this.form.setValue({
      nome: prest.nome,
      descrizione: prest.descrizione ?? '',
      specialitaId: prest.specialitaId,
      durataMinuti: prest.durataMinuti,
      prezzo: prest.prezzo,
    });
    this.inModifica.set(prest);
  }

  protected salva(): void {
    const valori = this.form.getRawValue();
    const req = { ...valori, specialitaId: Number(valori.specialitaId), durataMinuti: Number(valori.durataMinuti), prezzo: Number(valori.prezzo) };
    const corrente = this.inModifica();
    const chiamata = corrente ? this.api.aggiornaPrestazione(corrente.id, req) : this.api.creaPrestazione(req);
    chiamata.subscribe({
      next: (prest) => {
        this.messaggio.set({ testo: `Prestazione "${prest.nome}" salvata`, errore: false });
        this.inModifica.set(undefined);
        this.carica();
      },
      error: (err) => this.messaggio.set({ testo: messaggioErrore(err), errore: true }),
    });
  }

  protected elimina(prest: Prestazione): void {
    if (!confirm(`Rimuovere "${prest.nome}" dal listino? Lo storico degli appuntamenti resta invariato.`)) {
      return;
    }
    this.api.eliminaPrestazione(prest.id).subscribe({
      next: () => {
        this.messaggio.set({ testo: `"${prest.nome}" rimossa dal listino`, errore: false });
        this.carica();
      },
      error: (err) => this.messaggio.set({ testo: messaggioErrore(err), errore: true }),
    });
  }
}
