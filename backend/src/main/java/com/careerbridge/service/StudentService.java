package com.careerbridge.service;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.*;
import com.careerbridge.exception.ApiException;
import com.careerbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentProfileRepository students;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final StorageService storage;

    private StudentProfile me(User u) {
        return students.findByUserId(u.getId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student profile not found"));
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(User u) { return Mapper.student(me(u)); }

    @Transactional
    public StudentProfileResponse updateProfile(User u, StudentProfileRequest r) {
        StudentProfile p = me(u);
        p.setFullName(r.fullName());
        p.setCollege(r.college());
        p.setBranch(r.branch());
        p.setGraduationYear(r.graduationYear());
        p.setCgpa(r.cgpa());
        p.setPhone(r.phone());
        p.getSkills().clear();
        p.getSkills().addAll(Mapper.clean(r.skills()));
        return Mapper.student(p);
    }

    @Transactional
    public void uploadResume(User u, MultipartFile file) {
        if (file.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "File is empty");
        if (!"application/pdf".equals(file.getContentType()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF resumes are allowed");
        StudentProfile p = me(u);
        String path = "resumes/" + p.getId() + "/resume.pdf";
        storage.upload(path, file);
        p.setResumePath(path);
    }

    @Transactional(readOnly = true)
    public String resumeUrl(User u) {
        StudentProfile p = me(u);
        if (p.getResumePath() == null) throw new ApiException(HttpStatus.NOT_FOUND, "No resume uploaded");
        return storage.signedUrl(p.getResumePath());
    }

    @Transactional(readOnly = true)
    public List<JobResponse> listJobs(String q) {
        List<Job> list = (q == null || q.isBlank())
                ? jobs.findByActiveTrueOrderByCreatedAtDesc()
                : jobs.search("%" + q.trim().toLowerCase() + "%");
        return list.stream().map(Mapper::job).toList();
    }

    @Transactional
    public ApplicationResponse apply(User u, Long jobId) {
        StudentProfile s = me(u);
        if (s.getResumePath() == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Upload your resume before applying");
        Job job = jobs.findById(jobId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        if (!job.isActive()) throw new ApiException(HttpStatus.BAD_REQUEST, "This job is closed");
        if (job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Application deadline has passed");
        if (applications.existsByJobIdAndStudentId(jobId, s.getId()))
            throw new ApiException(HttpStatus.CONFLICT, "You already applied to this job");

        Application a = new Application();
        a.setJob(job);
        a.setStudent(s);
        // saveAndFlush: if two requests race past the exists-check, the DB unique constraint still stops the duplicate
        applications.saveAndFlush(a);
        return Mapper.application(a);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> myApplications(User u) {
        return applications.findByStudentIdOrderByAppliedAtDesc(me(u).getId()).stream().map(Mapper::application).toList();
    }
}
