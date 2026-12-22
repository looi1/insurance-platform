import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Observable, forkJoin, map, of, switchMap } from 'rxjs';
import { errorMessage } from '../api-error';
import { NotificationService } from '../notifications/notification.service';
import {
  Claim,
  ClaimService,
  ClaimStatus,
  Decision,
  Question,
  STATUS_LABELS,
} from './claim.service';

const DECIDED: ClaimStatus[] = ['APPROVED', 'ACCEPTED', 'REJECTED', 'SETTLED'];

/** One claim, where the claimant answers questions and replies to the outcome. */
@Component({
  selector: 'app-claim-detail',
  imports: [CurrencyPipe, DatePipe, TitleCasePipe, FormsModule, ReactiveFormsModule, RouterLink],
  templateUrl: './claim-detail.html',
})
export class ClaimDetail {
  private readonly claimService = inject(ClaimService);
  private readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly statusLabels = STATUS_LABELS;
  protected readonly claim = signal<Claim | undefined>(undefined);
  protected readonly questions = signal<Question[]>([]);
  protected readonly openQuestion = computed(() => this.questions().find((q) => !q.answer));
  protected readonly decision = signal<Decision | null>(null);
  protected readonly error = signal('');
  protected readonly busy = signal(false);

  protected readonly answer = new FormControl('', { nonNullable: true });
  protected readonly declineReason = new FormControl('', { nonNullable: true });

  constructor() {
    this.load();
    inject(NotificationService)
      .updates.pipe(takeUntilDestroyed())
      .subscribe(() => this.load());
  }

  protected sendAnswer(question: Question): void {
    this.run(this.claimService.answer(this.id, question.id, this.answer.value), this.answer);
  }

  protected accept(amount: number): void {
    this.run(this.claimService.accept(this.id, amount));
  }

  protected decline(): void {
    this.run(this.claimService.decline(this.id, this.declineReason.value), this.declineReason);
  }

  private run(action: Observable<unknown>, field?: FormControl<string>): void {
    this.busy.set(true);
    this.error.set('');
    action.subscribe({
      next: () => {
        this.busy.set(false);
        field?.reset();
        this.load();
      },
      error: (error: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }

  private load(): void {
    this.claimService
      .getClaim(this.id)
      .pipe(
        switchMap((claim) =>
          forkJoin({
            questions: this.claimService.getQuestions(this.id),
            decision: DECIDED.includes(claim.status)
              ? this.claimService.getDecision(this.id)
              : of(null),
          }).pipe(map((rest) => ({ claim, ...rest }))),
        ),
      )
      .subscribe({
        next: ({ claim, questions, decision }) => {
          this.claim.set(claim);
          this.questions.set(questions);
          this.decision.set(decision);
        },
        error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
      });
  }
}
