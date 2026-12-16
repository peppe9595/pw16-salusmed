import { NgIf } from '@angular/common';
import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { messaggioErrore } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [NgIf, ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class LoginPage {
  auth = inject(AuthService);
  router = inject(Router);
  returnUrl = input<string>();

  errore = signal<string | null>(null);
  invio = signal(false);
  form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  protected invia(): void {
    const { username, password } = this.form.getRawValue();
    this.invio.set(true);
    this.errore.set(null);
    this.auth.login(username, password).subscribe({
      next: () => this.router.navigateByUrl(this.returnUrl() ?? this.auth.homePerRuolo()),
      error: (err) => {
        this.errore.set(messaggioErrore(err));
        this.invio.set(false);
        this.form.controls.password.reset('');
      },
    });
  }
}
