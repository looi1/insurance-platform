import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { errorMessage } from '../api-error';
import { AuthService } from '../auth/auth.service';
import {
  Dashboard,
  Metrics,
  MyClaim,
  Page,
  PendingApproval,
  QueueClaim,
  STAFF_STATUS_LABELS,
  StaffService,
} from './staff.service';
import { TeamDashboard } from './team-dashboard';

/** Officers see the queue and their claims. Managers see the claims waiting for their approval. */
@Component({
  selector: 'app-staff-home',
  imports: [CurrencyPipe, DatePipe, TitleCasePipe, RouterLink, TeamDashboard],
  templateUrl: './staff-home.html',
})
export class StaffHome {
  private readonly staffService = inject(StaffService);
  private readonly router = inject(Router);

  protected readonly manager = inject(AuthService).session()?.manager ?? false;
  protected readonly statusLabels = STAFF_STATUS_LABELS;
  protected readonly queue = signal<Page<QueueClaim> | undefined>(undefined);
  protected readonly myClaims = signal<MyClaim[] | undefined>(undefined);
  protected readonly approvals = signal<PendingApproval[] | undefined>(undefined);
  protected readonly metrics = signal<Metrics | undefined>(undefined);
  protected readonly dashboard = signal<Dashboard | undefined>(undefined);
  protected readonly error = signal('');

  constructor() {
    this.load();
  }

  protected pickUp(claim: QueueClaim): void {
    this.staffService.pickUp(claim.id).subscribe({
      next: () => void this.router.navigate(['/staff/claims', claim.id]),
      error: (error: HttpErrorResponse) => {
        this.load();
        this.error.set(errorMessage(error));
      },
    });
  }

  private load(): void {
    const showError = (error: HttpErrorResponse) => this.error.set(errorMessage(error));
    this.staffService
      .getDashboard()
      .subscribe({ next: (dashboard) => this.dashboard.set(dashboard), error: showError });

    if (this.manager) {
      this.staffService
        .getApprovals()
        .subscribe({ next: (approvals) => this.approvals.set(approvals), error: showError });
      return;
    }
    this.staffService
      .getMetrics()
      .subscribe({ next: (metrics) => this.metrics.set(metrics), error: showError });
    this.staffService
      .getMyClaims()
      .subscribe({ next: (claims) => this.myClaims.set(claims), error: showError });
    this.staffService
      .getQueue()
      .subscribe({ next: (queue) => this.queue.set(queue), error: showError });
  }
}
