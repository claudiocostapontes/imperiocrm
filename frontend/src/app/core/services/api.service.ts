import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, timeout, retry } from 'rxjs/operators';

export interface ApiOptions {
  headers?: HttpHeaders | Record<string, string | string[]>;
  params?: HttpParams | Record<string, string | number | boolean | readonly (string | number | boolean)[]>;
  reportProgress?: boolean;
  responseType?: 'json' | 'blob' | 'text';
  withCredentials?: boolean;
  timeout?: number;
  retries?: number;
}

@Injectable({
  providedIn: 'root',
})
export class ApiService {
  private readonly DEFAULT_TIMEOUT = 30000;
  private readonly DEFAULT_RETRIES = 1;

  constructor(private http: HttpClient) {}

  get<T>(url: string, options: ApiOptions = {}): Observable<T> {
    return this.request<T>('GET', url, undefined, options);
  }

  post<T>(url: string, body: unknown, options: ApiOptions = {}): Observable<T> {
    return this.request<T>('POST', url, body, options);
  }

  put<T>(url: string, body: unknown, options: ApiOptions = {}): Observable<T> {
    return this.request<T>('PUT', url, body, options);
  }

  patch<T>(url: string, body: unknown, options: ApiOptions = {}): Observable<T> {
    return this.request<T>('PATCH', url, body, options);
  }

  delete<T>(url: string, options: ApiOptions = {}): Observable<T> {
    return this.request<T>('DELETE', url, undefined, options);
  }

  private request<T>(
    method: string,
    url: string,
    body?: unknown,
    options: ApiOptions = {}
  ): Observable<T> {
    const timeoutMs = options.timeout ?? this.DEFAULT_TIMEOUT;
    const retries = options.retries ?? this.DEFAULT_RETRIES;

    const httpOptions: Record<string, unknown> = {
      headers: options.headers,
      params: options.params,
      reportProgress: options.reportProgress,
      responseType: options.responseType ?? 'json',
      withCredentials: options.withCredentials,
      body: body,
    };

    return this.http.request<T>(method, url, httpOptions).pipe(
      timeout(timeoutMs),
      retry(retries),
      catchError((error: HttpErrorResponse) => this.handleError(error))
    );
  }

  private handleError(error: HttpErrorResponse): Observable<never> {
    let errorMessage = 'Ocorreu um erro inesperado';

    if (error.error instanceof ErrorEvent) {
      errorMessage = `Erro de rede: ${error.error.message}`;
    } else {
      switch (error.status) {
        case 0:
          errorMessage = 'Servidor indisponível. Verifique sua conexão.';
          break;
        case 400:
          errorMessage = error.error?.message || 'Requisição inválida.';
          break;
        case 404:
          errorMessage = 'Recurso não encontrado.';
          break;
        case 409:
          errorMessage = error.error?.message || 'Conflito ao processar requisição.';
          break;
        case 422:
          errorMessage = error.error?.message || 'Dados inválidos.';
          break;
        case 429:
          errorMessage = 'Muitas requisições. Tente novamente mais tarde.';
          break;
        case 500:
          errorMessage = 'Erro interno do servidor.';
          break;
        default:
          errorMessage = error.error?.message || `Erro ${error.status}: ${error.statusText}`;
      }
    }

    console.error(`[API Error] ${method} ${url}:`, error);
    return throwError(() => ({ status: error.status, message: errorMessage }));
  }
}
