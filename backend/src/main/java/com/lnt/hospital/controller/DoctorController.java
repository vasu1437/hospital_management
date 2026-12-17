package com.lnt.hospital.controller;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService service;
    public DoctorController(DoctorService service) { this.service = service; }

    @GetMapping public List<DoctorView> list(@RequestParam(required = false) String search,
                                            @RequestParam(required = false) Long departmentId) { return service.list(search, departmentId); }
    @GetMapping("/{id}") public DoctorView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public DoctorView create(@Valid @RequestBody DoctorRequest request) { return service.create(request); }
    @PutMapping("/{id}") public DoctorView update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") public DoctorView deactivate(@PathVariable Long id) { return service.deactivate(id); }
}
