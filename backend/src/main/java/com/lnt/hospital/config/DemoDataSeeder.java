package com.lnt.hospital.config;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.lnt.hospital.entity.AvailabilitySlot;
import com.lnt.hospital.entity.Department;
import com.lnt.hospital.entity.Doctor;
import com.lnt.hospital.entity.Patient;
import com.lnt.hospital.entity.SlotStatus;
import com.lnt.hospital.repository.AvailabilitySlotRepository;
import com.lnt.hospital.repository.DepartmentRepository;
import com.lnt.hospital.repository.DoctorRepository;
import com.lnt.hospital.repository.PatientRepository;

@Component
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {
    private final DepartmentRepository departments;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final AvailabilitySlotRepository slots;

    public DemoDataSeeder(DepartmentRepository departments, DoctorRepository doctors,
                          PatientRepository patients, AvailabilitySlotRepository slots) {
        this.departments = departments; this.doctors = doctors; this.patients = patients; this.slots = slots;
    }

    @Override
    public void run(String... args) {
        if (departments.count() > 0 || doctors.count() > 0 || patients.count() > 0 || slots.count() > 0) return;

        Department general = new  Department();
        general.setDepartmentCode("GEN"); general.setDepartmentName("General Medicine"); general.setLocation("Block A");
        departments.save(general);

        Department dental = new Department();
        dental.setDepartmentCode("DEN"); dental.setDepartmentName("Dental Care"); dental.setLocation("Block B");
        departments.save(dental);

        Doctor doctor1 = new Doctor();
        doctor1.setDoctorCode("DOC001"); doctor1.setFullName("Dr. Ananya Rao"); doctor1.setQualification("MBBS, MD");
        doctor1.setPhone("9876501234"); doctor1.setEmail("ananya.demo@example.com"); doctor1.setDepartment(general);
        doctors.save(doctor1);

        Doctor doctor2 = new Doctor();
        doctor2.setDoctorCode("DOC002"); doctor2.setFullName("Dr. Rahul Mehta"); doctor2.setQualification("BDS, MDS");
        doctor2.setPhone("9876505678"); doctor2.setEmail("rahul.demo@example.com"); doctor2.setDepartment(dental);
        doctors.save(doctor2);

        Patient patient1 = new Patient();
        patient1.setPatientCode("PAT001"); patient1.setFullName("Aarav Sharma"); patient1.setDateOfBirth(LocalDate.of(2000, 4, 12));
        patient1.setGender("Male"); patient1.setPhone("9876511111"); patient1.setEmail("aarav.demo@example.com"); patient1.setAddress("Bengaluru");
        patients.save(patient1);

        Patient patient2 = new Patient();
        patient2.setPatientCode("PAT002"); patient2.setFullName("Diya Nair"); patient2.setDateOfBirth(LocalDate.of(1998, 8, 21));
        patient2.setGender("Female"); patient2.setPhone("9876522222"); patient2.setEmail("diya.demo@example.com"); patient2.setAddress("Mysuru");
        patients.save(patient2);

        createSlot(doctor1, LocalDate.now().plusDays(1), LocalTime.of(10, 0), LocalTime.of(10, 30));
        createSlot(doctor1, LocalDate.now().plusDays(1), LocalTime.of(11, 0), LocalTime.of(11, 30));
        createSlot(doctor2, LocalDate.now().plusDays(2), LocalTime.of(14, 0), LocalTime.of(14, 30));
    }

    private void createSlot(Doctor doctor, LocalDate date, LocalTime start, LocalTime end) {
        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setDoctor(doctor); slot.setSlotDate(date); slot.setStartTime(start); slot.setEndTime(end);
        slot.setSlotStatus(SlotStatus.AVAILABLE); slots.save(slot);
    }
}
