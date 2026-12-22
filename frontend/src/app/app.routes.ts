import { Routes } from '@angular/router';
import { claimantGuard, staffGuard } from './auth/auth.guard';
import { Login } from './auth/login';
import { MyClaims } from './claims/my-claims';
import { StaffHome } from './staff/staff-home';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'claims', component: MyClaims, canActivate: [claimantGuard] },
  { path: 'staff', component: StaffHome, canActivate: [staffGuard] },
  { path: '**', redirectTo: 'claims' },
];
