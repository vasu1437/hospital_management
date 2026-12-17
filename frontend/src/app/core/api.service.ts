import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Appointment, AppointmentRequest, AppointmentStatus, AvailabilitySlot, DashboardSummary,
  Department, DepartmentRequest, Doctor, DoctorRequest, Patient, PatientRequest,
  SlotRequest, SlotStatus
} from '../models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly baseUrl = 'http://localhost:8080/api';
  constructor(private readonly http: HttpClient) {}

  dashboard(): Observable<DashboardSummary> { return this.http.get<DashboardSummary>(`${this.baseUrl}/dashboard`); }

  departments(search = ''): Observable<Department[]> {
    const params = search ? new HttpParams().set('search', search) : undefined;
    return this.http.get<Department[]>(`${this.baseUrl}/departments`, { params });
  }
  createDepartment(body: DepartmentRequest): Observable<Department> { return this.http.post<Department>(`${this.baseUrl}/departments`, body); }
  updateDepartment(id: number, body: DepartmentRequest): Observable<Department> { return this.http.put<Department>(`${this.baseUrl}/departments/${id}`, body); }
  deactivateDepartment(id: number): Observable<Department> { return this.http.delete<Department>(`${this.baseUrl}/departments/${id}`); }

  doctors(search = ''): Observable<Doctor[]> {
    const params = search ? new HttpParams().set('search', search) : undefined;
    return this.http.get<Doctor[]>(`${this.baseUrl}/doctors`, { params });
  }
  createDoctor(body: DoctorRequest): Observable<Doctor> { return this.http.post<Doctor>(`${this.baseUrl}/doctors`, body); }
  updateDoctor(id: number, body: DoctorRequest): Observable<Doctor> { return this.http.put<Doctor>(`${this.baseUrl}/doctors/${id}`, body); }
  deactivateDoctor(id: number): Observable<Doctor> { return this.http.delete<Doctor>(`${this.baseUrl}/doctors/${id}`); }

  patients(search = ''): Observable<Patient[]> {
    const params = search ? new HttpParams().set('search', search) : undefined;
    return this.http.get<Patient[]>(`${this.baseUrl}/patients`, { params });
  }
  createPatient(body: PatientRequest): Observable<Patient> { return this.http.post<Patient>(`${this.baseUrl}/patients`, body); }
  updatePatient(id: number, body: PatientRequest): Observable<Patient> { return this.http.put<Patient>(`${this.baseUrl}/patients/${id}`, body); }
  deactivatePatient(id: number): Observable<Patient> { return this.http.delete<Patient>(`${this.baseUrl}/patients/${id}`); }

  slots(status?: SlotStatus): Observable<AvailabilitySlot[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    return this.http.get<AvailabilitySlot[]>(`${this.baseUrl}/availability-slots`, { params });
  }
  createSlot(body: SlotRequest): Observable<AvailabilitySlot> { return this.http.post<AvailabilitySlot>(`${this.baseUrl}/availability-slots`, body); }
  updateSlot(id: number, body: SlotRequest): Observable<AvailabilitySlot> { return this.http.put<AvailabilitySlot>(`${this.baseUrl}/availability-slots/${id}`, body); }
  deleteSlot(id: number): Observable<AvailabilitySlot> { return this.http.delete<AvailabilitySlot>(`${this.baseUrl}/availability-slots/${id}`); }

  appointments(status?: AppointmentStatus): Observable<Appointment[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    return this.http.get<Appointment[]>(`${this.baseUrl}/appointments`, { params });
  }
  bookAppointment(body: AppointmentRequest): Observable<Appointment> { return this.http.post<Appointment>(`${this.baseUrl}/appointments`, body); }
  rescheduleAppointment(id: number, newSlotId: number): Observable<Appointment> {
    return this.http.post<Appointment>(`${this.baseUrl}/appointments/${id}/reschedule`, { newSlotId });
  }
  cancelAppointment(id: number): Observable<Appointment> { return this.http.delete<Appointment>(`${this.baseUrl}/appointments/${id}`); }
}

export function getApiError(error: unknown): string {
  if (typeof error === 'object' && error !== null && 'error' in error) {
    const body = (error as { error?: { message?: string; fieldErrors?: Record<string, string> } }).error;
    if (body?.fieldErrors && Object.keys(body.fieldErrors).length > 0) {
      const details = Object.entries(body.fieldErrors).map(([field, message]) => `${field}: ${message}`).join('; ');
      return `${body.message ?? 'Please correct the input.'} ${details}`;
    }
    if (body?.message) return body.message;
  }
  return 'Unable to complete the request. Check that the backend is running and try again.';
}

export function localDateString(date = new Date()): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}
