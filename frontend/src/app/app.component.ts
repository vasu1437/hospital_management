import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.component.html'
})
export class AppComponent {
  readonly navigation = [
    { label: 'Overview', path: '/', icon: '◫' },
    { label: 'Departments', path: '/departments', icon: '▦' },
    { label: 'Doctors', path: '/doctors', icon: '✚' },
    { label: 'Patients', path: '/patients', icon: '♙' },
    { label: 'Availability', path: '/availability', icon: '▣' },
    { label: 'Appointments', path: '/appointments', icon: '▤' }
  ];
}
