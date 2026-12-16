import { NgIf } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { messaggioErrore } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';

const PWD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/;
const CF_REGEX = /^[A-Z]{6}[0-9LMNPQRSTUV]{2}[A-Z][0-9LMNPQRSTUV]{2}[A-Z][0-9LMNPQRSTUV]{3}[A-Z]$/i;

@Component({
  selector: 'app-registrazione',
  imports: [NgIf, ReactiveFormsModule, RouterLink],
  templateUrl: './registrazione.html',
  styleUrl: './registrazione.css',
})
export class RegistrazionePage {
  auth = inject(AuthService);
  router = inject(Router);
  errore = signal<string | null>(null);
  invio = signal(false);

  form = inject(FormBuilder).nonNullable.group({
    nome: ['', Validators.required],
    cognome: ['', Validators.required],
    codiceFiscale: ['', [Validators.required, Validators.pattern(CF_REGEX)]],
    dataNascita: [''],
    email: ['', [Validators.required, Validators.email]],
    telefono: [''],
    username: ['', [Validators.required, Validators.minLength(4)]],
    password: [
      '',
      [Validators.required, Validators.minLength(10), Validators.maxLength(72), Validators.pattern(PWD_REGEX)],
    ],
    consenso: [false, Validators.requiredTrue],
  });

  protected invalido(campo: string): boolean {
    const controllo = this.form.get(campo);
    return !!controllo && controllo.invalid && controllo.touched;
  }

  protected invia(): void {
    const { consenso, dataNascita, ...dati } = this.form.getRawValue();
    this.invio.set(true);
    this.errore.set(null);
    this.auth
      .registrati({ ...dati, codiceFiscale: dati.codiceFiscale.toUpperCase(), dataNascita: dataNascita || undefined })
      .subscribe({
        next: () => this.router.navigate(['/prenota']),
        error: (err) => {
          this.errore.set(messaggioErrore(err));
          this.invio.set(false);
        },
      });
  }
}
