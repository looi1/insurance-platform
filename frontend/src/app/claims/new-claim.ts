import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { errorMessage } from '../api-error';
import { ClaimService, ClaimType } from './claim.service';

/** The browser checks required fields, and the API checks everything again. */
@Component({
  selector: 'app-new-claim',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './new-claim.html',
})
export class NewClaim {
  private readonly claimService = inject(ClaimService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);

  protected readonly error = signal('');
  protected readonly busy = signal(false);
  protected readonly form = this.formBuilder.nonNullable.group({
    type: this.formBuilder.nonNullable.control<ClaimType>('MOTOR'),
    policyNumber: '',
    estimatedAmount: this.formBuilder.control<number | null>(null),
    incidentDate: '',
    incidentLocation: '',
    description: '',
    vehicleRegistration: '',
    propertyAddress: '',
    propertyPostcode: '',
  });

  protected submit(): void {
    const claim = this.form.getRawValue();
    const motor = claim.type === 'MOTOR';
    this.busy.set(true);
    this.error.set('');
    this.claimService
      .submit({
        ...claim,
        vehicleRegistration: motor ? claim.vehicleRegistration : null,
        propertyAddress: motor ? null : claim.propertyAddress,
        propertyPostcode: motor ? null : claim.propertyPostcode,
      })
      .subscribe({
        next: (saved) => void this.router.navigate(['/claims', saved.id]),
        error: (error: HttpErrorResponse) => {
          this.busy.set(false);
          this.error.set(errorMessage(error));
        },
      });
  }
}
