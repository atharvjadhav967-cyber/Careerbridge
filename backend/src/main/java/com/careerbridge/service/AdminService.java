package com.careerbridge.service;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.*;
import com.careerbridge.exception.ApiException;
import com.careerbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository users;
    private final JobRepository jobs;
    private final ApplicationRepository applications;

    @Transactional(readOnly = true)
    public StatsResponse stats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) byStatus.put(s.name(), 0L);
        for (Object[] row : applications.countByStatus()) byStatus.put(((ApplicationStatus) row[0]).name(), (Long) row[1]);
        return new StatsResponse(users.countByRole(Role.STUDENT), users.countByRole(Role.COMPANY),
                jobs.count(), applications.count(), byStatus);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return users.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.isEnabled(), u.getCreatedAt())).toList();
    }

    @Transactional
    public UserResponse setEnabled(Long id, boolean enabled) {
        User u = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (u.getRole() == Role.ADMIN) throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot change an admin account");
        u.setEnabled(enabled);
        return new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.isEnabled(), u.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<JobResponse> jobs() { return jobs.findAllByOrderByCreatedAtDesc().stream().map(Mapper::job).toList(); }

    @Transactional
    public void deleteJob(Long id) {
        if (!jobs.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Job not found");
        applications.deleteAllForJob(id);   // child rows first (FK), then the job
        jobs.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applications() {
        return applications.findAllByOrderByAppliedAtDesc().stream().map(Mapper::application).toList();
    }
}
