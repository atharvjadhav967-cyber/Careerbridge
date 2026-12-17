package com.careerbridge.controller;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.User;
import com.careerbridge.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService service;

    @GetMapping("/profile")
    public StudentProfileResponse profile(@AuthenticationPrincipal User u) { return service.getProfile(u); }

    @PutMapping("/profile")
    public StudentProfileResponse update(@AuthenticationPrincipal User u, @Valid @RequestBody StudentProfileRequest r) {
        return service.updateProfile(u, r);
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> upload(@AuthenticationPrincipal User u, @RequestParam("file") MultipartFile file) {
        service.uploadResume(u, file);
        return Map.of("message", "Resume uploaded");
    }

    @GetMapping("/resume-url")
    public Map<String, String> resumeUrl(@AuthenticationPrincipal User u) { return Map.of("url", service.resumeUrl(u)); }

    @PostMapping("/jobs/{jobId}/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@AuthenticationPrincipal User u, @PathVariable Long jobId) { return service.apply(u, jobId); }

    @GetMapping("/applications")
    public List<ApplicationResponse> applications(@AuthenticationPrincipal User u) { return service.myApplications(u); }
}
