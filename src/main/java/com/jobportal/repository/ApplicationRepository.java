package com.jobportal.repository;

import com.jobportal.entity.Application;
import com.jobportal.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    List<Application> findByCandidateProfileId(Long candidateProfileId);
    
    List<Application> findByJobId(Long jobId);
    
    List<Application> findByStatus(ApplicationStatus status);
    
    Optional<Application> findByCandidateProfileIdAndJobId(Long candidateProfileId, Long jobId);
    
    Boolean existsByCandidateProfileIdAndJobId(Long candidateProfileId, Long jobId);
}
