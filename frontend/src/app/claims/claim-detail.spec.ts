import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { ClaimDetail } from './claim-detail';
import { ClaimStatus, Decision, Question } from './claim.service';

describe('ClaimDetail', () => {
  let backend: HttpTestingController;
  let fixture: ComponentFixture<ClaimDetail>;
  let element: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '1' }) } },
        },
      ],
    });
    backend = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ClaimDetail);
    element = fixture.nativeElement;
  });

  it('shows the officer’s question when information is needed', async () => {
    const question = { id: 'q', question: 'Was anyone hurt?', askedAt: '', answer: null };
    await respond('INFO_REQUESTED', [question]);

    expect(element.querySelector('label[for=answer]')?.textContent).toContain('Was anyone hurt?');
  });

  it('sends the answer without reloading the page', async () => {
    await respond('INFO_REQUESTED', [{ id: 'q', question: 'Hurt?', askedAt: '', answer: null }]);
    const answer = element.querySelector<HTMLTextAreaElement>('#answer')!;
    answer.value = 'No';
    answer.dispatchEvent(new Event('input'));
    const submit = new Event('submit', { cancelable: true });
    element.querySelector('form')!.dispatchEvent(submit);

    const request = backend.expectOne('/api/claims/1/questions/q/answer').request;
    expect(request.body).toEqual({ answer: 'No' });
    expect(submit.defaultPrevented).toBe(true);
  });

  it('accepts the amount shown on screen', async () => {
    await respond('APPROVED', [], { approvedAmount: 2000, reason: null });
    element.querySelector<HTMLButtonElement>('section button')!.click();

    const request = backend.expectOne('/api/claims/1/decision/accept').request;
    expect(request.body).toEqual({ approvedAmount: 2000 });
  });

  it('offers no reply to a rejected claim', async () => {
    await respond('REJECTED', [], { approvedAmount: null, reason: 'Not covered' });

    expect(element.textContent).toContain('Not covered');
    expect(element.querySelector('button')).toBeNull();
  });

  async function respond(
    status: ClaimStatus,
    questions: Question[],
    decision?: Decision,
  ): Promise<void> {
    backend.expectOne('/api/claims/1').flush({ status, type: 'MOTOR', incidentDate: '2026-12-01' });
    backend.expectOne('/api/claims/1/questions').flush(questions);
    if (decision) {
      backend.expectOne('/api/claims/1/decision').flush(decision);
    }
    await fixture.whenStable();
  }
});
