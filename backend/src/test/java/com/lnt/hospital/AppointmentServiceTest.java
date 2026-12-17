package com.lnt.hospital;

import com.lnt.hospital.dto.ApiDtos.AppointmentRequest;
import com.lnt.hospital.entity.*;
import com.lnt.hospital.exception.BusinessRuleException;
import com.lnt.hospital.repository.*;
import com.lnt.hospital.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock private AppointmentRepository appointments;
    @Mock private AvailabilitySlotRepository slots;
    @Mock private PatientRepository patients;
    @InjectMocks private AppointmentService service;

    @Test
    void rejectsBookingWhenSlotIsAlreadyBooked() {
        Patient patient = new Patient(); patient.setActive(true);
        AvailabilitySlot slot = new AvailabilitySlot(); slot.setSlotStatus(SlotStatus.BOOKED);
        when(patients.findById(1L)).thenReturn(Optional.of(patient));
        when(slots.findByIdForUpdate(10L)).thenReturn(Optional.of(slot));

        assertThrows(BusinessRuleException.class, () -> service.book(new AppointmentRequest(1L, 10L, "General consultation")));
        verify(appointments, never()).save(any(Appointment.class));
    }

    @Test
    void rejectsBookingWhenActiveBookingExistsEvenIfSlotStatusIsStale() {
        Patient patient = new Patient(); patient.setActive(true);
        Department department = new Department(); department.setActive(true);
        Doctor doctor = new Doctor(); doctor.setActive(true); doctor.setDepartment(department);
        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setSlotId(10L);
        slot.setSlotStatus(SlotStatus.AVAILABLE); slot.setDoctor(doctor);
        slot.setSlotDate(LocalDate.now().plusDays(2)); slot.setStartTime(LocalTime.of(10, 0));
        when(patients.findById(1L)).thenReturn(Optional.of(patient));
        when(slots.findByIdForUpdate(10L)).thenReturn(Optional.of(slot));
        when(appointments.hasActiveBookingForSlot(10L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.book(new AppointmentRequest(1L, 10L, "General consultation")));
        verify(appointments, never()).save(any(Appointment.class));
    }

    @Test
    void rejectsBookingForInactivePatient() {
        Patient patient = new Patient(); patient.setActive(false);
        when(patients.findById(1L)).thenReturn(Optional.of(patient));

        assertThrows(BusinessRuleException.class, () -> service.book(new AppointmentRequest(1L, 10L, "General consultation")));
        verify(slots, never()).findByIdForUpdate(any());
    }
}
