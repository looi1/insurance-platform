import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { EMPTY, Observable, Subject, catchError, exhaustMap, tap, timer } from 'rxjs';

export interface ClaimNotification {
  id: string;
  claimId: string;
  message: string;
  createdAt: string;
  read: boolean;
}

const POLL_INTERVAL_MS = 5000;

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);

  /** Emits when a new update arrives, so the open page can reload its claims. */
  readonly updates = new Subject<void>();

  /** Asks for updates every few seconds. A failed request is skipped, and the next one tries again. */
  poll(): Observable<ClaimNotification[]> {
    return timer(0, POLL_INTERVAL_MS).pipe(
      exhaustMap(() =>
        this.http.get<ClaimNotification[]>('/api/notifications').pipe(catchError(() => EMPTY)),
      ),
    );
  }

  markRead(id: string): Observable<void> {
    return this.http.post<void>(`/api/notifications/${id}/read`, null);
  }
}
