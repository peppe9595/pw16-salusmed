import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ApiError,
  Appuntamento,
  Dashboard,
  Medico,
  PrenotazioneRequest,
  Prestazione,
  PrestazioneRequest,
  Referto,
  Slot,
  Specialita,
  StatoAppuntamento,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  http = inject(HttpClient);

  specialita(): Observable<Specialita[]> {
    return this.http.get<Specialita[]>('/api/specialita');
  }

  prestazioni(specialitaId?: number): Observable<Prestazione[]> {
    return this.http.get<Prestazione[]>('/api/prestazioni', { params: parametri({ specialitaId }) });
  }

  creaPrestazione(prest: PrestazioneRequest): Observable<Prestazione> {
    return this.http.post<Prestazione>('/api/prestazioni', prest);
  }

  aggiornaPrestazione(id: number, prest: PrestazioneRequest): Observable<Prestazione> {
    return this.http.put<Prestazione>(`/api/prestazioni/${id}`, prest);
  }

  eliminaPrestazione(id: number): Observable<void> {
    return this.http.delete<void>(`/api/prestazioni/${id}`);
  }

  medici(specialitaId?: number): Observable<Medico[]> {
    return this.http.get<Medico[]>('/api/medici', { params: parametri({ specialitaId }) });
  }

  disponibilita(medicoId: number, prestazioneId: number, data: string): Observable<Slot[]> {
    return this.http.get<Slot[]>(`/api/medici/${medicoId}/disponibilita`, {
      params: parametri({ prestazioneId, data }),
    });
  }

  appuntamenti(stato?: StatoAppuntamento): Observable<Appuntamento[]> {
    return this.http.get<Appuntamento[]>('/api/appuntamenti', { params: parametri({ stato }) });
  }

  prenota(req: PrenotazioneRequest): Observable<Appuntamento> {
    return this.http.post<Appuntamento>('/api/appuntamenti', req);
  }

  cambiaStato(id: number, stato: StatoAppuntamento, motivo?: string): Observable<Appuntamento> {
    return this.http.patch<Appuntamento>(`/api/appuntamenti/${id}/stato`, { stato, motivo });
  }

  appuntamento(id: number): Observable<Appuntamento> {
    return this.http.get<Appuntamento>(`/api/appuntamenti/${id}`);
  }

  referti(): Observable<Referto[]> {
    return this.http.get<Referto[]>('/api/referti');
  }

  referto(id: number): Observable<Referto> {
    return this.http.get<Referto>(`/api/referti/${id}`);
  }

  emettiReferto(appuntamentoId: number, diagnosi: string, terapia?: string, note?: string): Observable<Referto> {
    return this.http.post<Referto>('/api/referti', { appuntamentoId, diagnosi, terapia, note });
  }

  dashboard(da?: string, al?: string): Observable<Dashboard> {
    return this.http.get<Dashboard>('/api/dashboard', { params: parametri({ da, a: al }) });
  }
}

function parametri(valori: Record<string, string | number | undefined | null>): HttpParams {
  let params = new HttpParams();
  for (const [chiave, valore] of Object.entries(valori)) {
    if (valore !== undefined && valore !== null && valore !== '') {
      params = params.set(chiave, String(valore));
    }
  }
  return params;
}

export function messaggioErrore(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    const body = err.error as ApiError | null;
    if (body?.fieldErrors) {
      return Object.entries(body.fieldErrors)
        .map(([campo, msg]) => `${campo}: ${msg}`)
        .join(' · ');
    }
    if (body?.message) {
      return body.message;
    }
    if (err.status === 0) {
      return 'Server non raggiungibile';
    }
    if (err.status === 403) {
      return 'Operazione non consentita';
    }
  }
  return 'Si è verificato un errore imprevisto';
}
