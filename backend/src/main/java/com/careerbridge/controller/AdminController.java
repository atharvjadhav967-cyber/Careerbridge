package com.careerbridge.controller;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService service;

    @GetMapping("/stats")
    public StatsResponse stats() { return service.stats(); }

    @GetMapping("/users")
    public List<UserResponse> users() { return service.users(); }

    @PatchMapping("/users/{id}/enabled")
    public UserResponse enable(@PathVariable Long id, @RequestParam boolean value) { return service.setEnabled(id, value); }

    @GetMapping("/jobs")
    public List<JobResponse> jobs() { return service.jobs(); }

    @DeleteMapping("/jobs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJob(@PathVariable Long id) { service.deleteJob(id); }

    @GetMapping("/applications")
    public List<ApplicationResponse> applications() { return service.applications(); }
}
