export interface Department {
  departmentId: number;
  departmentCode: string;
  departmentName: string;
  location: string | null;
  active: boolean;
}
export interface DepartmentRequest {
  departmentCode: string;
  departmentName: string;
  location: string;
  active: boolean;
}

export interface Doctor {
  doctorId: number;
  doctorCode: string;
  fullName: string;
  qualification: string | null;
  phone: string | null;
  email: string | null;
  departmentId: number;
  departmentName: string;
  active: boolean;
}
export interface DoctorRequest {
  doctorCode: string;
  fullName: string;
  qualification: string;
  phone: string;
  email: string;
  departmentId: number;
  active: boolean;
}

export interface Patient {
  patientId: number;
  patientCode: string;
  fullName: string;
  dateOfBirth: string;
  gender: string;
  phone: string;
  email: string | null;
  address: string | null;
  active: boolean;
}
export interface PatientRequest {
  patientCode: string;
  fullName: string;
  dateOfBirth: string;
  gender: string;
  phone: string;
  email: string;
  address: string;
  active: boolean;
}

export type SlotStatus = 'AVAILABLE' | 'BOOKED' | 'BLOCKED';
export interface AvailabilitySlot {
  slotId: number;
  doctorId: number;
  doctorName: string;
  slotDate: string;
  startTime: string;
  endTime: string;
  slotStatus: SlotStatus;
}
export interface SlotRequest {
  doctorId: number;
  slotDate: string;
  startTime: string;
  endTime: string;
  slotStatus: SlotStatus;
}

export type AppointmentStatus = 'BOOKED' | 'RESCHEDULED' | 'CANCELLED' | 'COMPLETED' | 'NO_SHOW';
export interface Appointment {
  appointmentId: number;
  appointmentNumber: string;
  patientId: number;
  patientName: string;
  doctorId: number;
  doctorName: string;
  slotId: number;
  appointmentDate: string;
  startTime: string;
  endTime: string;
  reasonForVisit: string | null;
  status: AppointmentStatus;
  createdAt: string;
}
export interface AppointmentRequest {
  patientId: number;
  slotId: number;
  reasonForVisit: string;
}
export interface DashboardSummary {
  departments: number;
  activeDoctors: number;
  activePatients: number;
  availableSlots: number;
  todayAppointments: number;
  todaysSchedule: Appointment[];
}
