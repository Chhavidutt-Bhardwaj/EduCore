package com.sms.academic.repository;

import com.sms.academic.model.GradingScale;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradingScaleRepository extends JpaRepository<GradingScale, Long> {
    
    List<GradingScale> findBySchoolIdAndIsActiveTrueOrderByScaleName(Long schoolId);
    
    Optional<GradingScale> findBySchoolIdAndIsDefaultTrue(Long schoolId);
    
    @Modifying
    @Query("UPDATE GradingScale g SET g.isDefault = false WHERE g.schoolId = :schoolId")
    void unmarkAllDefaultScales(@Param("schoolId") Long schoolId);

    List<GradingScale> findBySchoolIdAndIsActiveTrue(Long schoolId);
}