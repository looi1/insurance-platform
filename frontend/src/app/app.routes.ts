import { Routes } from '@angular/router';
import { claimantGuard, staffGuard } from './auth/auth.guard';
import { Login } from './auth/login';
import { ClaimDetail } from './claims/claim-detail';
import { MyClaims } from './claims/my-claims';
import { NewClaim } from './claims/new-claim';
import { StaffClaimPage } from './staff/staff-claim';
import { StaffHome } from './staff/staff-home';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'claims', component: MyClaims, canActivate: [claimantGuard] },
  { path: 'claims/new', component: NewClaim, canActivate: [claimantGuard] },
  { path: 'claims/:id', component: ClaimDetail, canActivate: [claimantGuard] },
  { path: 'staff', component: StaffHome, canActivate: [staffGuard] },
  { path: 'staff/claims/:id', component: StaffClaimPage, canActivate: [staffGuard] },
  { path: '**', redirectTo: 'claims' },
];
