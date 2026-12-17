package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.*;
import com.lnt.hospital.exception.*;
import com.lnt.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final AvailabilitySlotRepository slots;
    private final PatientRepository patients;

    public AppointmentService(AppointmentRepository appointments, AvailabilitySlotRepository slots, PatientRepository patients) {
        this.appointments = appointments; this.slots = slots; this.patients = patients;
    }

    @Transactional(readOnly = true)
    public List<AppointmentView> list(AppointmentStatus status, LocalDate date) {
        return appointments.findAllByOrderByCreatedAtDesc().stream()
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> date == null || a.getSlot().getSlotDate().equals(date))
                .map(ApiMapper::appointment).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentView get(Long id) { return ApiMapper.appointment(require(id)); }

    @Transactional
    public AppointmentView book(AppointmentRequest request) {
        Patient patient = activePatient(request.patientId());
        AvailabilitySlot slot = lockSlot(request.slotId());
        ensureBookable(slot);
        slot.setSlotStatus(SlotStatus.BOOKED);
        Appointment appointment = new Appointment();
        appointment.setAppointmentNumber(newAppointmentNumber());
        appointment.setPatient(patient);
        appointment.setDoctor(slot.getDoctor());
        appointment.setSlot(slot);
        appointment.setAppointmentDate(slot.getSlotDate());
        appointment.setReasonForVisit(cleanReason(request.reasonForVisit()));
        appointment.setStatus(AppointmentStatus.BOOKED);
        return ApiMapper.appointment(appointments.save(appointment));
    }

    @Transactional
    public AppointmentView update(Long id, AppointmentRequest request) {
        Appointment current = appointments.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        ensureBooked(current);
        Patient patient = activePatient(request.patientId());
        if (current.getSlot().getSlotId().equals(request.slotId())) {
            current.setPatient(patient);
            current.setReasonForVisit(cleanReason(request.reasonForVisit()));
            return ApiMapper.appointment(current);
        }
        AppointmentView moved = rescheduleLocked(current, request.slotId());
        Appointment replacement = appointments.findById(moved.appointmentId()).orElseThrow();
        replacement.setPatient(patient);
        replacement.setReasonForVisit(cleanReason(request.reasonForVisit()));
        return ApiMapper.appointment(replacement);
    }

    @Transactional
    public AppointmentView reschedule(Long id, Long newSlotId) {
        Appointment current = appointments.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        ensureBooked(current);
        return rescheduleLocked(current, newSlotId);
    }

    private AppointmentView rescheduleLocked(Appointment current, Long newSlotId) {
        if (!current.getPatient().isActive()) throw new BusinessRuleException("An inactive patient appointment cannot be rescheduled. Contact administration.");
        if (current.getSlot().getSlotId().equals(newSlotId)) return ApiMapper.appointment(current);
        AvailabilitySlot target = lockSlot(newSlotId);
        ensureBookable(target);
        AvailabilitySlot oldSlot = slots.findByIdForUpdate(current.getSlot().getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Original availability slot not found."));
        if (oldSlot.getSlotStatus() == SlotStatus.BOOKED) releaseSlot(oldSlot);
        current.setStatus(AppointmentStatus.RESCHEDULED);

        target.setSlotStatus(SlotStatus.BOOKED);
        Appointment replacement = new Appointment();
        replacement.setAppointmentNumber(newAppointmentNumber());
        replacement.setPatient(current.getPatient());
        replacement.setDoctor(target.getDoctor());
        replacement.setSlot(target);
        replacement.setAppointmentDate(target.getSlotDate());
        replacement.setReasonForVisit(current.getReasonForVisit());
        replacement.setStatus(AppointmentStatus.BOOKED);
        return ApiMapper.appointment(appointments.save(replacement));
    }

    @Transactional
    public AppointmentView cancel(Long id) {
        Appointment appointment = appointments.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        ensureBooked(appointment);
        AvailabilitySlot slot = slots.findByIdForUpdate(appointment.getSlot().getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found."));
        if (slot.getSlotStatus() == SlotStatus.BOOKED) releaseSlot(slot);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return ApiMapper.appointment(appointment);
    }

    @Transactional
    public AppointmentView changeStatus(Long id, AppointmentStatus nextStatus) {
        Appointment appointment = appointments.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        ensureBooked(appointment);
        if (nextStatus != AppointmentStatus.COMPLETED && nextStatus != AppointmentStatus.NO_SHOW) {
            throw new BusinessRuleException("Only COMPLETED or NO_SHOW can be set through the status endpoint. Use cancellation to cancel an appointment.");
        }
        LocalDate appointmentDate = appointment.getSlot().getSlotDate();
        boolean isFuture = appointmentDate.isAfter(LocalDate.now()) ||
                (appointmentDate.isEqual(LocalDate.now()) && appointment.getSlot().getStartTime().isAfter(LocalTime.now()));
        if (isFuture) throw new BusinessRuleException("A future appointment cannot be marked completed or no-show.");
        appointment.setStatus(nextStatus);
        return ApiMapper.appointment(appointment);
    }

    private void ensureBookable(AvailabilitySlot slot) {
        if (slot.getSlotStatus() != SlotStatus.AVAILABLE) throw new BusinessRuleException("This slot is not available. Refresh the list and choose another slot.");
        if (!slot.getDoctor().isActive() || !slot.getDoctor().getDepartment().isActive()) throw new BusinessRuleException("The selected doctor or department is inactive.");
        LocalDate date = slot.getSlotDate();
        if (date.isBefore(LocalDate.now()) || (date.isEqual(LocalDate.now()) && !slot.getStartTime().isAfter(LocalTime.now()))) {
            throw new BusinessRuleException("The selected appointment slot is in the past.");
        }
        if (appointments.hasActiveBookingForSlot(slot.getSlotId())) throw new BusinessRuleException("This slot already has an active appointment.");
    }

    private void releaseSlot(AvailabilitySlot slot) {
        boolean doctorAvailable = slot.getDoctor().isActive() && slot.getDoctor().getDepartment().isActive();
        boolean timeStillFuture = slot.getSlotDate().isAfter(LocalDate.now()) ||
                (slot.getSlotDate().isEqual(LocalDate.now()) && slot.getStartTime().isAfter(LocalTime.now()));
        slot.setSlotStatus(doctorAvailable && timeStillFuture ? SlotStatus.AVAILABLE : SlotStatus.BLOCKED);
    }

    private Patient activePatient(Long id) {
        Patient patient = patients.findById(id).orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
        if (!patient.isActive()) throw new BusinessRuleException("Inactive patients cannot create or modify bookings.");
        return patient;
    }

    private AvailabilitySlot lockSlot(Long id) {
        return slots.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Availability slot not found: " + id));
    }

    private void ensureBooked(Appointment appointment) {
        if (appointment.getStatus() != AppointmentStatus.BOOKED) throw new BusinessRuleException("Only booked appointments can be modified. Current status: " + appointment.getStatus());
    }

    private String cleanReason(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    private String newAppointmentNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "APT-" + date + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private Appointment require(Long id) {
        return appointments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }
}
