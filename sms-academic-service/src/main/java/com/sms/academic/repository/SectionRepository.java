package com.sms.academic.repository;

import com.sms.academic.model.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    
    List<Section> findBySchoolIdAndGradeIdAndAcademicYearId(Long schoolId, Long gradeId, Long academicYearId);
    
    List<Section> findBySchoolIdAndAcademicYearIdAndIsActiveTrue(Long schoolId, Long academicYearId);
    
    List<Section> findByClassTeacherId(Long classTeacherId);
    
    Optional<Section> findBySchoolIdAndSectionCode(Long schoolId, String sectionCode);
    
    boolean existsBySchoolIdAndGradeIdAndAcademicYearIdAndSectionCode(
        Long schoolId, Long gradeId, Long academicYearId, String sectionCode);
    
    @Query("SELECT COUNT(s) FROM Section s WHERE s.schoolId = :schoolId AND s.academicYearId = :academicYearId")
    long countBySchoolIdAndAcademicYearId(@Param("schoolId") Long schoolId, 
                                          @Param("academicYearId") Long academicYearId);
}