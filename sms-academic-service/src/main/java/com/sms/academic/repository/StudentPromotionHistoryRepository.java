package com.sms.academic.repository;

import com.sms.academic.model.StudentPromotionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentPromotionHistoryRepository extends JpaRepository<StudentPromotionHistory, Long> {

    List<StudentPromotionHistory> findByStudentIdOrderByPromotedAtDesc(Long studentId);

    List<StudentPromotionHistory> findBySchoolIdAndToAcademicYearIdOrderByPromotedAtDesc(
            Long schoolId, Long toAcademicYearId);

    List<StudentPromotionHistory> findByFromSectionIdAndFromAcademicYearId(
            Long fromSectionId, Long fromAcademicYearId);
}