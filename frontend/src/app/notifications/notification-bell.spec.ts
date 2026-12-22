import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject, of } from 'rxjs';
import { NotificationBell } from './notification-bell';
import { ClaimNotification, NotificationService } from './notification.service';

describe('NotificationBell', () => {
  let updates: Subject<ClaimNotification[]>;
  let fixture: ComponentFixture<NotificationBell>;
  let element: HTMLElement;
  let reloads: number;

  const first = notification('1', 'Picked up');
  const second = notification('2', 'Approved');

  beforeEach(() => {
    updates = new Subject();
    const reload = new Subject<void>();
    reloads = 0;
    TestBed.configureTestingModule({
      providers: [
        {
          provide: NotificationService,
          useValue: { poll: () => updates, updates: reload, markRead: () => of(undefined) },
        },
      ],
    });
    fixture = TestBed.createComponent(NotificationBell);
    reload.subscribe(() => reloads++);
    element = fixture.nativeElement;
  });

  it('counts existing updates without announcing them', async () => {
    await receive([first]);

    expect(element.querySelector('.badge')?.textContent).toContain('1');
    expect(element.querySelector('.toast')).toBeNull();
    expect(reloads).toBe(0);
  });

  it('announces a new update and asks the page to reload', async () => {
    await receive([first]);
    await receive([second, first]);

    expect(element.querySelector('.toast')?.textContent).toContain('Approved');
    expect(reloads).toBe(1);
  });

  it('announces the first ever update', async () => {
    await receive([]);
    await receive([first]);

    expect(element.querySelector('.toast')?.textContent).toContain('Picked up');
  });

  it('removes the count once an update is read', async () => {
    await receive([first]);
    element.querySelector<HTMLButtonElement>('button')!.click();
    await fixture.whenStable();
    element.querySelector<HTMLButtonElement>('.panel button')!.click();
    await fixture.whenStable();

    expect(element.querySelector('.badge')).toBeNull();
  });

  async function receive(latest: ClaimNotification[]): Promise<void> {
    updates.next(latest);
    await fixture.whenStable();
  }

  function notification(id: string, message: string): ClaimNotification {
    return { id, claimId: 'c', message, createdAt: '2026-12-22T10:00:00Z', read: false };
  }
});
