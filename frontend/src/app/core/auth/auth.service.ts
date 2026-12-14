import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, shareReplay, tap, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api.models';
import {
  ChangePasswordRequest,
  CurrentUser,
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  ResetPasswordRequest,
} from './auth.models';
import { TokenStorageService } from './token-storage.service';

/** Session state and the /auth and /profile endpoints. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly tokens = inject(TokenStorageService);
  private readonly authUrl = `${environment.apiUrl}/auth`;
  private readonly profileUrl = `${environment.apiUrl}/profile`;

  private readonly userSignal = signal<CurrentUser | null>(null);
  private refreshInFlight: Observable<string> | null = null;

  readonly user = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => this.userSignal() !== null);
  readonly roleNames = computed(() => (this.userSignal()?.roles ?? []).map((r) => r.name));

  /** Runs once at start-up: restores the session when a token is stored. */
  restoreSession(): Observable<unknown> {
    if (!this.tokens.accessToken) {
      return of(null);
    }
    return this.http.get<ApiResponse<CurrentUser>>(`${this.authUrl}/me`).pipe(
      tap((r) => this.userSignal.set(r.data)),
      catchError(() => {
        this.clearSession();
        return of(null);
      }),
    );
  }

  login(body: LoginRequest): Observable<CurrentUser> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.authUrl}/login`, body).pipe(map((r) => this.startSession(r.data)));
  }

  register(body: RegisterRequest): Observable<CurrentUser> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.authUrl}/register`, body).pipe(map((r) => this.startSession(r.data)));
  }

  forgotPassword(email: string): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.authUrl}/forgot-password`, { email });
  }

  resetPassword(body: ResetPasswordRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.authUrl}/reset-password`, body);
  }

  verifyEmail(token: string): Observable<CurrentUser> {
    return this.http.post<ApiResponse<CurrentUser>>(`${this.authUrl}/verify-email`, { token }).pipe(
      map((r) => r.data),
      tap((user) => {
        if (this.userSignal()?.id === user.id) {
          this.userSignal.set(user);
        }
      }),
    );
  }

  resendVerification(): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.authUrl}/verification-notification`, {});
  }

  confirmPassword(password: string): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.authUrl}/confirm-password`, { password });
  }

  /** Reloads the current user (after profile changes). */
  reloadUser(): Observable<CurrentUser> {
    return this.http.get<ApiResponse<CurrentUser>>(`${this.authUrl}/me`).pipe(
      map((r) => r.data),
      tap((u) => this.userSignal.set(u)),
    );
  }

  updateProfile(body: { name: string; email: string }): Observable<ApiResponse<CurrentUser>> {
    return this.http.put<ApiResponse<CurrentUser>>(this.profileUrl, body).pipe(tap((r) => this.userSignal.set(r.data)));
  }

  /** Changing the password invalidates old tokens; the API returns a new pair. */
  changePassword(body: ChangePasswordRequest): Observable<CurrentUser> {
    return this.http
      .put<ApiResponse<LoginResponse>>(`${this.profileUrl}/password`, body)
      .pipe(map((r) => this.startSession(r.data)));
  }

  deleteAccount(password: string): Observable<ApiResponse<void>> {
    return this.http
      .delete<ApiResponse<void>>(this.profileUrl, { body: { password } })
      .pipe(tap(() => this.clearSession()));
  }

  /** Revokes the tokens on the server, then clears the local session. */
  logout(): void {
    const done = () => {
      this.clearSession();
      this.router.navigate(['/login']);
    };
    if (!this.tokens.accessToken) {
      done();
      return;
    }
    this.http.post(`${this.authUrl}/logout`, {}).subscribe({ next: done, error: done });
  }

  /** Clears the local session without calling the server (expired or revoked tokens). */
  clearSession(): void {
    this.tokens.clear();
    this.userSignal.set(null);
  }

  /**
   * Gets a new access token with the refresh token. Concurrent callers share one request.
   * Errors when there is no refresh token or the server rejects it.
   */
  refreshAccessToken(): Observable<string> {
    const refreshToken = this.tokens.refreshToken;
    if (!refreshToken) {
      return throwError(() => new Error('No refresh token'));
    }
    if (!this.refreshInFlight) {
      this.refreshInFlight = this.http
        .post<ApiResponse<LoginResponse>>(`${this.authUrl}/refresh`, { refreshToken })
        .pipe(
          map((r) => {
            this.startSession(r.data);
            return r.data.accessToken;
          }),
          finalize(() => (this.refreshInFlight = null)),
          shareReplay(1),
        );
    }
    return this.refreshInFlight;
  }

  hasRole(...roles: string[]): boolean {
    const mine = this.roleNames();
    return roles.some((r) => mine.includes(r));
  }

  /** Permission check for showing or hiding UI. The API does not enforce permissions yet. */
  can(permission: string): boolean {
    const user = this.userSignal();
    if (!user) {
      return false;
    }
    return user.roles.some((r) => r.name === 'super_admin') || user.permissions.includes(permission);
  }

  private startSession(res: LoginResponse): CurrentUser {
    this.tokens.save(res.accessToken, res.refreshToken);
    this.userSignal.set(res.user);
    return res.user;
  }
}
