import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./pages/home/home').then((modulo) => modulo.HomePage), title: 'SalusMed' },
  { path: 'login', loadComponent: () => import('./pages/login/login').then((modulo) => modulo.LoginPage), title: 'Accedi · SalusMed' },
  {
    path: 'registrazione',
    loadComponent: () => import('./pages/registrazione/registrazione').then((modulo) => modulo.RegistrazionePage),
    title: 'Registrati · SalusMed',
  },
  {
    path: 'prenota',
    loadComponent: () => import('./pages/prenota/prenota').then((modulo) => modulo.PrenotaPage),
    canActivate: [authGuard],
    data: { ruoli: ['PAZIENTE'] },
    title: 'Prenota una visita · SalusMed',
  },
  {
    path: 'appuntamenti',
    loadComponent: () => import('./pages/appuntamenti/appuntamenti').then((modulo) => modulo.AppuntamentiPage),
    canActivate: [authGuard],
    data: { ruoli: ['PAZIENTE', 'ADMIN'] },
    title: 'Appuntamenti · SalusMed',
  },
  {
    path: 'agenda',
    loadComponent: () => import('./pages/appuntamenti/appuntamenti').then((modulo) => modulo.AppuntamentiPage),
    canActivate: [authGuard],
    data: { ruoli: ['MEDICO'] },
    title: 'Agenda · SalusMed',
  },
  {
    path: 'referti',
    loadComponent: () => import('./pages/referti/referti').then((modulo) => modulo.RefertiPage),
    canActivate: [authGuard],
    title: 'Referti · SalusMed',
  },
  {
    path: 'referti/:id',
    loadComponent: () => import('./pages/referto-dettaglio/referto-dettaglio').then((modulo) => modulo.RefertoDettaglioPage),
    canActivate: [authGuard],
    title: 'Referto · SalusMed',
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./pages/dashboard/dashboard').then((modulo) => modulo.DashboardPage),
    canActivate: [authGuard],
    data: { ruoli: ['ADMIN'] },
    title: 'Dashboard · SalusMed',
  },
  {
    path: 'listino',
    loadComponent: () => import('./pages/listino/listino').then((modulo) => modulo.ListinoPage),
    canActivate: [authGuard],
    data: { ruoli: ['ADMIN'] },
    title: 'Listino · SalusMed',
  },
  { path: '**', redirectTo: '' },
];
