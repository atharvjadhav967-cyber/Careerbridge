package com.careerbridge.service;

import com.careerbridge.dto.Dto.*;
import com.careerbridge.entity.*;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Entity -> DTO conversion. Call inside a @Transactional method (some associations are lazy). */
public final class Mapper {
    private Mapper() {}

    public static Set<String> clean(Set<String> in) {
        if (in == null) return new TreeSet<>();
        return in.stream().filter(s -> s != null && !s.isBlank()).map(String::trim).collect(Collectors.toCollection(TreeSet::new));
    }

    public static StudentProfileResponse student(StudentProfile s) {
        return new StudentProfileResponse(s.getId(), s.getUser().getEmail(), s.getFullName(), s.getCollege(), s.getBranch(),
                s.getGraduationYear(), s.getCgpa(), s.getPhone(), new TreeSet<>(s.getSkills()), s.getResumePath() != null);
    }

    public static CompanyProfileResponse company(CompanyProfile c) {
        return new CompanyProfileResponse(c.getId(), c.getUser().getEmail(), c.getName(), c.getWebsite(), c.getLocation(), c.getDescription());
    }

    public static JobResponse job(Job j) {
        return new JobResponse(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(), j.getType(), j.getStipend(),
                new TreeSet<>(j.getRequiredSkills()), j.getDeadline(), j.isActive(),
                j.getCompany().getId(), j.getCompany().getName(), j.getCreatedAt());
    }

    public static ApplicationResponse application(Application a) {
        StudentProfile s = a.getStudent();
        return new ApplicationResponse(a.getId(), a.getJob().getId(), a.getJob().getTitle(), a.getJob().getCompany().getName(),
                s.getId(), s.getFullName(), s.getUser().getEmail(), s.getCollege(), s.getCgpa(),
                new TreeSet<>(s.getSkills()), s.getResumePath() != null,
                a.getStatus(), a.getAppliedAt(), a.getInterviewAt(), a.getInterviewMode(), a.getInterviewLink());
    }
}
