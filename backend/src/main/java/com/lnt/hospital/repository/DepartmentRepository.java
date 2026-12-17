package com.lnt.hospital.repository;

import com.lnt.hospital.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByDepartmentCodeIgnoreCase(String code);
    boolean existsByDepartmentNameIgnoreCase(String name);
    boolean existsByDepartmentCodeIgnoreCaseAndDepartmentIdNot(String code, Long id);
    boolean existsByDepartmentNameIgnoreCaseAndDepartmentIdNot(String name, Long id);
    List<Department> findByDepartmentNameContainingIgnoreCaseOrDepartmentCodeContainingIgnoreCase(String name, String code);
}
