package com.lnt.hospital.dto;

import com.lnt.hospital.entity.AppointmentStatus;
import com.lnt.hospital.entity.SlotStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class ApiDtos {
    private ApiDtos() {}

    public record DepartmentRequest(
            @NotBlank @Size(max = 30) String departmentCode,
            @NotBlank @Size(max = 100) String departmentName,
            @Size(max = 120) String location,
            Boolean active) {}

    public record DepartmentView(Long departmentId, String departmentCode, String departmentName,
                                 String location, boolean active) {}

    public record DoctorRequest(
            @NotBlank @Size(max = 30) String doctorCode,
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 100) String qualification,
            @Pattern(regexp = "^(|[0-9+() .-]{7,20})$", message = "Enter a valid phone number") String phone,
            @Email @Size(max = 150) String email,
            @NotNull Long departmentId,
            Boolean active) {}

    public record DoctorView(Long doctorId, String doctorCode, String fullName, String qualification,
                             String phone, String email, Long departmentId, String departmentName,
                             boolean active) {}

    public record PatientRequest(
            @NotBlank @Size(max = 30) String patientCode,
            @NotBlank @Size(max = 120) String fullName,
            @NotNull @Past(message = "Date of birth must be in the past") LocalDate dateOfBirth,
            @NotBlank @Pattern(regexp = "^(Male|Female|Other|Prefer not to say)$", message = "Choose a valid gender") String gender,
            @NotBlank @Pattern(regexp = "^[0-9+() .-]{7,20}$", message = "Enter a valid phone number") String phone,
            @Email @Size(max = 150) String email,
            @Size(max = 250) String address,
            Boolean active) {}

    public record PatientView(Long patientId, String patientCode, String fullName, LocalDate dateOfBirth,
                              String gender, String phone, String email, String address, boolean active) {}

    public record SlotRequest(
            @NotNull Long doctorId,
            @NotNull @FutureOrPresent LocalDate slotDate,
            @NotNull LocalTime startTime,
            @NotNull LocalTime endTime,
            SlotStatus slotStatus) {}

    public record SlotView(Long slotId, Long doctorId, String doctorName, LocalDate slotDate,
                           LocalTime startTime, LocalTime endTime, SlotStatus slotStatus) {}

    public record AppointmentRequest(
            @NotNull Long patientId,
            @NotNull Long slotId,
            @Size(max = 160) String reasonForVisit) {}

    public record RescheduleRequest(@NotNull Long newSlotId) {}

    public record AppointmentView(Long appointmentId, String appointmentNumber,
                                  Long patientId, String patientName,
                                  Long doctorId, String doctorName,
                                  Long slotId, LocalDate appointmentDate,
                                  LocalTime startTime, LocalTime endTime,
                                  String reasonForVisit, AppointmentStatus status,
                                  LocalDateTime createdAt) {}

    public record DashboardView(long departments, long activeDoctors, long activePatients,
                                 long availableSlots, long todayAppointments,
                                 java.util.List<AppointmentView> todaysSchedule) {}

    public record MessageView(String message) {}
}
