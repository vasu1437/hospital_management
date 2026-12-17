import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, getApiError } from '../../core/api.service';
import { Department, DepartmentRequest } from '../../models';

@Component({
  standalone: true,
  selector: 'app-departments',
  imports: [FormsModule],
  templateUrl: './departments.component.html'
})
export class DepartmentsComponent implements OnInit {
  departments: Department[] = [];
  search = '';
  editingId: number | null = null;
  expandedId: number | null = null;
  loading = false;
  error = '';
  message = '';
  form: DepartmentRequest = this.emptyForm();

  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); }

  get filtered(): Department[] {
    const q = this.search.trim().toLowerCase();
    return !q ? this.departments : this.departments.filter(d =>
      `${d.departmentCode} ${d.departmentName} ${d.location ?? ''}`.toLowerCase().includes(q));
  }
  load(): void {
    this.loading = true;
    this.api.departments().subscribe({ next: data => { this.departments = data; this.loading = false; }, error: e => { this.error = getApiError(e); this.loading = false; } });
  }
  save(): void {
    this.error = ''; this.message = '';
    const request = this.editingId === null ? this.api.createDepartment(this.form) : this.api.updateDepartment(this.editingId, this.form);
    request.subscribe({ next: () => { this.message = this.editingId === null ? 'Department created successfully.' : 'Department updated successfully.'; this.reset(); this.load(); }, error: e => this.error = getApiError(e) });
  }
  toggleDetails(id: number): void { this.expandedId = this.expandedId === id ? null : id; }
  edit(item: Department): void {
    this.editingId = item.departmentId;
    this.form = { departmentCode: item.departmentCode, departmentName: item.departmentName, location: item.location ?? '', active: item.active };
    this.error = ''; this.message = '';
  }
  deactivate(item: Department): void {
    if (!item.active || !confirm(`Deactivate ${item.departmentName}? Its doctors will also be deactivated.`)) return;
    this.api.deactivateDepartment(item.departmentId).subscribe({ next: () => { this.message = 'Department deactivated. Existing records were preserved.'; this.load(); }, error: e => this.error = getApiError(e) });
  }
  reset(): void { this.editingId = null; this.form = this.emptyForm(); }
  private emptyForm(): DepartmentRequest { return { departmentCode: '', departmentName: '', location: '', active: true }; }
}
