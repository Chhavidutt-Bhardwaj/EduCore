package com.sms.academic.repository;

import com.sms.academic.model.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    
    Optional<AcademicYear> findBySchoolIdAndIsCurrentTrue(Long schoolId);
    
    List<AcademicYear> findBySchoolIdAndIsActiveTrueOrderByStartDateDesc(Long schoolId);
    
    List<AcademicYear> findBySchoolIdOrderByStartDateDesc(Long schoolId);
    
    boolean existsBySchoolIdAndYearName(Long schoolId, String yearName);
    
    @Modifying
    @Query("UPDATE AcademicYear a SET a.isCurrent = false WHERE a.schoolId = :schoolId")
    void unmarkAllCurrentYears(@Param("schoolId") Long schoolId);
}