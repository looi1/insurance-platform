import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../notifications/notification.service';
import { Claim, ClaimService, STATUS_LABELS } from './claim.service';

@Component({
  selector: 'app-my-claims',
  imports: [CurrencyPipe, DatePipe, TitleCasePipe, RouterLink],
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
    inject(NotificationService)
      .updates.pipe(takeUntilDestroyed())
      .subscribe(() => this.load());
  }

  private load(): void {
    this.claimService.getMyClaims().subscribe({
      next: (claims) => {
        this.claims.set(claims);
        this.error.set('');
      },
      error: () => this.error.set('Could not load your claims. Please try again.'),
    });
  }
}
