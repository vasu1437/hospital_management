package com.lnt.hospital.controller;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.AppointmentStatus;
import com.lnt.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService service) { this.service = service; }

    @GetMapping public List<AppointmentView> list(@RequestParam(required = false) AppointmentStatus status,
                                                 @RequestParam(required = false) LocalDate date) { return service.list(status, date); }
    @GetMapping("/{id}") public AppointmentView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public AppointmentView book(@Valid @RequestBody AppointmentRequest request) { return service.book(request); }
    @PutMapping("/{id}") public AppointmentView update(@PathVariable Long id, @Valid @RequestBody AppointmentRequest request) { return service.update(id, request); }
    @PostMapping("/{id}/reschedule") public AppointmentView reschedule(@PathVariable Long id, @Valid @RequestBody RescheduleRequest request) { return service.reschedule(id, request.newSlotId()); }
    @DeleteMapping("/{id}") public AppointmentView cancel(@PathVariable Long id) { return service.cancel(id); }
    @PatchMapping("/{id}/status") public AppointmentView status(@PathVariable Long id, @RequestParam AppointmentStatus value) { return service.changeStatus(id, value); }
}
