package com.careerbridge.service;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.*;
import com.careerbridge.exception.ApiException;
import com.careerbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {
    private final CompanyProfileRepository companies;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final StorageService storage;

    private CompanyProfile me(User u) {
        return companies.findByUserId(u.getId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Company profile not found"));
    }

    private Job ownedJob(User u, Long jobId) {
        Job j = jobs.findById(jobId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Job not found"));
        if (!j.getCompany().getId().equals(me(u).getId())) throw new ApiException(HttpStatus.FORBIDDEN, "Not your job");
        return j;
    }

    /** Authorization check beyond roles: a company may only touch applications for ITS OWN jobs. */
    private Application ownedApplication(User u, Long appId) {
        Application a = applications.findById(appId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!a.getJob().getCompany().getId().equals(me(u).getId())) throw new ApiException(HttpStatus.FORBIDDEN, "Not your applicant");
        return a;
    }

    @Transactional(readOnly = true)
    public CompanyProfileResponse getProfile(User u) { return Mapper.company(me(u)); }

    @Transactional
    public CompanyProfileResponse updateProfile(User u, CompanyProfileRequest r) {
        CompanyProfile c = me(u);
        c.setName(r.name());
        c.setWebsite(r.website());
        c.setLocation(r.location());
        c.setDescription(r.description());
        return Mapper.company(c);
    }

    @Transactional
    public JobResponse createJob(User u, JobRequest r) {
        Job j = new Job();
        j.setCompany(me(u));
        j.setTitle(r.title());
        j.setDescription(r.description());
        j.setLocation(r.location());
        j.setType(r.type());
        j.setStipend(r.stipend());
        j.setDeadline(r.deadline());
        j.getRequiredSkills().addAll(Mapper.clean(r.requiredSkills()));
        return Mapper.job(jobs.save(j));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> myJobs(User u) {
        return jobs.findByCompanyIdOrderByCreatedAtDesc(me(u).getId()).stream().map(Mapper::job).toList();
    }

    @Transactional
    public JobResponse closeJob(User u, Long jobId) {
        Job j = ownedJob(u, jobId);
        j.setActive(false);
        return Mapper.job(j);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applicants(User u, Long jobId) {
        ownedJob(u, jobId);
        return applications.findByJobIdOrderByAppliedAtDesc(jobId).stream().map(Mapper::application).toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(User u, Long appId, ApplicationStatus status) {
        if (status != ApplicationStatus.SHORTLISTED && status != ApplicationStatus.REJECTED)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be SHORTLISTED or REJECTED");
        Application a = ownedApplication(u, appId);
        a.setStatus(status);
        if (status == ApplicationStatus.REJECTED) { a.setInterviewAt(null); a.setInterviewMode(null); a.setInterviewLink(null); }
        return Mapper.application(a);
    }

    @Transactional
    public ApplicationResponse scheduleInterview(User u, Long appId, InterviewRequest r) {
        Application a = ownedApplication(u, appId);
        if (a.getStatus() != ApplicationStatus.SHORTLISTED && a.getStatus() != ApplicationStatus.INTERVIEW_SCHEDULED)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Shortlist the candidate before scheduling an interview");
        a.setInterviewAt(r.interviewAt());
        a.setInterviewMode(r.mode());
        a.setInterviewLink(r.link());
        a.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        return Mapper.application(a);
    }

    @Transactional(readOnly = true)
    public String applicantResumeUrl(User u, Long appId) {
        Application a = ownedApplication(u, appId);
        String path = a.getStudent().getResumePath();
        if (path == null) throw new ApiException(HttpStatus.NOT_FOUND, "No resume uploaded");
        return storage.signedUrl(path);
    }
}
