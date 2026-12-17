package com.careerbridge.dto;

import com.careerbridge.entity.ApplicationStatus;
import com.careerbridge.entity.Role;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

/** All request/response DTOs. Entities never leave the service layer. */
public final class Dto {
    private Dto() {}

    // ---- auth ----
    public record RegisterRequest(@Email @NotBlank String email,
                                  @NotBlank @Size(min = 8, max = 72, message = "Password must be 8-72 characters") String password,
                                  @NotNull Role role,
                                  @NotBlank String name) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record AuthResponse(String token, Role role, String email, String name) {}

    // ---- student ----
    public record StudentProfileRequest(@NotBlank String fullName, String college, String branch,
                                        @Min(2000) @Max(2100) Integer graduationYear,
                                        @DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,
                                        String phone, Set<String> skills) {}
    public record StudentProfileResponse(Long id, String email, String fullName, String college, String branch,
                                         Integer graduationYear, Double cgpa, String phone,
                                         Set<String> skills, boolean hasResume) {}

    // ---- company ----
    public record CompanyProfileRequest(@NotBlank String name, String website, String location, String description) {}
    public record CompanyProfileResponse(Long id, String email, String name, String website, String location, String description) {}

    // ---- jobs ----
    public record JobRequest(@NotBlank String title, @NotBlank @Size(max = 4000) String description, String location,
                             @NotBlank String type, String stipend, Set<String> requiredSkills,
                             @FutureOrPresent LocalDate deadline) {}
    public record JobResponse(Long id, String title, String description, String location, String type, String stipend,
                              Set<String> requiredSkills, LocalDate deadline, boolean active,
                              Long companyId, String companyName, Instant createdAt) {}

    // ---- applications ----
    public record ApplicationResponse(Long id, Long jobId, String jobTitle, String companyName,
                                      Long studentId, String studentName, String studentEmail, String college,
                                      Double cgpa, Set<String> skills, boolean hasResume,
                                      ApplicationStatus status, Instant appliedAt,
                                      LocalDateTime interviewAt, String interviewMode, String interviewLink) {}
    public record StatusRequest(@NotNull ApplicationStatus status) {}
    public record InterviewRequest(@NotNull @Future LocalDateTime interviewAt, @NotBlank String mode, String link) {}

    // ---- admin ----
    public record UserResponse(Long id, String email, Role role, boolean enabled, Instant createdAt) {}
    public record StatsResponse(long students, long companies, long jobs, long applications,
                                Map<String, Long> applicationsByStatus) {}
}
