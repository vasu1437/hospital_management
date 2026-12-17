package com.lnt.hospital.controller;

import com.lnt.hospital.dto.ApiDtos.DashboardView;
import com.lnt.hospital.service.DashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service) { this.service = service; }
    @GetMapping public DashboardView summary() { return service.getSummary(); }
}
