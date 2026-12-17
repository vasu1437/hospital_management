package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.*;
import com.lnt.hospital.exception.*;
import com.lnt.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AvailabilitySlotService {
    private final AvailabilitySlotRepository slots;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;

    public AvailabilitySlotService(AvailabilitySlotRepository slots, DoctorRepository doctors, AppointmentRepository appointments) {
        this.slots = slots; this.doctors = doctors; this.appointments = appointments;
    }

    @Transactional(readOnly = true)
    public List<SlotView> list(Long doctorId, LocalDate date, SlotStatus status) {
        return slots.findAllByOrderBySlotDateAscStartTimeAsc().stream()
                .filter(s -> doctorId == null || s.getDoctor().getDoctorId().equals(doctorId))
                .filter(s -> date == null || s.getSlotDate().equals(date))
                .filter(s -> status == null || s.getSlotStatus() == status)
                .map(ApiMapper::slot).toList();
    }

    @Transactional(readOnly = true)
    public SlotView get(Long id) { return ApiMapper.slot(require(id)); }

    @Transactional
    public SlotView create(SlotRequest r) {
        Doctor doctor = activeDoctor(r.doctorId());
        validateTime(r.slotDate(), r.startTime(), r.endTime());
        if (slots.hasOverlap(doctor.getDoctorId(), r.slotDate(), r.startTime(), r.endTime(), null)) {
            throw new BusinessRuleException("This time overlaps another slot for the selected doctor.");
        }
        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setDoctor(doctor); slot.setSlotDate(r.slotDate()); slot.setStartTime(r.startTime()); slot.setEndTime(r.endTime());
        slot.setSlotStatus(SlotStatus.AVAILABLE);
        return ApiMapper.slot(slots.save(slot));
    }

    @Transactional
    public SlotView update(Long id, SlotRequest r) {
        AvailabilitySlot initial = slots.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found: " + id));
        Long originalDoctorId = initial.getDoctor().getDoctorId();
        java.util.List<Long> doctorIds = java.util.stream.Stream.of(originalDoctorId, r.doctorId())
                .distinct().sorted().toList();
        java.util.Map<Long, Doctor> lockedDoctors = new java.util.HashMap<>();
        for (Long doctorId : doctorIds) {
            Doctor locked = doctors.findByIdForUpdate(doctorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));
            lockedDoctors.put(doctorId, locked);
        }
        Doctor doctor = lockedDoctors.get(r.doctorId());
        if (!doctor.isActive() || !doctor.getDepartment().isActive())
            throw new BusinessRuleException("Only active doctors in active departments can receive availability slots.");

        AvailabilitySlot slot = slots.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found: " + id));
        if (!slot.getDoctor().getDoctorId().equals(originalDoctorId))
            throw new BusinessRuleException("This slot was changed by another request. Refresh and try again.");
        if (slot.getSlotStatus() == SlotStatus.BOOKED) throw new BusinessRuleException("A booked slot cannot be edited. Reschedule or cancel its appointment first.");
        if (slot.getSlotStatus() == SlotStatus.BLOCKED) throw new BusinessRuleException("A blocked slot cannot be edited. Create a new slot instead.");
        if (appointments.existsBySlot_SlotId(id)) throw new BusinessRuleException("A slot with appointment history cannot be edited. Create a new slot to preserve the old appointment details.");
        validateTime(r.slotDate(), r.startTime(), r.endTime());
        if (slots.hasOverlap(doctor.getDoctorId(), r.slotDate(), r.startTime(), r.endTime(), id)) {
            throw new BusinessRuleException("This time overlaps another slot for the selected doctor.");
        }
        slot.setDoctor(doctor); slot.setSlotDate(r.slotDate()); slot.setStartTime(r.startTime()); slot.setEndTime(r.endTime());
        return ApiMapper.slot(slot);
    }

    @Transactional
    public SlotView delete(Long id) {
        AvailabilitySlot slot = slots.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Availability slot not found: " + id));
        if (slot.getSlotStatus() == SlotStatus.BOOKED) throw new BusinessRuleException("Cannot remove a booked slot. Cancel or reschedule its appointment first.");
        boolean hasHistory = appointments.existsBySlot_SlotId(id);
        if (hasHistory) {
            slot.setSlotStatus(SlotStatus.BLOCKED);
            return ApiMapper.slot(slot);
        }
        slots.delete(slot);
        return new SlotView(slot.getSlotId(), slot.getDoctor().getDoctorId(), slot.getDoctor().getFullName(),
                slot.getSlotDate(), slot.getStartTime(), slot.getEndTime(), SlotStatus.BLOCKED);
    }

    private Doctor activeDoctor(Long id) {
        Doctor d = doctors.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
        if (!d.isActive() || !d.getDepartment().isActive()) throw new BusinessRuleException("Only active doctors in active departments can receive availability slots.");
        return d;
    }

    private void validateTime(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null) throw new BusinessRuleException("Date, start time and end time are required.");
        if (date.isBefore(LocalDate.now())) throw new BusinessRuleException("Availability date cannot be in the past.");
        if (!end.isAfter(start)) throw new BusinessRuleException("End time must be later than start time.");
        if (date.isEqual(LocalDate.now()) && !start.isAfter(LocalTime.now())) throw new BusinessRuleException("A new slot must start in the future.");
    }

    private AvailabilitySlot require(Long id) {
        return slots.findById(id).orElseThrow(() -> new ResourceNotFoundException("Availability slot not found: " + id));
    }
}
