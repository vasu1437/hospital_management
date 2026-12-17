package com.lnt.hospital.controller;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService service;
    public PatientController(PatientService service) { this.service = service; }

    @GetMapping public List<PatientView> list(@RequestParam(required = false) String search) { return service.list(search); }
    @GetMapping("/{id}") public PatientView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public PatientView create(@Valid @RequestBody PatientRequest request) { return service.create(request); }
    @PutMapping("/{id}") public PatientView update(@PathVariable Long id, @Valid @RequestBody PatientRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") public PatientView deactivate(@PathVariable Long id) { return service.deactivate(id); }
}
