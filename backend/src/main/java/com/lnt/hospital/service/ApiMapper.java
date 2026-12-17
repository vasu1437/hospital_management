package com.lnt.hospital.service;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.*;

public final class ApiMapper {
    private ApiMapper() {}

    public static DepartmentView department(Department d) {
        return new DepartmentView(d.getDepartmentId(), d.getDepartmentCode(), d.getDepartmentName(), d.getLocation(), d.isActive());
    }

    public static DoctorView doctor(Doctor d) {
        return new DoctorView(d.getDoctorId(), d.getDoctorCode(), d.getFullName(), d.getQualification(),
                d.getPhone(), d.getEmail(), d.getDepartment().getDepartmentId(), d.getDepartment().getDepartmentName(), d.isActive());
    }

    public static PatientView patient(Patient p) {
        return new PatientView(p.getPatientId(), p.getPatientCode(), p.getFullName(), p.getDateOfBirth(),
                p.getGender(), p.getPhone(), p.getEmail(), p.getAddress(), p.isActive());
    }

    public static SlotView slot(AvailabilitySlot s) {
        return new SlotView(s.getSlotId(), s.getDoctor().getDoctorId(), s.getDoctor().getFullName(),
                s.getSlotDate(), s.getStartTime(), s.getEndTime(), s.getSlotStatus());
    }

    public static AppointmentView appointment(Appointment a) {
        return new AppointmentView(a.getAppointmentId(), a.getAppointmentNumber(),
                a.getPatient().getPatientId(), a.getPatient().getFullName(),
                a.getDoctor().getDoctorId(), a.getDoctor().getFullName(),
                a.getSlot().getSlotId(), a.getAppointmentDate(), a.getSlot().getStartTime(),
                a.getSlot().getEndTime(), a.getReasonForVisit(), a.getStatus(), a.getCreatedAt());
    }
}
