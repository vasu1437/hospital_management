import { Component, OnInit } from '@angular/core';
import { ApiService, getApiError } from '../../core/api.service';
import { DashboardSummary } from '../../models';
import { RouterLink } from '@angular/router';

@Component({
  standalone: true,
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  summary: DashboardSummary | null = null;
  error = '';
  todayLabel = new Intl.DateTimeFormat('en-IN', { dateStyle: 'full' }).format(new Date());

  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); }

  load(): void {
    this.error = '';
    this.api.dashboard().subscribe({
      next: value => this.summary = value,
      error: err => this.error = getApiError(err)
    });
  }

  trackAppointment(_: number, item: { appointmentId: number }): number { return item.appointmentId; }
}
