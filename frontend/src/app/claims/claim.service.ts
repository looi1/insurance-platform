import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type ClaimStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'INFO_REQUESTED'
  | 'PENDING_APPROVAL'
  | 'APPROVED'
  | 'REJECTED'
  | 'SETTLED';

export interface Claim {
  id: string;
  claimNumber: string;
  type: 'MOTOR' | 'PROPERTY';
  status: ClaimStatus;
  estimatedAmount: number;
  incidentDate: string;
  submittedAt: string;
}

export const STATUS_LABELS: Record<ClaimStatus, string> = {
  SUBMITTED: 'Submitted',
  UNDER_REVIEW: 'Under review',
  INFO_REQUESTED: 'Waiting for your answer',
  PENDING_APPROVAL: 'Waiting for final approval',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  SETTLED: 'Settled',
};

@Injectable({ providedIn: 'root' })
export class ClaimService {
  private readonly http = inject(HttpClient);

  getMyClaims(): Observable<Claim[]> {
    return this.http.get<Claim[]>('/api/claims');
  }
}
