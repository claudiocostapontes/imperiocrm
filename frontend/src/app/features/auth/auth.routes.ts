import { Routes } from '@angular/router';
import { AuthComponent } from './auth.component';

export const authRoutes: Routes = [
  {
    path: '',
    component: AuthComponent,
    title: 'Autenticação - Império CRM',
  },
  {
    path: 'forgot-password',
    loadComponent: () => import('./auth.component').then(m => m.AuthComponent),
    title: 'Recuperar Senha - Império CRM',
  },
];
