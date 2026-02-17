package com.sms.academic.repository;

import com.sms.academic.model.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    
    Page<Assignment> findBySectionSubjectIdAndIsActiveTrueOrderByDueDateDesc(Long sectionSubjectId, Pageable pageable);
    
    @Query("SELECT a FROM Assignment a WHERE a.sectionSubjectId IN " +
           "(SELECT ss.id FROM SectionSubject ss WHERE ss.teacherId = :teacherId) " +
           "AND a.isActive = true ORDER BY a.dueDate DESC")
    Page<Assignment> findByTeacherId(@Param("teacherId") Long teacherId, Pageable pageable);
    
    @Query("SELECT a FROM Assignment a WHERE a.sectionSubjectId IN " +
           "(SELECT ss.id FROM SectionSubject ss WHERE ss.sectionId = :sectionId) " +
           "AND a.dueDate >= :fromDate ORDER BY a.dueDate")
    List<Assignment> findUpcomingAssignments(@Param("sectionId") Long sectionId, 
                                              @Param("fromDate") LocalDate fromDate);
}