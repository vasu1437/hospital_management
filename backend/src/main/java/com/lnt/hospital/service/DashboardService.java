package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.AppointmentStatus;
import com.lnt.hospital.entity.SlotStatus;
import com.lnt.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {
    private final DepartmentRepository departments;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final AvailabilitySlotRepository slots;
    private final AppointmentRepository appointments;

    public DashboardService(DepartmentRepository departments, DoctorRepository doctors, PatientRepository patients,
                            AvailabilitySlotRepository slots, AppointmentRepository appointments) {
        this.departments = departments; this.doctors = doctors; this.patients = patients;
        this.slots = slots; this.appointments = appointments;
    }

    @Transactional(readOnly = true)
    public DashboardView getSummary() {
        LocalDate today = LocalDate.now();
        List<AppointmentView> schedule = appointments.findBySlot_SlotDateOrderBySlot_StartTimeAsc(today).stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .map(ApiMapper::appointment).toList();
        return new DashboardView(
                departments.findAll().stream().filter(d -> d.isActive()).count(),
                doctors.findAll().stream().filter(d -> d.isActive()).count(),
                patients.findAll().stream().filter(p -> p.isActive()).count(),
                slots.countByStatus(SlotStatus.AVAILABLE),
                appointments.countBySlot_SlotDateAndStatus(today, AppointmentStatus.BOOKED),
                schedule);
    }
}
