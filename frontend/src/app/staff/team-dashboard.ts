import { CurrencyPipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { Dashboard } from './staff.service';

/** Workload (open claims and exposure) and performance (closed claims and time to decide). */
@Component({
  selector: 'app-team-dashboard',
  imports: [CurrencyPipe],
  templateUrl: './team-dashboard.html',
})
export class TeamDashboard {
  readonly dashboard = input.required<Dashboard>();

  protected readonly openClaims = computed(() =>
    this.dashboard().officers.reduce((total, officer) => total + officer.openClaims, 0),
  );
  protected readonly exposure = computed(() =>
    this.dashboard().officers.reduce((total, officer) => total + officer.exposure, 0),
  );
}
