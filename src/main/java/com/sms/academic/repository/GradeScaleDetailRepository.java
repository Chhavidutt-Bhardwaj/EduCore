package com.sms.academic.repository;

import com.sms.academic.model.GradeScaleDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeScaleDetailRepository extends JpaRepository<GradeScaleDetail, Long> {
    
    List<GradeScaleDetail> findByGradingScaleIdOrderBySequenceOrder(Long gradingScaleId);
    
    void deleteByGradingScaleId(Long gradingScaleId);
}