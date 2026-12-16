import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { LoginResponse, ProfiloUtente, RegistrazioneRequest, Ruolo } from './models';

const CHIAVE = 'salusmed.sessione';

interface Sessione {
  token: string;
  scadenza: number;
  utente: ProfiloUtente;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  http = inject(HttpClient);
  router = inject(Router);

  sessione = signal<Sessione | null>(this.caricaSessione());

  utente = computed(() => this.sessione()?.utente ?? null);
  autenticato = computed(() => this.sessione() !== null);
   ruolo = computed<Ruolo | null>(() => this.utente()?.ruolo ?? null);

  get token(): string | null {
    return this.sessione()?.token ?? null;
  }

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>('/api/auth/login', { username, password })
      .pipe(tap((risposta) => this.salva(risposta)));
  }

  registrati(dati: RegistrazioneRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>('/api/auth/registrazione', dati)
      .pipe(tap((risposta) => this.salva(risposta)));
  }

  logout(redirect = true): void {
    localStorage.removeItem(CHIAVE);
    this.sessione.set(null);
    if (redirect) {
      this.router.navigate(['/login']);
    }
  }

  haRuolo(...ruoli: Ruolo[]): boolean {
    const ruoloCorrente = this.ruolo();
    return ruoloCorrente !== null && ruoli.includes(ruoloCorrente);
  }

  homePerRuolo(): string {
    switch (this.ruolo()) {
      case 'ADMIN':
        return '/dashboard';
      case 'MEDICO':
        return '/agenda';
      default:
        return '/appuntamenti';
    }
  }

  private salva(risposta: LoginResponse): void {
    const sessione: Sessione = { token: risposta.token, scadenza: Date.now() + risposta.scadeTraSecondi * 1000, utente: risposta.utente };
    localStorage.setItem(CHIAVE, JSON.stringify(sessione));
    this.sessione.set(sessione);
  }

  private caricaSessione(): Sessione | null {
    try {
      const raw = localStorage.getItem(CHIAVE);
      if (!raw) {
        return null;
      }
      const sessione = JSON.parse(raw) as Sessione;
      return sessione.scadenza > Date.now() ? sessione : null;
    } catch {
      return null;
    }
  }
}
