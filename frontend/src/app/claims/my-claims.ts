import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { NotificationBell } from '../notifications/notification-bell';
import { Claim, ClaimService, STATUS_LABELS } from './claim.service';

@Component({
  selector: 'app-my-claims',
  imports: [CurrencyPipe, DatePipe, TitleCasePipe, NotificationBell],
  templateUrl: './my-claims.html',
})
export class MyClaims {
  private readonly claimService = inject(ClaimService);

  protected readonly statusLabels = STATUS_LABELS;
  /** Undefined until the first load finishes. */
  protected readonly claims = signal<Claim[] | undefined>(undefined);
  protected readonly error = signal('');

  constructor() {
    this.load();
  }

  protected load(): void {
    this.claimService.getMyClaims().subscribe({
      next: (claims) => {
        this.claims.set(claims);
        this.error.set('');
      },
      error: () => this.error.set('Could not load your claims. Please try again.'),
    });
  }
}
