import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { ManagementComponent } from './pages/management/management.component';
import { ReservationsComponent } from './pages/reservations/reservations.component';
import { HousekeepingComponent } from './pages/housekeeping/housekeeping.component';
export const routes: Routes = [
  { path: '', component: DashboardComponent, title: 'Dashboard' },
  { path: 'room-types', component: ManagementComponent, data: { kind: 'room-types' }, title: 'Room types' },
  { path: 'rooms', component: ManagementComponent, data: { kind: 'rooms' }, title: 'Rooms' },
  { path: 'guests', component: ManagementComponent, data: { kind: 'guests' }, title: 'Guests' },
  { path: 'reservations', component: ReservationsComponent, title: 'Reservations' },
  { path: 'housekeeping', component: HousekeepingComponent, title: 'Housekeeping' },
  { path: '**', redirectTo: '' }
];
