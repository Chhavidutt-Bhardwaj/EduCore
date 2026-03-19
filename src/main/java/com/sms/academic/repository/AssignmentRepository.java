// File: sms-academic-service/src/main/java/com/sms/academic/repository/AssignmentRepository.java
package com.sms.academic.repository;

import com.sms.academic.model.Assignment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    
    List<Assignment> findBySectionSubjectIdAndIsActiveTrueOrderByDueDateDesc(Long sectionSubjectId, Pageable pageable);
    
    List<Assignment> findBySectionSubjectIdInAndIsActiveTrueOrderByDueDateDesc(List<Long> sectionSubjectIds, Pageable pageable);
    
    List<Assignment> findBySectionSubjectIdInAndIsActiveTrueOrderByDueDateAsc(List<Long> sectionSubjectIds, Pageable pageable);
    
    @Query("SELECT a FROM Assignment a WHERE a.sectionSubjectId IN :sectionSubjectIds " +
           "AND a.dueDate >= :fromDate AND a.isActive = true ORDER BY a.dueDate")
    List<Assignment> findUpcomingAssignments(@Param("sectionSubjectIds") List<Long> sectionSubjectIds, 
                                              @Param("fromDate") LocalDate fromDate);
}