package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.Department;
import com.lnt.hospital.entity.Doctor;
import com.lnt.hospital.exception.*;
import com.lnt.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository departments;
    private final DoctorRepository doctors;
    private final AvailabilitySlotRepository slots;

    public DepartmentService(DepartmentRepository departments, DoctorRepository doctors, AvailabilitySlotRepository slots) {
        this.departments = departments;
        this.doctors = doctors;
        this.slots = slots;
    }

    @Transactional(readOnly = true)
    public List<DepartmentView> list(String search) {
        return departments.findAll().stream()
                .filter(d -> search == null || search.isBlank() ||
                        d.getDepartmentName().toLowerCase().contains(search.toLowerCase()) ||
                        d.getDepartmentCode().toLowerCase().contains(search.toLowerCase()))
                .map(ApiMapper::department).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentView get(Long id) { return ApiMapper.department(require(id)); }

    @Transactional
    public DepartmentView create(DepartmentRequest request) {
        String code = request.departmentCode().trim().toUpperCase();
        String name = request.departmentName().trim();
        if (departments.existsByDepartmentCodeIgnoreCase(code)) throw new BusinessRuleException("Department code already exists.");
        if (departments.existsByDepartmentNameIgnoreCase(name)) throw new BusinessRuleException("Department name already exists.");
        Department d = new Department();
        apply(d, request);
        return ApiMapper.department(departments.save(d));
    }

    @Transactional
    public DepartmentView update(Long id, DepartmentRequest request) {
        Department d = require(id);
        boolean wasActive = d.isActive();
        String code = request.departmentCode().trim().toUpperCase();
        String name = request.departmentName().trim();
        if (departments.existsByDepartmentCodeIgnoreCaseAndDepartmentIdNot(code, id)) throw new BusinessRuleException("Department code already exists.");
        if (departments.existsByDepartmentNameIgnoreCaseAndDepartmentIdNot(name, id)) throw new BusinessRuleException("Department name already exists.");
        apply(d, request);
        if (wasActive && !d.isActive()) deactivateDoctorsAndSlots(id);
        return ApiMapper.department(d);
    }

    @Transactional
    public DepartmentView deactivate(Long id) {
        Department d = require(id);
        d.setActive(false);
        deactivateDoctorsAndSlots(id);
        return ApiMapper.department(d);
    }

    private void deactivateDoctorsAndSlots(Long departmentId) {
        for (Doctor item : doctors.findByDepartmentDepartmentId(departmentId).stream()
                .sorted(java.util.Comparator.comparing(Doctor::getDoctorId)).toList()) {
            Doctor doctor = doctors.findByIdForUpdate(item.getDoctorId()).orElse(item);
            doctor.setActive(false);
            slots.findByDoctorDoctorId(doctor.getDoctorId()).stream()
                    .filter(slot -> slot.getSlotStatus() == com.lnt.hospital.entity.SlotStatus.AVAILABLE)
                    .forEach(slot -> slot.setSlotStatus(com.lnt.hospital.entity.SlotStatus.BLOCKED));
        }
    }

    private void apply(Department d, DepartmentRequest r) {
        d.setDepartmentCode(r.departmentCode().trim().toUpperCase());
        d.setDepartmentName(r.departmentName().trim());
        d.setLocation(r.location() == null ? null : r.location().trim());
        if (r.active() != null) d.setActive(r.active());
    }

    private Department require(Long id) {
        return departments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
    }
}
