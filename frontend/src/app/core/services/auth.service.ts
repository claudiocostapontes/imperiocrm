import { Injectable, signal, computed, Signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';

export interface AuthResponse {
  access_token: string;
  refresh_token: string;
  expires_in: number;
  user: User;
}

export interface User {
  id: string;
  name: string;
  email: string;
  avatar?: string;
  role: string;
  tenantId: string;
  permissions: string[];
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  confirmPassword: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly API_URL = '/api/auth';
  private readonly currentUserSignal = signal<User | null>(this.getStoredUser());

  public readonly currentUser = this.currentUserSignal.asReadonly();
  public readonly isAuthenticated: Signal<boolean> = computed(() => {
    const hasToken = !!localStorage.getItem('access_token');
    const hasUser = !!this.currentUserSignal();
    return hasToken && hasUser;
  });
  public readonly userName: Signal<string> = computed(() => this.currentUserSignal()?.name ?? '');
  public readonly userEmail: Signal<string> = computed(() => this.currentUserSignal()?.email ?? '');
  public readonly userAvatar: Signal<string | undefined> = computed(() => this.currentUserSignal()?.avatar);
  public readonly userPermissions: Signal<string[]> = computed(() => this.currentUserSignal()?.permissions ?? []);

  constructor(
    private http: HttpClient,
    private router: Router
  ) {}

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, { email, password }).pipe(
      tap((response) => this.handleAuthResponse(response)),
      catchError((error) => {
        console.error('Erro ao fazer login:', error);
        return throwError(() => error);
      })
    );
  }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/register`, data).pipe(
      tap((response) => this.handleAuthResponse(response)),
      catchError((error) => {
        console.error('Erro ao registrar:', error);
        return throwError(() => error);
      })
    );
  }

  logout(): void {
    localStorage.removeItem('access_token');
    localStorage.removeItem('refresh_token');
    localStorage.removeItem('user');
    this.currentUserSignal.set(null);
    this.router.navigate(['/auth']);
  }

  refreshToken(): Observable<AuthResponse> {
    const refreshToken = localStorage.getItem('refresh_token');
    return this.http.post<AuthResponse>(`${this.API_URL}/refresh`, { refresh_token: refreshToken }).pipe(
      tap((response) => this.handleAuthResponse(response)),
      catchError((error) => {
        this.logout();
        return throwError(() => error);
      })
    );
  }

  getCurrentUser(): Observable<User> {
    return this.http.get<User>(`${this.API_URL}/me`).pipe(
      tap((user) => {
        localStorage.setItem('user', JSON.stringify(user));
        this.currentUserSignal.set(user);
      })
    );
  }

  hasPermission(permission: string): boolean {
    return this.userPermissions().includes(permission);
  }

  private handleAuthResponse(response: AuthResponse): void {
    localStorage.setItem('access_token', response.access_token);
    localStorage.setItem('refresh_token', response.refresh_token);
    localStorage.setItem('user', JSON.stringify(response.user));
    localStorage.setItem('tenant_id', response.user.tenantId);
    this.currentUserSignal.set(response.user);
  }

  private getStoredUser(): User | null {
    try {
      const stored = localStorage.getItem('user');
      return stored ? JSON.parse(stored) : null;
    } catch {
      localStorage.removeItem('user');
      return null;
    }
  }

  checkTokenValidity(): boolean {
    const token = localStorage.getItem('access_token');
    if (!token) return false;

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const now = Math.floor(Date.now() / 1000);
      return payload.exp > now;
    } catch {
      return false;
    }
  }
}
