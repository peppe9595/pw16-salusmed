export type Ruolo = 'PAZIENTE' | 'MEDICO' | 'ADMIN';
export type StatoAppuntamento = 'PRENOTATO' | 'CONFERMATO' | 'COMPLETATO' | 'ANNULLATO';

export interface ProfiloUtente {
  id: number;
  username: string;
  ruolo: Ruolo;
  nomeCompleto: string;
  pazienteId: number | null;
  medicoId: number | null;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  scadeTraSecondi: number;
  utente: ProfiloUtente;
}

export interface RegistrazioneRequest {
  username: string;
  password: string;
  nome: string;
  cognome: string;
  codiceFiscale: string;
  email: string;
  telefono?: string;
  dataNascita?: string;
}

export interface Specialita {
  id: number;
  nome: string;
  descrizione: string;
}

export interface Prestazione {
  id: number;
  nome: string;
  descrizione: string;
  durataMinuti: number;
  prezzo: number;
  attiva: boolean;
  specialitaId: number;
  specialitaNome: string;
}

export interface PrestazioneRequest {
  nome: string;
  descrizione?: string;
  durataMinuti: number;
  prezzo: number;
  specialitaId: number;
  attiva?: boolean;
}

export interface Medico {
  id: number;
  nome: string;
  cognome: string;
  nomeVisualizzato: string;
  email: string;
  numeroAlbo: string;
  biografia: string;
  specialitaId: number;
  specialitaNome: string;
}

export interface Slot {
  inizio: string;
  fine: string;
}

export interface Appuntamento {
  id: number;
  dataOraInizio: string;
  dataOraFine: string;
  stato: StatoAppuntamento;
  transizioniAmmesse: StatoAppuntamento[];
  importo: number;
  note: string | null;
  motivoAnnullamento: string | null;
  pazienteId: number;
  pazienteNome: string;
  pazienteCodiceFiscale: string;
  medicoId: number;
  medicoNome: string;
  prestazioneId: number;
  prestazioneNome: string;
  specialitaNome: string;
  refertoId: number | null;
}

export interface PrenotazioneRequest {
  medicoId: number;
  prestazioneId: number;
  dataOraInizio: string;
  pazienteId?: number;
  note?: string;
}

export interface Referto {
  id: number;
  codice: string;
  dataEmissione: string;
  diagnosi: string;
  terapia: string | null;
  note: string | null;
  appuntamentoId: number;
  dataVisita: string;
  pazienteNome: string;
  pazienteCodiceFiscale: string;
  medicoNome: string;
  prestazioneNome: string;
  specialitaNome: string;
}

export interface Voce {
  etichetta: string;
  valore: number;
  conteggio: number;
}

export interface Dashboard {
  da: string;
  a: string;
  statistiche: {
    appuntamentiTotali: number;
    visiteCompletate: number;
    appuntamentiAnnullati: number;
    tassoAnnullamento: number;
    ricavi: number;
    ricavoMedio: number;
    ricaviPrevisti: number;
    pazientiServiti: number;
  };
  ricaviMensili: Voce[];
  ricaviPerSpecialita: Voce[];
  prestazioniPiuRichieste: Voce[];
  appuntamentiPerStato: Voce[];
  saturazioneMedici: Voce[];
}

export interface ApiError {
  status: number;
  message: string;
  fieldErrors?: Record<string, string>;
}
