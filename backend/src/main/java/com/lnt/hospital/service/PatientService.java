package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.Patient;
import com.lnt.hospital.exception.*;
import com.lnt.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PatientService {
    private final PatientRepository patients;
    public PatientService(PatientRepository patients) { this.patients = patients; }

    @Transactional(readOnly = true)
    public List<PatientView> list(String search) {
        return patients.findAll().stream()
                .filter(p -> search == null || search.isBlank() ||
                        p.getFullName().toLowerCase().contains(search.toLowerCase()) ||
                        p.getPatientCode().toLowerCase().contains(search.toLowerCase()) ||
                        p.getPhone().contains(search))
                .map(ApiMapper::patient).toList();
    }

    @Transactional(readOnly = true)
    public PatientView get(Long id) { return ApiMapper.patient(require(id)); }

    @Transactional
    public PatientView create(PatientRequest r) {
        if (patients.existsByPatientCodeIgnoreCase(r.patientCode().trim())) throw new BusinessRuleException("Patient code already exists.");
        Patient p = new Patient(); apply(p, r); return ApiMapper.patient(patients.save(p));
    }

    @Transactional
    public PatientView update(Long id, PatientRequest r) {
        Patient p = require(id);
        if (patients.existsByPatientCodeIgnoreCaseAndPatientIdNot(r.patientCode().trim(), id)) throw new BusinessRuleException("Patient code already exists.");
        apply(p, r); return ApiMapper.patient(p);
    }

    @Transactional
    public PatientView deactivate(Long id) {
        Patient p = require(id); p.setActive(false); return ApiMapper.patient(p);
    }

    private void apply(Patient p, PatientRequest r) {
        p.setPatientCode(r.patientCode().trim().toUpperCase());
        p.setFullName(r.fullName().trim());
        p.setDateOfBirth(r.dateOfBirth());
        p.setGender(r.gender());
        p.setPhone(r.phone().trim());
        p.setEmail(r.email() == null || r.email().isBlank() ? null : r.email().trim().toLowerCase());
        p.setAddress(r.address() == null ? null : r.address().trim());
        if (r.active() != null) p.setActive(r.active());
    }

    private Patient require(Long id) {
        return patients.findById(id).orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
    }
}
