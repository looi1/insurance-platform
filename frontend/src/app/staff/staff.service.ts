import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Claim, ClaimStatus, ClaimType, Question } from '../claims/claim.service';

export interface QueueClaim {
  id: string;
  claimNumber: string;
  type: ClaimType;
  estimatedAmount: number;
  submittedAt: string;
}

/** Spring's page format. */
export interface Page<T> {
  content: T[];
  page: { totalElements: number };
}

export interface MyClaim extends QueueClaim {
  status: ClaimStatus;
  lastUpdatedAt: string;
}

export interface PendingApproval extends QueueClaim {
  approvedAmount: number;
  officerName: string;
}

export interface Assessment {
  coverageConfirmed: boolean;
  reserveAmount: number;
  notes: string | null;
  approvedAmount: number | null;
  decisionReason: string | null;
  sendBackReason: string | null;
  declineReason: string | null;
}

export interface StaffClaim extends Claim {
  vehicleRegistration: string | null;
  propertyAddress: string | null;
  propertyPostcode: string | null;
  assessment: Assessment | null;
}

export interface AssessmentRequest {
  coverageConfirmed: boolean;
  reserveAmount: number | null;
  notes: string;
}

export interface OfficerSummary {
  team: string;
  officer: string;
  openClaims: number;
  exposure: number;
  closedClaims: number;
  averageDaysToDecide: number | null;
}

export interface Dashboard {
  queue: { claims: number; exposure: number };
  officers: OfficerSummary[];
}

/** Counts for the officer's page. "My" counts are the logged-in officer's own. */
export interface Metrics {
  openTasks: number;
  pendingTasks: number;
  myPendingTasks: number;
  completedTasks: number;
  myCompletedTasks: number;
}

export const STAFF_STATUS_LABELS: Record<ClaimStatus, string> = {
  SUBMITTED: 'Waiting for pickup',
  UNDER_REVIEW: 'Under review',
  INFO_REQUESTED: 'Waiting for claimant’s answer',
  PENDING_APPROVAL: 'Waiting for manager',
  APPROVED: 'Waiting for claimant’s reply',
  ACCEPTED: 'Ready to settle',
  REJECTED: 'Rejected',
  SETTLED: 'Settled',
};

@Injectable({ providedIn: 'root' })
export class StaffService {
  private readonly http = inject(HttpClient);

  getQueue(): Observable<Page<QueueClaim>> {
    return this.http.get<Page<QueueClaim>>('/api/staff/queue');
  }

  getMyClaims(): Observable<MyClaim[]> {
    return this.http.get<MyClaim[]>('/api/staff/claims/mine');
  }

  getApprovals(): Observable<PendingApproval[]> {
    return this.http.get<PendingApproval[]>('/api/staff/approvals');
  }

  getDashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>('/api/staff/dashboard');
  }

  getMetrics(): Observable<Metrics> {
    return this.http.get<Metrics>('/api/staff/metrics');
  }

  getClaim(id: string): Observable<StaffClaim> {
    return this.http.get<StaffClaim>(`/api/staff/claims/${id}`);
  }

  getQuestions(id: string): Observable<Question[]> {
    return this.http.get<Question[]>(`/api/staff/claims/${id}/questions`);
  }

  saveAssessment(id: string, assessment: AssessmentRequest): Observable<unknown> {
    return this.http.put(`/api/staff/claims/${id}/assessment`, assessment);
  }

  pickUp(id: string): Observable<unknown> {
    return this.post(id, 'pickup');
  }

  drop(id: string): Observable<unknown> {
    return this.post(id, 'drop');
  }

  ask(id: string, question: string): Observable<unknown> {
    return this.post(id, 'questions', { question });
  }

  approve(id: string, approvedAmount: number | null, reason: string): Observable<unknown> {
    return this.post(id, 'approve', { approvedAmount, reason: reason || null });
  }

  reject(id: string, reason: string): Observable<unknown> {
    return this.post(id, 'reject', { reason });
  }

  settle(id: string): Observable<unknown> {
    return this.post(id, 'settle');
  }

  approveAsManager(id: string, approvedAmount: number): Observable<unknown> {
    return this.post(id, 'manager-approve', { approvedAmount });
  }

  sendBack(id: string, reason: string): Observable<unknown> {
    return this.post(id, 'send-back', { reason });
  }

  private post(id: string, action: string, body: object | null = null): Observable<unknown> {
    return this.http.post(`/api/staff/claims/${id}/${action}`, body);
  }
}
