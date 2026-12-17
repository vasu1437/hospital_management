package com.lnt.hospital.repository;

import com.lnt.hospital.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Doctor d where d.doctorId = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") Long id);
    boolean existsByDoctorCodeIgnoreCase(String code);
    boolean existsByDoctorCodeIgnoreCaseAndDoctorIdNot(String code, Long id);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndDoctorIdNot(String email, Long id);
    List<Doctor> findByFullNameContainingIgnoreCaseOrDoctorCodeContainingIgnoreCase(String name, String code);
    List<Doctor> findByDepartmentDepartmentId(Long departmentId);
}
