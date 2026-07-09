import { Injectable, signal, effect } from '@angular/core';
import { ToastMessage } from '@shared/models/toast.model';

@Injectable({
  providedIn: 'root',
})
export class ThemeService {
  private readonly THEME_KEY = 'imperio-theme';
  private readonly SIDEBAR_KEY = 'imperio-sidebar';

  public readonly isDarkMode = signal<boolean>(this.getInitialTheme());
  public readonly sidebarCollapsed = signal<boolean>(this.getInitialSidebarState());
  public readonly toastMessage = signal<ToastMessage | null>(null);

  constructor() {
    effect(() => {
      const dark = this.isDarkMode();
      localStorage.setItem(this.THEME_KEY, dark ? 'dark' : 'light');
      if (dark) {
        document.documentElement.classList.add('dark');
      } else {
        document.documentElement.classList.remove('dark');
      }
    });

    effect(() => {
      localStorage.setItem(this.SIDEBAR_KEY, String(this.sidebarCollapsed()));
    });
  }

  toggleTheme(): void {
    this.isDarkMode.update((prev) => !prev);
  }

  toggleSidebar(): void {
    this.sidebarCollapsed.update((prev) => !prev);
  }

  showToast(message: string, type: 'success' | 'error' | 'info' = 'info', duration = 4000): void {
    this.toastMessage.set({ message, type });
    setTimeout(() => this.toastMessage.set(null), duration);
  }

  private getInitialTheme(): boolean {
    const stored = localStorage.getItem(this.THEME_KEY);
    if (stored) return stored === 'dark';
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  }

  private getInitialSidebarState(): boolean {
    const stored = localStorage.getItem(this.SIDEBAR_KEY);
    return stored === 'true';
  }
}
