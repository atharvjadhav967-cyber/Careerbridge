package com.careerbridge.repository;

import com.careerbridge.entity.Application;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByJobIdAndStudentId(Long jobId, Long studentId);

    @EntityGraph(attributePaths = {"job", "job.company", "student", "student.user"})
    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"job", "job.company", "student", "student.user"})
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);

    @EntityGraph(attributePaths = {"job", "job.company", "student", "student.user"})
    List<Application> findAllByOrderByAppliedAtDesc();

    @Modifying
    @Query("delete from Application a where a.job.id = :jobId")
    void deleteAllForJob(@Param("jobId") Long jobId);

    @Query("select a.status, count(a) from Application a group by a.status")
    List<Object[]> countByStatus();
}
