import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

export interface Session {
  token: string;
  expiresAt: string;
  fullName: string;
  staff: boolean;
  manager: boolean;
}

const STORAGE_KEY = 'session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly currentSession = signal(readSession());

  readonly session = this.currentSession.asReadonly();

  login(email: string, password: string): Observable<Session> {
    return this.http.post<Session>('/api/auth/login', { email, password }).pipe(
      tap((session) => {
        // Cleared when the tab closes, unlike localStorage.
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        this.currentSession.set(session);
      }),
    );
  }

  logout(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.currentSession.set(null);
  }
}

function readSession(): Session | null {
  const stored = sessionStorage.getItem(STORAGE_KEY);
  return stored ? (JSON.parse(stored) as Session) : null;
}
