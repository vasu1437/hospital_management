package com.lnt.hospital;

import com.lnt.hospital.dto.ApiDtos.SlotRequest;
import com.lnt.hospital.entity.Department;
import com.lnt.hospital.entity.Doctor;
import com.lnt.hospital.entity.SlotStatus;
import com.lnt.hospital.exception.BusinessRuleException;
import com.lnt.hospital.repository.*;
import com.lnt.hospital.service.AvailabilitySlotService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilitySlotServiceTest {
    @Mock private AvailabilitySlotRepository slots;
    @Mock private DoctorRepository doctors;
    @Mock private AppointmentRepository appointments;
    @InjectMocks private AvailabilitySlotService service;

    @Test
    void rejectsOverlappingAvailabilityForSameDoctor() {
        Department department = new Department(); department.setActive(true);
        Doctor doctor = new Doctor(); doctor.setDoctorId(4L); doctor.setActive(true); doctor.setDepartment(department);
        LocalDate date = LocalDate.now().plusDays(3);
        when(doctors.findByIdForUpdate(4L)).thenReturn(Optional.of(doctor));
        when(slots.hasOverlap(4L, date, LocalTime.of(10, 0), LocalTime.of(10, 30), null)).thenReturn(true);

        SlotRequest request = new SlotRequest(4L, date, LocalTime.of(10, 0), LocalTime.of(10, 30), SlotStatus.AVAILABLE);
        assertThrows(BusinessRuleException.class, () -> service.create(request));
        verify(slots, never()).save(any());
    }

    @Test
    void rejectsEndTimeThatIsNotAfterStartTime() {
        Department department = new Department(); department.setActive(true);
        Doctor doctor = new Doctor(); doctor.setDoctorId(4L); doctor.setActive(true); doctor.setDepartment(department);
        LocalDate date = LocalDate.now().plusDays(3);
        when(doctors.findByIdForUpdate(4L)).thenReturn(Optional.of(doctor));

        SlotRequest request = new SlotRequest(4L, date, LocalTime.of(11, 0), LocalTime.of(10, 30), SlotStatus.AVAILABLE);
        assertThrows(BusinessRuleException.class, () -> service.create(request));
        verify(slots, never()).save(any());
    }
}
