import { Routes } from '@angular/router';
import { authGuard } from '@core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/dashboard',
    pathMatch: 'full',
  },
  {
    path: 'auth',
    loadChildren: () => import('@features/auth/auth.routes').then(m => m.authRoutes),
  },
  {
    path: 'dashboard',
    loadComponent: () => import('@features/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [authGuard],
    title: 'Dashboard - Império CRM',
  },
  {
    path: 'crm',
    loadChildren: () => import('@features/crm/crm.routes').then(m => m.crmRoutes),
    canActivate: [authGuard],
    title: 'CRM - Império CRM',
  },
  {
    path: 'pipeline',
    loadChildren: () => import('@features/pipeline/pipeline.routes').then(m => m.pipelineRoutes),
    canActivate: [authGuard],
    title: 'Pipeline - Império CRM',
  },
  {
    path: 'agenda',
    loadChildren: () => import('@features/agenda/agenda.routes').then(m => m.agendaRoutes),
    canActivate: [authGuard],
    title: 'Agenda - Império CRM',
  },
  {
    path: 'marketing',
    loadChildren: () => import('@features/marketing/marketing.routes').then(m => m.marketingRoutes),
    canActivate: [authGuard],
    title: 'Marketing - Império CRM',
  },
  {
    path: 'proposals',
    loadChildren: () => import('@features/proposals/proposals.routes').then(m => m.proposalsRoutes),
    canActivate: [authGuard],
    title: 'Propostas - Império CRM',
  },
  {
    path: 'financial',
    loadChildren: () => import('@features/financial/financial.routes').then(m => m.financialRoutes),
    canActivate: [authGuard],
    title: 'Financeiro - Império CRM',
  },
  {
    path: 'commercial-intelligence',
    loadChildren: () => import('@features/commercial-intelligence/commercial-intelligence.routes').then(m => m.commercialIntelligenceRoutes),
    canActivate: [authGuard],
    title: 'Inteligência Comercial - Império CRM',
  },
  {
    path: 'whatsapp',
    loadChildren: () => import('@features/whatsapp/whatsapp.routes').then(m => m.whatsAppRoutes),
    canActivate: [authGuard],
    title: 'WhatsApp - Império CRM',
  },
  {
    path: 'contracts',
    loadChildren: () => import('@features/contracts/contracts.routes').then(m => m.contractsRoutes),
    canActivate: [authGuard],
    title: 'Contratos - Império CRM',
  },
  {
    path: 'sites',
    loadChildren: () => import('@features/sites/sites.routes').then(m => m.sitesRoutes),
    canActivate: [authGuard],
    title: 'Sites - Império CRM',
  },
  {
    path: 'support',
    loadChildren: () => import('@features/support/support.routes').then(m => m.supportRoutes),
    canActivate: [authGuard],
    title: 'Suporte - Império CRM',
  },
  {
    path: 'ai',
    loadChildren: () => import('@features/ai/ai.routes').then(m => m.aiRoutes),
    canActivate: [authGuard],
    title: 'IA - Império CRM',
  },
  {
    path: 'settings',
    loadChildren: () => import('@features/settings/settings.routes').then(m => m.settingsRoutes),
    canActivate: [authGuard],
    title: 'Configurações - Império CRM',
  },
  {
    path: '**',
    redirectTo: '/dashboard',
  },
];
