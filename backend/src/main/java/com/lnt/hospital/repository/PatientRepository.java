package com.lnt.hospital.repository;

import com.lnt.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    boolean existsByPatientCodeIgnoreCase(String code);
    boolean existsByPatientCodeIgnoreCaseAndPatientIdNot(String code, Long id);
    List<Patient> findByFullNameContainingIgnoreCaseOrPatientCodeContainingIgnoreCaseOrPhoneContaining(String name, String code, String phone);
}
