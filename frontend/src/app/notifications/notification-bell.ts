import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ClaimNotification, NotificationService } from './notification.service';

const TOAST_MS = 6000;

/** Shows the claimant's updates, and a short message when a new one arrives. */
@Component({
  selector: 'app-notification-bell',
  imports: [DatePipe],
  templateUrl: './notification-bell.html',
  styleUrl: './notification-bell.scss',
})
export class NotificationBell {
  private readonly service = inject(NotificationService);
  private toastTimer?: ReturnType<typeof setTimeout>;
  private loaded = false;

  protected readonly notifications = signal<ClaimNotification[]>([]);
  protected readonly unread = computed(() => this.notifications().filter((n) => !n.read).length);
  protected readonly open = signal(false);
  protected readonly toast = signal('');

  constructor() {
    this.service
      .poll()
      .pipe(takeUntilDestroyed())
      .subscribe((latest) => this.receive(latest));
  }

  protected markRead(notification: ClaimNotification): void {
    if (notification.read) {
      return;
    }
    this.service
      .markRead(notification.id)
      .subscribe(() =>
        this.notifications.update((all) =>
          all.map((n) => (n.id === notification.id ? { ...n, read: true } : n)),
        ),
      );
  }

  private receive(latest: ClaimNotification[]): void {
    const known = new Set(this.notifications().map((n) => n.id));
    const isNew = latest.length > 0 && !known.has(latest[0].id);
    this.notifications.set(latest);

    // Updates that were already there when the page opened are only counted, not announced.
    if (this.loaded && isNew) {
      this.showToast(latest[0].message);
      this.service.updates.next();
    }
    this.loaded = true;
  }

  private showToast(message: string): void {
    clearTimeout(this.toastTimer);
    this.toast.set(message);
    this.toastTimer = setTimeout(() => this.toast.set(''), TOAST_MS);
  }
}
