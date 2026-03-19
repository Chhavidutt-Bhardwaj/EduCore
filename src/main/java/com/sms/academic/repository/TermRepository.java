package com.sms.academic.repository;

import com.sms.academic.model.Term;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TermRepository extends JpaRepository<Term, Long> {
    
    Optional<Term> findBySchoolIdAndIsCurrentTrue(Long schoolId);
    
    List<Term> findByAcademicYearIdOrderByTermNumber(Long academicYearId);
    
    List<Term> findBySchoolIdAndIsActiveTrue(Long schoolId);
    
    boolean existsBySchoolIdAndAcademicYearIdAndTermNumber(Long schoolId, Long academicYearId, Integer termNumber);
    
    @Modifying
    @Query("UPDATE Term t SET t.isCurrent = false WHERE t.schoolId = :schoolId")
    void unmarkAllCurrentTerms(@Param("schoolId") Long schoolId);
}