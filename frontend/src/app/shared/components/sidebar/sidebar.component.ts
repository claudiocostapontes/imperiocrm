import { Component, input, output } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { NgClass } from '@angular/common';
import { ThemeService } from '@core/services/theme.service';
import { AuthService } from '@core/services/auth.service';

export interface NavItem {
  label: string;
  route: string;
  icon: string;
  badge?: number;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, NgClass],
  template: `
    <aside
      class="flex flex-col h-screen bg-white dark:bg-surface-card border-r border-gray-200 dark:border-gray-800 transition-all duration-300 z-40"
      [class.w-64]="!collapsed()"
      [class.w-20]="collapsed()"
    >
      <div class="flex items-center h-16 px-4 border-b border-gray-200 dark:border-gray-800">
        <div class="flex items-center gap-3 overflow-hidden">
          <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-primary-500 to-primary-700 flex items-center justify-center flex-shrink-0 shadow-lg shadow-primary-500/30">
            <span class="text-white font-bold text-lg">I</span>
          </div>
          <div class="transition-opacity duration-300" [class.opacity-0]="collapsed()" [class.opacity-100]="!collapsed()">
            <h1 class="text-sm font-bold leading-tight text-gray-900 dark:text-white">Império</h1>
            <p class="text-xs text-gray-500 dark:text-gray-400 leading-tight">CRM</p>
          </div>
        </div>
      </div>

      <nav class="flex-1 overflow-y-auto py-4 px-3 space-y-1 custom-scrollbar">
        @for (item of navItems; track item.route) {
          <a
            [routerLink]="item.route"
            routerLinkActive="bg-primary-50 dark:bg-primary-900/30 text-primary-600 dark:text-primary-400 border-primary-500"
            #rla="routerLinkActive"
            [class.active]="rla.isActive"
            class="flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 border-l-[3px] border-transparent hover:bg-gray-100 dark:hover:bg-gray-800/50 text-gray-700 dark:text-gray-300"
            [class.justify-center]="collapsed()"
          >
            <span class="material-symbols-outlined text-xl flex-shrink-0">{{ item.icon }}</span>
            <span class="transition-opacity duration-300 truncate" [class.hidden]="collapsed()">
              {{ item.label }}
            </span>
            @if (item.badge && !collapsed()) {
              <span class="ml-auto px-2 py-0.5 text-xs font-bold rounded-full bg-primary-500 text-white">
                {{ item.badge }}
              </span>
            }
          </a>
        }
      </nav>

      <div class="p-3 border-t border-gray-200 dark:border-gray-800">
        <button
          (click)="toggleTheme()"
          class="flex items-center gap-3 w-full px-3 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 hover:bg-gray-100 dark:hover:bg-gray-800/50 text-gray-700 dark:text-gray-300"
          [class.justify-center]="collapsed()"
        >
          <span class="material-symbols-outlined text-xl flex-shrink-0">
            {{ isDarkMode() ? 'light_mode' : 'dark_mode' }}
          </span>
          <span class="transition-opacity duration-300" [class.hidden]="collapsed()">
            {{ isDarkMode() ? 'Modo Claro' : 'Modo Escuro' }}
          </span>
        </button>

        <div class="flex items-center gap-3 mt-2 px-3 py-2.5 rounded-xl" [class.justify-center]="collapsed()">
          <div class="w-8 h-8 rounded-full bg-gradient-to-br from-primary-400 to-accent-500 flex items-center justify-center flex-shrink-0 text-white text-sm font-bold">
            {{ userInitials() }}
          </div>
          <div class="flex-1 min-w-0 transition-opacity duration-300" [class.hidden]="collapsed()">
            <p class="text-sm font-medium text-gray-900 dark:text-white truncate">{{ userName() }}</p>
            <p class="text-xs text-gray-500 dark:text-gray-400 truncate">{{ userEmail() }}</p>
          </div>
        </div>
      </div>
    </aside>
  `,
  host: {
    'class': 'block flex-shrink-0',
  },
})
export class SidebarComponent {
  collapsed = input.required<boolean>();
  toggleCollapse = output<void>();

  protected readonly isDarkMode;
  protected readonly userName;
  protected readonly userEmail;

  protected navItems: NavItem[] = [
    { label: 'Dashboard', route: '/dashboard', icon: 'dashboard' },
    { label: 'CRM', route: '/crm', icon: 'groups' },
    { label: 'Pipeline', route: '/pipeline', icon: 'trending_up' },
    { label: 'Inteligência Comercial', route: '/commercial-intelligence', icon: 'travel_explore' },
    { label: 'WhatsApp', route: '/whatsapp', icon: 'whatsapp' },
    { label: 'Contratos', route: '/contracts', icon: 'contract' },
    { label: 'Agenda', route: '/agenda', icon: 'calendar_month' },
    { label: 'Marketing', route: '/marketing', icon: 'campaign' },
    { label: 'Propostas', route: '/proposals', icon: 'description' },
    { label: 'Financeiro', route: '/financial', icon: 'payments' },
    { label: 'Sites', route: '/sites', icon: 'language' },
    { label: 'Suporte', route: '/support', icon: 'support_agent' },
    { label: 'IA', route: '/ai', icon: 'psychology' },
    { label: 'Configurações', route: '/settings', icon: 'settings' },
  ];

  constructor(
    private themeService: ThemeService,
    private authService: AuthService
  ) {
    this.isDarkMode = this.themeService.isDarkMode;
    this.userName = this.authService.userName;
    this.userEmail = this.authService.userEmail;
  }

  protected toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  protected userInitials(): string {
    const name = this.userName();
    if (!name) return 'U';
    return name.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase();
  }
}
