import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, getApiError, localDateString } from '../../core/api.service';
import { Patient, PatientRequest } from '../../models';

@Component({ standalone: true, selector: 'app-patients', imports: [FormsModule], templateUrl: './patients.component.html' })
export class PatientsComponent implements OnInit {
  patients: Patient[] = [];
  search = '';
  editingId: number | null = null;
  expandedId: number | null = null;
  error = '';
  message = '';
  loading = false;
  readonly maxDateOfBirth = this.yesterday();
  form: PatientRequest = this.emptyForm();

  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); }
  get filtered(): Patient[] {
    const q = this.search.trim().toLowerCase();
    return !q ? this.patients : this.patients.filter(p => `${p.patientCode} ${p.fullName} ${p.phone} ${p.email ?? ''}`.toLowerCase().includes(q));
  }
  load(): void { this.loading = true; this.api.patients().subscribe({ next: p => { this.patients = p; this.loading = false; }, error: e => { this.error = getApiError(e); this.loading = false; } }); }
  save(): void {
    this.error = ''; this.message = '';
    const call = this.editingId === null ? this.api.createPatient(this.form) : this.api.updatePatient(this.editingId, this.form);
    call.subscribe({ next: () => { this.message = this.editingId === null ? 'Patient registered successfully.' : 'Patient details updated successfully.'; this.reset(); this.load(); }, error: e => this.error = getApiError(e) });
  }
  toggleDetails(id: number): void { this.expandedId = this.expandedId === id ? null : id; }
  edit(p: Patient): void {
    this.editingId = p.patientId;
    this.form = { patientCode: p.patientCode, fullName: p.fullName, dateOfBirth: p.dateOfBirth, gender: p.gender, phone: p.phone, email: p.email ?? '', address: p.address ?? '', active: p.active };
    this.error = ''; this.message = '';
  }
  deactivate(p: Patient): void {
    if (!p.active || !confirm(`Deactivate ${p.fullName}? Their appointment history will be retained.`)) return;
    this.api.deactivatePatient(p.patientId).subscribe({ next: () => { this.message = 'Patient deactivated; appointment history was retained.'; this.load(); }, error: e => this.error = getApiError(e) });
  }
  reset(): void { this.editingId = null; this.form = this.emptyForm(); }
  private yesterday(): string { const date = new Date(); date.setDate(date.getDate() - 1); return localDateString(date); }
  private emptyForm(): PatientRequest { return { patientCode: '', fullName: '', dateOfBirth: '', gender: '', phone: '', email: '', address: '', active: true }; }
}
