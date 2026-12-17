import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, getApiError, localDateString } from '../../core/api.service';
import { AvailabilitySlot, Doctor, SlotRequest, SlotStatus } from '../../models';

@Component({ standalone: true, selector: 'app-slots', imports: [FormsModule], templateUrl: './slots.component.html' })
export class SlotsComponent implements OnInit {
  slots: AvailabilitySlot[] = [];
  doctors: Doctor[] = [];
  editingId: number | null = null;
  expandedId: number | null = null;
  search = '';
  error = '';
  message = '';
  loading = false;
  readonly minDate = localDateString();
  form: SlotRequest = this.emptyForm();

  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); this.loadDoctors(); }
  get activeDoctors(): Doctor[] { return this.doctors.filter(d => d.active); }
  get filtered(): AvailabilitySlot[] {
    const q = this.search.trim().toLowerCase();
    return !q ? this.slots : this.slots.filter(s => `${s.doctorName} ${s.slotDate} ${s.slotStatus}`.toLowerCase().includes(q));
  }
  load(): void { this.loading = true; this.api.slots().subscribe({ next: s => { this.slots = s; this.loading = false; }, error: e => { this.error = getApiError(e); this.loading = false; } }); }
  loadDoctors(): void { this.api.doctors().subscribe({ next: d => this.doctors = d, error: e => this.error = getApiError(e) }); }
  save(): void {
    this.error = ''; this.message = '';
    const call = this.editingId === null ? this.api.createSlot(this.form) : this.api.updateSlot(this.editingId, this.form);
    call.subscribe({ next: () => { this.message = this.editingId === null ? 'Availability slot created.' : 'Availability slot updated.'; this.reset(); this.load(); }, error: e => this.error = getApiError(e) });
  }
  toggleDetails(id: number): void { this.expandedId = this.expandedId === id ? null : id; }
  edit(slot: AvailabilitySlot): void {
    this.editingId = slot.slotId;
    this.form = { doctorId: slot.doctorId, slotDate: slot.slotDate, startTime: slot.startTime.slice(0, 5), endTime: slot.endTime.slice(0, 5), slotStatus: 'AVAILABLE' };
    this.error = ''; this.message = '';
  }
  remove(slot: AvailabilitySlot): void {
    if (slot.slotStatus === 'BOOKED') return;
    if (!confirm(`Remove/block this slot for ${slot.doctorName} on ${slot.slotDate}?`)) return;
    this.api.deleteSlot(slot.slotId).subscribe({ next: () => { this.message = 'Slot removed or blocked. Existing appointment history was preserved.'; this.load(); }, error: e => this.error = getApiError(e) });
  }
  reset(): void { this.editingId = null; this.form = this.emptyForm(); }
  statusLabel(status: SlotStatus): string { return status.toLowerCase(); }
  private emptyForm(): SlotRequest {
    const tomorrow = new Date(); tomorrow.setDate(tomorrow.getDate() + 1);
    return { doctorId: 0, slotDate: localDateString(tomorrow), startTime: '09:00', endTime: '09:30', slotStatus: 'AVAILABLE' };
  }
}
