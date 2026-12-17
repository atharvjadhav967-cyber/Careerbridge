package com.careerbridge.repository;

import com.careerbridge.entity.Job;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    // EntityGraph = JOIN FETCH company, avoids the N+1 query problem
    @EntityGraph(attributePaths = "company")
    List<Job> findByActiveTrueOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "company")
    List<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    @EntityGraph(attributePaths = "company")
    List<Job> findAllByOrderByCreatedAtDesc();

    @Query("select j from Job j join fetch j.company c where j.active = true " +
           "and (lower(j.title) like :q or lower(c.name) like :q or lower(coalesce(j.location, '')) like :q) order by j.createdAt desc")
    List<Job> search(@Param("q") String q);
}
