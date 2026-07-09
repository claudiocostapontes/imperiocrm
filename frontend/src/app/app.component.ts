import { Component, Signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { interval, map } from 'rxjs';

import { SidebarComponent } from '@shared/components/sidebar/sidebar.component';
import { HeaderComponent } from '@shared/components/header/header.component';
import { ThemeService } from '@core/services/theme.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, SidebarComponent, HeaderComponent],
  template: `
    <div class="flex h-screen overflow-hidden">
      <app-sidebar
        [collapsed]="sidebarCollapsed()"
        (toggleCollapse)="toggleSidebar()"
      />

      <div class="flex flex-col flex-1 min-w-0">
        <app-header
          [sidebarCollapsed]="sidebarCollapsed()"
          (toggleSidebar)="toggleSidebar()"
        />

        <main class="flex-1 overflow-auto p-6">
          <router-outlet />
        </main>
      </div>
    </div>

    @if (loading()) {
      <div class="fixed top-0 left-0 right-0 z-50 h-1 bg-primary-500/20">
        <div class="h-full bg-primary-500 animate-shimmer rounded-full"
             style="background-image: linear-gradient(90deg, transparent, rgba(139,92,246,0.5), transparent);
                    background-size: 200% 100%;">
        </div>
      </div>
    }

    @if (toastMessage(); as toast) {
      <div class="fixed bottom-6 right-6 z-50 animate-slide-in-up">
        <div class="px-6 py-4 rounded-xl shadow-glass-lg backdrop-blur-xl border"
             [class.bg-green-900/90]="toast.type === 'success'"
             [class.bg-red-900/90]="toast.type === 'error'"
             [class.bg-blue-900/90]="toast.type === 'info'"
             class="text-white text-sm font-medium border-white/10">
          <div class="flex items-center gap-3">
            <span class="material-symbols-outlined text-lg">
              @switch (toast.type) {
                @case ('success') { check_circle }
                @case ('error') { error }
                @default { info }
              }
            </span>
            {{ toast.message }}
          </div>
        </div>
      </div>
    }
  `,
  host: {
    'class': 'block h-screen w-screen',
  },
})
export class AppComponent {
  protected sidebarCollapsed = this.themeService.sidebarCollapsed;
  protected loading = this.createLoadingSignal();
  protected toastMessage = this.themeService.toastMessage;

  constructor(private themeService: ThemeService) {}

  private createLoadingSignal(): Signal<boolean> {
    return toSignal(
      interval(3000).pipe(
        map(() => false)
      ),
      { initialValue: false }
    );
  }

  protected toggleSidebar(): void {
    this.themeService.toggleSidebar();
  }
}
