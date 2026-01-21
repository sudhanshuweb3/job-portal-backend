package com.jobportal.repository;

import com.jobportal.entity.Job;
import com.jobportal.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    
    List<Job> findByRecruiterId(Long recruiterId);
    
    Page<Job> findByStatus(JobStatus status, Pageable pageable);
    
    @Query("SELECT DISTINCT j FROM Job j " +
           "LEFT JOIN j.requiredSkills s " +
           "WHERE j.status = :status " +
           "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:skillName IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :skillName, '%')))")
    Page<Job> searchJobs(
        @Param("status") JobStatus status,
        @Param("location") String location,
        @Param("skillName") String skillName,
        Pageable pageable
    );
}
