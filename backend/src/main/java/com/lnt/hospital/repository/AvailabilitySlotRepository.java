package com.lnt.hospital.repository;

import com.lnt.hospital.entity.AvailabilitySlot;
import com.lnt.hospital.entity.SlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AvailabilitySlot s where s.slotId = :id")
    Optional<AvailabilitySlot> findByIdForUpdate(@Param("id") Long id);

    List<AvailabilitySlot> findByDoctorDoctorIdOrderBySlotDateAscStartTimeAsc(Long doctorId);
    List<AvailabilitySlot> findByDoctorDoctorId(Long doctorId);
    List<AvailabilitySlot> findBySlotDateOrderByStartTimeAsc(LocalDate slotDate);
    List<AvailabilitySlot> findAllByOrderBySlotDateAscStartTimeAsc();
    boolean existsByDoctorDoctorIdAndSlotDateAndStartTimeAndEndTime(Long doctorId, LocalDate date, LocalTime start, LocalTime end);

    @Query("select count(s) from AvailabilitySlot s where s.slotStatus = :status")
    long countByStatus(@Param("status") SlotStatus status);

    @Query("select case when count(s) > 0 then true else false end from AvailabilitySlot s " +
           "where s.doctor.doctorId = :doctorId and s.slotDate = :date and s.slotStatus <> com.lnt.hospital.entity.SlotStatus.BLOCKED " +
           "and s.startTime < :endTime and s.endTime > :startTime and (:excludeId is null or s.slotId <> :excludeId)")
    boolean hasOverlap(@Param("doctorId") Long doctorId, @Param("date") LocalDate date,
                       @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime,
                       @Param("excludeId") Long excludeId);
}
