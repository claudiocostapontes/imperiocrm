import { Component, signal } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NgClass } from '@angular/common';
import { AuthService } from '@core/services/auth.service';
import { ThemeService } from '@core/services/theme.service';

@Component({
  selector: 'app-auth',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, NgClass],
  template: `
    <div class="min-h-screen flex items-center justify-center relative overflow-hidden bg-gradient-to-br from-gray-50 via-primary-50/30 to-accent-50/30 dark:from-surface-dark dark:via-primary-950/20 dark:to-accent-950/20">
      <div class="absolute inset-0 overflow-hidden pointer-events-none">
        <div class="absolute -top-40 -right-40 w-80 h-80 rounded-full bg-primary-500/10 dark:bg-primary-500/5 blur-3xl"></div>
        <div class="absolute -bottom-40 -left-40 w-80 h-80 rounded-full bg-accent-500/10 dark:bg-accent-500/5 blur-3xl"></div>
        <div class="absolute top-1/3 left-1/4 w-40 h-40 rounded-full bg-primary-400/5 blur-2xl"></div>
      </div>

      <div class="relative w-full max-w-md mx-4">
        <div class="text-center mb-8">
          <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-to-br from-primary-500 to-primary-700 shadow-lg shadow-primary-500/30 mb-4">
            <span class="text-white font-bold text-2xl">I</span>
          </div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Império CRM</h1>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">
            {{ isLogin() ? 'Faça login para continuar' : 'Crie sua conta gratuitamente' }}
          </p>
        </div>

        <div class="bg-white/80 dark:bg-surface-card/80 backdrop-blur-2xl rounded-3xl shadow-glass border border-white/20 dark:border-gray-800/50 p-8">
          <div class="flex bg-gray-100 dark:bg-gray-800/50 rounded-2xl p-1 mb-6">
            <button
              (click)="setMode(true)"
              class="flex-1 py-2.5 text-sm font-medium rounded-xl transition-all duration-200"
              [class.bg-white]="isLogin()"
              [class.shadow-sm]="isLogin()"
              [class.text-primary-600]="isLogin()"
              [class.dark:bg-gray-700]="isLogin()"
              [class.dark:text-primary-400]="isLogin()"
              [class.text-gray-500]="!isLogin()"
            >
              Entrar
            </button>
            <button
              (click)="setMode(false)"
              class="flex-1 py-2.5 text-sm font-medium rounded-xl transition-all duration-200"
              [class.bg-white]="!isLogin()"
              [class.shadow-sm]="!isLogin()"
              [class.text-primary-600]="!isLogin()"
              [class.dark:bg-gray-700]="!isLogin()"
              [class.dark:text-primary-400]="!isLogin()"
              [class.text-gray-500]="isLogin()"
            >
              Cadastrar
            </button>
          </div>

          <form [formGroup]="authForm" (ngSubmit)="onSubmit()" class="space-y-4">
            @if (!isLogin()) {
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Nome completo</label>
                <input
                  formControlName="name"
                  type="text"
                  placeholder="Seu nome"
                  class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none transition-all text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"
                  [class.border-red-500]="authForm.get('name')?.invalid && authForm.get('name')?.touched"
                />
                @if (authForm.get('name')?.invalid && authForm.get('name')?.touched) {
                  <p class="text-xs text-red-500 mt-1">Nome é obrigatório</p>
                }
              </div>
            }

            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Email</label>
              <input
                formControlName="email"
                type="email"
                placeholder="seu@email.com"
                class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none transition-all text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"
                [class.border-red-500]="authForm.get('email')?.invalid && authForm.get('email')?.touched"
              />
              @if (authForm.get('email')?.invalid && authForm.get('email')?.touched) {
                <p class="text-xs text-red-500 mt-1">Email inválido</p>
              }
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Senha</label>
              <input
                formControlName="password"
                type="password"
                placeholder="Sua senha"
                class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none transition-all text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"
                [class.border-red-500]="authForm.get('password')?.invalid && authForm.get('password')?.touched"
              />
              @if (authForm.get('password')?.invalid && authForm.get('password')?.touched) {
                <p class="text-xs text-red-500 mt-1">Mínimo de 6 caracteres</p>
              }
            </div>

            @if (!isLogin()) {
              <div>
                <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1.5">Confirmar senha</label>
                <input
                  formControlName="confirmPassword"
                  type="password"
                  placeholder="Confirme sua senha"
                  class="w-full px-4 py-2.5 rounded-xl bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 focus:border-primary-500 focus:ring-2 focus:ring-primary-500/20 outline-none transition-all text-sm text-gray-900 dark:text-gray-100 placeholder-gray-400"
                  [class.border-red-500]="authForm.get('confirmPassword')?.invalid && authForm.get('confirmPassword')?.touched"
                />
              </div>
            }

            @if (isLogin()) {
              <div class="flex justify-end">
                <a routerLink="/auth/forgot-password" class="text-xs text-primary-600 dark:text-primary-400 hover:underline">Esqueceu a senha?</a>
              </div>
            }

            <button
              type="submit"
              [disabled]="authForm.invalid || loading()"
              class="w-full py-2.5 rounded-xl bg-gradient-to-r from-primary-600 to-primary-700 hover:from-primary-500 hover:to-primary-600 text-white text-sm font-semibold transition-all duration-200 shadow-lg shadow-primary-500/25 hover:shadow-primary-500/40 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
            >
              @if (loading()) {
                <span class="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
              }
              {{ isLogin() ? 'Entrar' : 'Criar conta' }}
            </button>
          </form>

          @if (error()) {
            <div class="mt-4 p-3 rounded-xl bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800/50">
              <p class="text-xs text-red-600 dark:text-red-400 text-center">{{ error() }}</p>
            </div>
          }

          <div class="mt-6">
            <div class="relative">
              <div class="absolute inset-0 flex items-center">
                <div class="w-full border-t border-gray-200 dark:border-gray-700"></div>
              </div>
              <div class="relative flex justify-center text-xs">
                <span class="px-3 bg-white dark:bg-surface-card text-gray-500">ou continue com</span>
              </div>
            </div>

            <div class="mt-4 grid grid-cols-2 gap-3">
              <button class="flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-all text-sm text-gray-700 dark:text-gray-300">
                <svg class="w-4 h-4" viewBox="0 0 24 24"><path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 01-2.2 3.32v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.1z"/><path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/><path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/><path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/></svg>
                Google
              </button>
              <button class="flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-all text-sm text-gray-700 dark:text-gray-300">
                <svg class="w-4 h-4" viewBox="0 0 24 24"><path fill="#00A4EF" d="M11.4 24H0V12.6h11.4V24zM24 24H12.6V12.6H24V24zM11.4 11.4H0V0h11.4v11.4zM24 11.4H12.6V0H24v11.4z"/></svg>
                Microsoft
              </button>
            </div>
          </div>
        </div>

        <p class="text-center text-xs text-gray-400 dark:text-gray-500 mt-6">
          &copy; {{ currentYear }} Império CRM. Todos os direitos reservados.
        </p>
      </div>
    </div>
  `,
})
export class AuthComponent {
  protected readonly isLogin = signal(true);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly currentYear = new Date().getFullYear();

  protected authForm: FormGroup;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.authForm = this.createForm(true);
  }

  private createForm(isLogin: boolean): FormGroup {
    return this.fb.group({
      name: [!isLogin ? '' : null, !isLogin ? [Validators.required, Validators.minLength(3)] : []],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: [!isLogin ? '' : null],
    });
  }

  protected setMode(isLogin: boolean): void {
    this.isLogin.set(isLogin);
    this.error.set(null);
    this.authForm = this.createForm(isLogin);
  }

  protected onSubmit(): void {
    if (this.authForm.invalid) return;
    this.loading.set(true);
    this.error.set(null);

    const { email, password, name } = this.authForm.value;

    const request = this.isLogin()
      ? this.authService.login(email, password)
      : this.authService.register({ name, email, password, confirmPassword: password });

    request.subscribe({
      next: () => {
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.error.set(err.error?.message || 'Ocorreu um erro. Tente novamente.');
        this.loading.set(false);
      },
      complete: () => this.loading.set(false),
    });
  }
}
