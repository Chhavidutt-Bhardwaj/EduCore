package com.sms.user.repository;

import com.sms.user.entity.School;
import com.sms.user.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {
    
    Optional<School> findBySubdomain(String subdomain);
    
    Optional<School> findBySchoolCode(String schoolCode);
    
    Optional<School> findByEmail(String email);
    
    boolean existsBySubdomain(String subdomain);
    
    boolean existsBySchoolCode(String schoolCode);
    
    boolean existsByEmail(String email);
    
    List<School> findByIsActiveTrue();
    
    List<School> findBySubscriptionStatus(SubscriptionStatus status);
    
    @Query("SELECT s FROM School s WHERE s.trialEndDate < :currentDate AND s.subscriptionStatus = 'TRIAL'")
    List<School> findExpiredTrials(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT s FROM School s WHERE s.subscriptionEndDate < :currentDate AND s.subscriptionStatus = 'ACTIVE'")
    List<School> findExpiredSubscriptions(@Param("currentDate") LocalDateTime currentDate);
}