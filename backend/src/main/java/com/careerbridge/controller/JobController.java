package com.careerbridge.controller;

import com.careerbridge.dto.Dto.JobResponse;
import com.careerbridge.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Any logged-in user can browse active jobs. */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final StudentService service;

    @GetMapping
    public List<JobResponse> list(@RequestParam(required = false) String q) { return service.listJobs(q); }
}
