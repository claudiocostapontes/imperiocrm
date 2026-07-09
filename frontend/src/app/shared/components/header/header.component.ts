import { Component, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [RouterLink],
  template: `
    <header class="h-16 bg-white/80 dark:bg-surface-card/80 backdrop-blur-xl border-b border-gray-200 dark:border-gray-800 flex items-center justify-between px-6 z-30 transition-all duration-300">
      <div class="flex items-center gap-4">
        <button
          (click)="toggleSidebar.emit()"
          class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800/50 transition-colors text-gray-600 dark:text-gray-400"
        >
          <span class="material-symbols-outlined text-2xl">menu</span>
        </button>

        <nav class="hidden md:flex items-center gap-2 text-sm text-gray-500 dark:text-gray-400">
          <a routerLink="/dashboard" class="hover:text-gray-700 dark:hover:text-gray-200 transition-colors">Dashboard</a>
          <span class="material-symbols-outlined text-base">chevron_right</span>
          <span class="text-gray-900 dark:text-white font-medium">{{ currentTitle }}</span>
        </nav>
      </div>

      <div class="flex items-center gap-3">
        <div class="relative hidden sm:block">
          <span class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-lg">search</span>
          <input
            type="text"
            placeholder="Buscar..."
            class="w-64 pl-10 pr-4 py-2 rounded-xl bg-gray-100 dark:bg-gray-800/50 border border-transparent focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none text-sm transition-all duration-200 text-gray-900 dark:text-gray-100 placeholder-gray-400"
          />
        </div>

        <button class="relative p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800/50 transition-colors text-gray-600 dark:text-gray-400">
          <span class="material-symbols-outlined text-2xl">notifications</span>
          <span class="absolute top-1.5 right-1.5 w-2 h-2 rounded-full bg-red-500 ring-2 ring-white dark:ring-surface-card"></span>
        </button>

        <div class="relative group">
          <button class="flex items-center gap-2 p-1.5 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-800/50 transition-colors">
            <div class="w-8 h-8 rounded-full bg-gradient-to-br from-primary-400 to-accent-500 flex items-center justify-center text-white text-sm font-bold">
              {{ userInitials() }}
            </div>
            <span class="hidden sm:block text-sm font-medium text-gray-700 dark:text-gray-300">{{ userName() }}</span>
            <span class="material-symbols-outlined text-sm text-gray-400">expand_more</span>
          </button>

          <div class="absolute right-0 top-full mt-2 w-56 py-2 bg-white dark:bg-surface-card rounded-2xl shadow-glass-lg border border-gray-200 dark:border-gray-800 opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200 translate-y-1 group-hover:translate-y-0">
            <a routerLink="/settings/profile" class="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-800/50 transition-colors">
              <span class="material-symbols-outlined text-lg">person</span>
              Meu Perfil
            </a>
            <a routerLink="/settings" class="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-800/50 transition-colors">
              <span class="material-symbols-outlined text-lg">settings</span>
              Configurações
            </a>
            <hr class="my-2 border-gray-200 dark:border-gray-700" />
            <button (click)="logout()" class="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors">
              <span class="material-symbols-outlined text-lg">logout</span>
              Sair
            </button>
          </div>
        </div>
      </div>
    </header>
  `,
  host: {
    'class': 'block flex-shrink-0',
  },
})
export class HeaderComponent {
  sidebarCollapsed = input.required<boolean>();
  toggleSidebar = output<void>();

  protected currentTitle = 'Visão Geral';

  constructor(private authService: AuthService) {}

  protected userName(): string {
    return this.authService.userName();
  }

  protected userInitials(): string {
    const name = this.authService.userName()();
    if (!name) return 'U';
    return name.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase();
  }

  protected logout(): void {
    this.authService.logout();
  }
}
