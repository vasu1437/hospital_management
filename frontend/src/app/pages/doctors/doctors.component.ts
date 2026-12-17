import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, getApiError } from '../../core/api.service';
import { Department, Doctor, DoctorRequest } from '../../models';

@Component({ standalone: true, selector: 'app-doctors', imports: [FormsModule], templateUrl: './doctors.component.html' })
export class DoctorsComponent implements OnInit {
  doctors: Doctor[] = [];
  departments: Department[] = [];
  search = '';
  editingId: number | null = null;
  expandedId: number | null = null;
  error = '';
  message = '';
  loading = false;
  form: DoctorRequest = this.emptyForm();

  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); this.loadDepartments(); }
  get activeDepartments(): Department[] { return this.departments.filter(d => d.active); }
  get filtered(): Doctor[] {
    const q = this.search.trim().toLowerCase();
    return !q ? this.doctors : this.doctors.filter(d => `${d.doctorCode} ${d.fullName} ${d.departmentName} ${d.email ?? ''}`.toLowerCase().includes(q));
  }
  load(): void { this.loading = true; this.api.doctors().subscribe({ next: d => { this.doctors = d; this.loading = false; }, error: e => { this.error = getApiError(e); this.loading = false; } }); }
  loadDepartments(): void { this.api.departments().subscribe({ next: d => this.departments = d, error: e => this.error = getApiError(e) }); }
  save(): void {
    this.error = ''; this.message = '';
    const call = this.editingId === null ? this.api.createDoctor(this.form) : this.api.updateDoctor(this.editingId, this.form);
    call.subscribe({ next: () => { this.message = this.editingId === null ? 'Doctor created successfully.' : 'Doctor updated successfully.'; this.reset(); this.load(); }, error: e => this.error = getApiError(e) });
  }
  toggleDetails(id: number): void { this.expandedId = this.expandedId === id ? null : id; }
  edit(d: Doctor): void {
    this.editingId = d.doctorId;
    this.form = { doctorCode: d.doctorCode, fullName: d.fullName, qualification: d.qualification ?? '', phone: d.phone ?? '', email: d.email ?? '', departmentId: d.departmentId, active: d.active };
    this.error = ''; this.message = '';
  }
  deactivate(d: Doctor): void {
    if (!d.active || !confirm(`Deactivate ${d.fullName}? Existing appointment history will be retained.`)) return;
    this.api.deactivateDoctor(d.doctorId).subscribe({ next: () => { this.message = 'Doctor deactivated; records and appointment history were retained.'; this.load(); }, error: e => this.error = getApiError(e) });
  }
  reset(): void { this.editingId = null; this.form = this.emptyForm(); }
  private emptyForm(): DoctorRequest { return { doctorCode: '', fullName: '', qualification: '', phone: '', email: '', departmentId: 0, active: true }; }
}
