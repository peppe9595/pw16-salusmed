import { DatePipe, NgFor, NgIf } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Referto } from '../../core/models';

@Component({
  selector: 'app-referti',
  imports: [NgFor, NgIf, DatePipe, RouterLink, FormsModule],
  templateUrl: './referti.html',
  styleUrl: './referti.css',
})
export class RefertiPage {
  auth = inject(AuthService);
  referti = toSignal(inject(ApiService).referti(), { initialValue: [] as Referto[] });
  cerca = signal('');
  limite = signal(50);

  filtrati = computed(() => {
    const testo = this.cerca().trim().toLowerCase();
    if (!testo) {
      return this.referti();
    }
    return this.referti().filter((referto) =>
      [referto.codice, referto.pazienteNome, referto.prestazioneNome, referto.medicoNome].some((valore) => valore.toLowerCase().includes(testo)),
    );
  });
  pagina = computed(() => this.filtrati().slice(0, this.limite()));
}
