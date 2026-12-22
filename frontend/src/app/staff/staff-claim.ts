import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormControl, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Observable, forkJoin } from 'rxjs';
import { errorMessage } from '../api-error';
import { AuthService } from '../auth/auth.service';
import { Question } from '../claims/claim.service';
import { STAFF_STATUS_LABELS, StaffClaim, StaffService } from './staff.service';

/** One claim, showing only the actions its status allows. The API enforces the same rules. */
@Component({
  selector: 'app-staff-claim',
  imports: [CurrencyPipe, DatePipe, TitleCasePipe, FormsModule, ReactiveFormsModule, RouterLink],
  templateUrl: './staff-claim.html',
})
export class StaffClaimPage {
  private readonly staffService = inject(StaffService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);
  private readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly manager = inject(AuthService).session()?.manager ?? false;
  protected readonly statusLabels = STAFF_STATUS_LABELS;
  protected readonly claim = signal<StaffClaim | undefined>(undefined);
  protected readonly questions = signal<Question[]>([]);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected readonly busy = signal(false);

  protected readonly assessment = this.formBuilder.nonNullable.group({
    coverageConfirmed: false,
    reserveAmount: this.formBuilder.control<number | null>(null),
    notes: '',
  });
  protected readonly approval = this.formBuilder.nonNullable.group({
    amount: this.formBuilder.control<number | null>(null),
    reason: '',
  });
  protected readonly question = new FormControl('', { nonNullable: true });
  protected readonly rejectReason = new FormControl('', { nonNullable: true });
  protected readonly sendBackReason = new FormControl('', { nonNullable: true });

  constructor() {
    this.load();
  }

  protected saveAssessment(): void {
    const assessment = this.assessment.getRawValue();
    this.run(this.staffService.saveAssessment(this.id, assessment), 'Assessment saved.');
  }

  protected ask(): void {
    this.run(this.staffService.ask(this.id, this.question.value), 'Question sent.', () =>
      this.question.reset(),
    );
  }

  protected approve(): void {
    const { amount, reason } = this.approval.getRawValue();
    this.run(this.staffService.approve(this.id, amount, reason), 'Decision saved.');
  }

  protected reject(): void {
    this.run(this.staffService.reject(this.id, this.rejectReason.value), 'Claim rejected.');
  }

  protected settle(): void {
    this.run(this.staffService.settle(this.id), 'Claim settled.');
  }

  protected approveAsManager(amount: number): void {
    this.run(this.staffService.approveAsManager(this.id, amount), 'Claim approved.');
  }

  protected sendBack(): void {
    this.run(this.staffService.sendBack(this.id, this.sendBackReason.value), 'Claim sent back.');
  }

  /** The officer can no longer open the claim afterwards, so this returns to the list. */
  protected drop(): void {
    this.staffService.drop(this.id).subscribe({
      next: () => void this.router.navigateByUrl('/staff'),
      error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
    });
  }

  private run(action: Observable<unknown>, message: string, done?: () => void): void {
    this.busy.set(true);
    this.error.set('');
    this.message.set('');
    action.subscribe({
      next: () => {
        this.busy.set(false);
        this.message.set(message);
        done?.();
        this.load();
      },
      error: (error: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }

  private load(): void {
    forkJoin({
      claim: this.staffService.getClaim(this.id),
      questions: this.staffService.getQuestions(this.id),
    }).subscribe({
      next: ({ claim, questions }) => {
        const firstLoad = !this.claim();
        this.claim.set(claim);
        this.questions.set(questions);
        // Only once, so a later reload does not replace what the officer is typing.
        if (firstLoad && claim.assessment) {
          const { coverageConfirmed, reserveAmount, notes } = claim.assessment;
          this.assessment.setValue({ coverageConfirmed, reserveAmount, notes: notes ?? '' });
        }
      },
      error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
    });
  }
}
