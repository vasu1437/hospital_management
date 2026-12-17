import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { DepartmentsComponent } from './pages/departments/departments.component';
import { DoctorsComponent } from './pages/doctors/doctors.component';
import { PatientsComponent } from './pages/patients/patients.component';
import { SlotsComponent } from './pages/slots/slots.component';
import { AppointmentsComponent } from './pages/appointments/appointments.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent, title: 'Dashboard | CarePoint' },
  { path: 'departments', component: DepartmentsComponent, title: 'Departments | CarePoint' },
  { path: 'doctors', component: DoctorsComponent, title: 'Doctors | CarePoint' },
  { path: 'patients', component: PatientsComponent, title: 'Patients | CarePoint' },
  { path: 'availability', component: SlotsComponent, title: 'Availability | CarePoint' },
  { path: 'appointments', component: AppointmentsComponent, title: 'Appointments | CarePoint' },
  { path: '**', redirectTo: '' }
];
