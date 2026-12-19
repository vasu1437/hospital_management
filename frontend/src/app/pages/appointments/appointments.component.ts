import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, getApiError } from '../../core/api.service';
import { Appointment, AppointmentStatus, AvailabilitySlot, Patient } from '../../models';

@Component({ standalone: true, selector: 'app-appointments', imports: [FormsModule], templateUrl: './appointments.component.html' })
export class AppointmentsComponent implements OnInit {
  appointments: Appointment[] = [];
  patients: Patient[] = [];
  availableSlots: AvailabilitySlot[] = [];
  patientId = 0;
  slotId = 0;
  reasonForVisit = '';
  statusFilter: 'ALL' | AppointmentStatus = 'ALL';
  expandedId: number | null = null;
  rescheduleSelection: Record<number, number> = {};
  error = '';
  message = '';
  loading = false;
  saving = false;

  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); this.loadPatients(); this.loadSlots(); }
  get activePatients(): Patient[] { return this.patients.filter(p => p.active); }
  get filteredAppointments(): Appointment[] {
    return this.statusFilter === 'ALL' ? this.appointments : this.appointments.filter(a => a.status === this.statusFilter);
  }

  load(): void {
    this.loading = true;
    this.api.appointments().subscribe({ next: a => { this.appointments = a; this.loading = false; }, error: e => { this.error = getApiError(e); this.loading = false; } });
  }
  loadPatients(): void { this.api.patients().subscribe({ next: p => this.patients = p, error: e => this.error = getApiError(e) }); }
  loadSlots(): void { this.api.slots('AVAILABLE').subscribe({ next: s => this.availableSlots = s, error: e => this.error = getApiError(e) }); }

  book(): void {
    this.error = ''; this.message = ' ';
    if (!this.patientId || !this.slotId) { this.error = 'Select an active patient and an available appointment slot.'; return; }
    this.saving = true;
    this.api.bookAppointment({ patientId: this.patientId, slotId: this.slotId, reasonForVisit: this.reasonForVisit }).subscribe({
      next: result => { this.message = `Appointment ${result.appointmentNumber} booked successfully.`; this.patientId = 0; this.slotId = 0; this.reasonForVisit = ''; this.saving = false; this.load(); this.loadSlots(); },
      error: e => { this.error = getApiError(e); this.saving = false; this.loadSlots(); }
    });
  }

  toggleDetails(id: number): void { this.expandedId = this.expandedId === id ? null : id; }

  reschedule(item: Appointment): void {
    const target = this.rescheduleSelection[item.appointmentId];
    if (!target) { this.error = 'Choose an available slot before rescheduling.'; return; }
    if (!confirm(`Reschedule ${item.appointmentNumber}? The previous appointment will remain in history as RESCHEDULED.`)) return;
    this.error = ''; this.message = '';
    this.api.rescheduleAppointment(item.appointmentId, target).subscribe({
      next: value => { this.message = `Appointment moved. New reference: ${value.appointmentNumber}.`; delete this.rescheduleSelection[item.appointmentId]; this.load(); this.loadSlots(); },
      error: e => { this.error = getApiError(e); this.loadSlots(); }
    });
  }

  cancel(item: Appointment): void {
    if (item.status !== 'BOOKED' || !confirm(`Cancel appointment ${item.appointmentNumber}? The slot will be released.`)) return;
    this.error = ''; this.message = '';
    this.api.cancelAppointment(item.appointmentId).subscribe({ next: () => { this.message = 'Appointment cancelled and its slot released.'; this.load(); this.loadSlots(); }, error: e => this.error = getApiError(e) });
  }

  statusClass(status: AppointmentStatus): string { return status.toLowerCase(); }
}
