import { Component, computed, input } from '@angular/core';
import { StatoAppuntamento } from '../../core/models';

const ETICHETTE: Record<StatoAppuntamento, string> = {
  PRENOTATO: 'Prenotato',
  CONFERMATO: 'Confermato',
  COMPLETATO: 'Completato',
  ANNULLATO: 'Annullato',
};

@Component({
  selector: 'app-stato-badge',
  templateUrl: './stato-badge.html',
  styleUrl: './stato-badge.css',
})
export class StatoBadge {
  readonly stato = input.required<StatoAppuntamento>();
  protected readonly etichetta = computed(() => ETICHETTE[this.stato()]);
}
