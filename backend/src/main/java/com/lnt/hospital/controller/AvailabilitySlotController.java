package com.lnt.hospital.controller;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.entity.SlotStatus;
import com.lnt.hospital.service.AvailabilitySlotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/availability-slots")
public class AvailabilitySlotController {
    private final AvailabilitySlotService service;
    public AvailabilitySlotController(AvailabilitySlotService service) { this.service = service; }

    @GetMapping public List<SlotView> list(@RequestParam(required = false) Long doctorId,
                                          @RequestParam(required = false) LocalDate date,
                                          @RequestParam(required = false) SlotStatus status) {
        return service.list(doctorId, date, status);
    }
    @GetMapping("/{id}") public SlotView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public SlotView create(@Valid @RequestBody SlotRequest request) { return service.create(request); }
    @PutMapping("/{id}") public SlotView update(@PathVariable Long id, @Valid @RequestBody SlotRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") public SlotView delete(@PathVariable Long id) { return service.delete(id); }
}
