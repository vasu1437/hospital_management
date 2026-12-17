package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.*;
import com.lnt.hospital.exception.*;
import com.lnt.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctors;
    private final DepartmentRepository departments;
    private final AvailabilitySlotRepository slots;

    public DoctorService(DoctorRepository doctors, DepartmentRepository departments, AvailabilitySlotRepository slots) {
        this.doctors = doctors;
        this.departments = departments;
        this.slots = slots;
    }

    @Transactional(readOnly = true)
    public List<DoctorView> list(String search, Long departmentId) {
        return doctors.findAll().stream()
                .filter(d -> departmentId == null || d.getDepartment().getDepartmentId().equals(departmentId))
                .filter(d -> search == null || search.isBlank() ||
                        d.getFullName().toLowerCase().contains(search.toLowerCase()) ||
                        d.getDoctorCode().toLowerCase().contains(search.toLowerCase()))
                .map(ApiMapper::doctor).toList();
    }

    @Transactional(readOnly = true)
    public DoctorView get(Long id) { return ApiMapper.doctor(require(id)); }

    @Transactional
    public DoctorView create(DoctorRequest r) {
        String code = r.doctorCode().trim().toUpperCase();
        if (doctors.existsByDoctorCodeIgnoreCase(code)) throw new BusinessRuleException("Doctor code already exists.");
        if (r.email() != null && !r.email().isBlank() && doctors.existsByEmailIgnoreCase(r.email().trim())) throw new BusinessRuleException("Doctor email already exists.");
        Doctor d = new Doctor();
        apply(d, r);
        return ApiMapper.doctor(doctors.save(d));
    }

    @Transactional
    public DoctorView update(Long id, DoctorRequest r) {
        Doctor d = doctors.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
        boolean wasActive = d.isActive();
        if (doctors.existsByDoctorCodeIgnoreCaseAndDoctorIdNot(r.doctorCode().trim(), id)) throw new BusinessRuleException("Doctor code already exists.");
        if (r.email() != null && !r.email().isBlank() && doctors.existsByEmailIgnoreCaseAndDoctorIdNot(r.email().trim(), id)) throw new BusinessRuleException("Doctor email already exists.");
        apply(d, r);
        if (wasActive && !d.isActive()) slots.findByDoctorDoctorId(id).stream()
                .filter(slot -> slot.getSlotStatus() == SlotStatus.AVAILABLE)
                .forEach(slot -> slot.setSlotStatus(SlotStatus.BLOCKED));
        return ApiMapper.doctor(d);
    }

    @Transactional
    public DoctorView deactivate(Long id) {
        Doctor d = doctors.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
        d.setActive(false);
        slots.findByDoctorDoctorId(id).stream().filter(slot -> slot.getSlotStatus() == SlotStatus.AVAILABLE)
                .forEach(slot -> slot.setSlotStatus(SlotStatus.BLOCKED));
        return ApiMapper.doctor(d);
    }

    private void apply(Doctor d, DoctorRequest r) {
        Department department = departments.findById(r.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + r.departmentId()));
        if (!department.isActive()) throw new BusinessRuleException("Cannot assign a doctor to an inactive department.");
        d.setDoctorCode(r.doctorCode().trim().toUpperCase());
        d.setFullName(r.fullName().trim());
        d.setQualification(r.qualification() == null ? null : r.qualification().trim());
        d.setPhone(r.phone() == null ? null : r.phone().trim());
        d.setEmail(r.email() == null || r.email().isBlank() ? null : r.email().trim().toLowerCase());
        d.setDepartment(department);
        if (r.active() != null) d.setActive(r.active());
    }

    private Doctor require(Long id) {
        return doctors.findById(id).orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
    }
}
