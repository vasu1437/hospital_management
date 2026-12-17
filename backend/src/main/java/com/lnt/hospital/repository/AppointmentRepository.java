package com.lnt.hospital.repository;

import com.lnt.hospital.entity.Appointment;
import com.lnt.hospital.entity.AppointmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.appointmentId = :id")
    Optional<Appointment> findByIdForUpdate(@Param("id") Long id);

    List<Appointment> findAllByOrderByCreatedAtDesc();
    List<Appointment> findByStatusOrderByCreatedAtDesc(AppointmentStatus status);
    List<Appointment> findBySlot_SlotDateOrderBySlot_StartTimeAsc(LocalDate date);
    boolean existsBySlot_SlotIdAndStatus(Long slotId, AppointmentStatus status);
    boolean existsBySlot_SlotId(Long slotId);
    boolean existsByDoctorDoctorIdAndStatus(Long doctorId, AppointmentStatus status);
    boolean existsByPatientPatientIdAndStatus(Long patientId, AppointmentStatus status);
    long countBySlot_SlotDateAndStatus(LocalDate date, AppointmentStatus status);

    @Query("select case when count(a) > 0 then true else false end from Appointment a " +
           "where a.slot.slotId = :slotId and a.status = com.lnt.hospital.entity.AppointmentStatus.BOOKED")
    boolean hasActiveBookingForSlot(@Param("slotId") Long slotId);
}
