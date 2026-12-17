package com.careerbridge.controller;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.User;
import com.careerbridge.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService service;

    @GetMapping("/profile")
    public CompanyProfileResponse profile(@AuthenticationPrincipal User u) { return service.getProfile(u); }

    @PutMapping("/profile")
    public CompanyProfileResponse update(@AuthenticationPrincipal User u, @Valid @RequestBody CompanyProfileRequest r) {
        return service.updateProfile(u, r);
    }

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@AuthenticationPrincipal User u, @Valid @RequestBody JobRequest r) { return service.createJob(u, r); }

    @GetMapping("/jobs")
    public List<JobResponse> myJobs(@AuthenticationPrincipal User u) { return service.myJobs(u); }

    @PatchMapping("/jobs/{id}/close")
    public JobResponse close(@AuthenticationPrincipal User u, @PathVariable Long id) { return service.closeJob(u, id); }

    @GetMapping("/jobs/{id}/applications")
    public List<ApplicationResponse> applicants(@AuthenticationPrincipal User u, @PathVariable Long id) { return service.applicants(u, id); }

    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse status(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return service.updateStatus(u, id, r.status());
    }

    @PostMapping("/applications/{id}/interview")
    public ApplicationResponse interview(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody InterviewRequest r) {
        return service.scheduleInterview(u, id, r);
    }

    @GetMapping("/applications/{id}/resume-url")
    public Map<String, String> resume(@AuthenticationPrincipal User u, @PathVariable Long id) {
        return Map.of("url", service.applicantResumeUrl(u, id));
    }
}
