import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type ClaimStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'INFO_REQUESTED'
  | 'PENDING_APPROVAL'
  | 'APPROVED'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'SETTLED';

export type ClaimType = 'MOTOR' | 'PROPERTY';

export interface Claim {
  id: string;
  claimNumber: string;
  type: ClaimType;
  status: ClaimStatus;
  policyNumber: string;
  estimatedAmount: number;
  incidentDate: string;
  incidentLocation: string;
  description: string;
  submittedAt: string;
}

export interface NewClaimRequest {
  type: ClaimType;
  policyNumber: string;
  estimatedAmount: number | null;
  incidentDate: string;
  incidentLocation: string;
  description: string;
  vehicleRegistration: string | null;
  propertyAddress: string | null;
  propertyPostcode: string | null;
}

export interface Question {
  id: string;
  question: string;
  askedAt: string;
  answer: string | null;
}

export interface Decision {
  approvedAmount: number | null;
  reason: string | null;
}

export const STATUS_LABELS: Record<ClaimStatus, string> = {
  SUBMITTED: 'Submitted',
  UNDER_REVIEW: 'Under review',
  INFO_REQUESTED: 'Waiting for your answer',
  PENDING_APPROVAL: 'Waiting for final approval',
  APPROVED: 'Approved, waiting for your reply',
  ACCEPTED: 'Accepted, waiting for payment',
  REJECTED: 'Rejected',
  SETTLED: 'Settled',
};

@Injectable({ providedIn: 'root' })
export class ClaimService {
  private readonly http = inject(HttpClient);

  getMyClaims(): Observable<Claim[]> {
    return this.http.get<Claim[]>('/api/claims');
  }

  getClaim(id: string): Observable<Claim> {
    return this.http.get<Claim>(`/api/claims/${id}`);
  }

  submit(claim: NewClaimRequest): Observable<Claim> {
    return this.http.post<Claim>('/api/claims', claim);
  }

  getQuestions(id: string): Observable<Question[]> {
    return this.http.get<Question[]>(`/api/claims/${id}/questions`);
  }

  answer(id: string, questionId: string, answer: string): Observable<unknown> {
    return this.http.post(`/api/claims/${id}/questions/${questionId}/answer`, { answer });
  }

  getDecision(id: string): Observable<Decision> {
    return this.http.get<Decision>(`/api/claims/${id}/decision`);
  }

  accept(id: string, approvedAmount: number): Observable<unknown> {
    return this.http.post(`/api/claims/${id}/decision/accept`, { approvedAmount });
  }

  decline(id: string, reason: string): Observable<unknown> {
    return this.http.post(`/api/claims/${id}/decision/decline`, { reason });
  }
}
