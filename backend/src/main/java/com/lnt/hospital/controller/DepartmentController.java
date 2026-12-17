package com.lnt.hospital.controller;

import com.lnt.hospital.dto.ApiDtos.*;
import com.lnt.hospital.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService service;
    public DepartmentController(DepartmentService service) { this.service = service; }

    @GetMapping public List<DepartmentView> list(@RequestParam(required = false) String search) { return service.list(search); }
    @GetMapping("/{id}") public DepartmentView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public DepartmentView create(@Valid @RequestBody DepartmentRequest request) { return service.create(request); }
    @PutMapping("/{id}") public DepartmentView update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") public DepartmentView deactivate(@PathVariable Long id) { return service.deactivate(id); }
}
