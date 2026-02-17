package com.sms.student.repository;

import com.sms.student.entity.AdmissionApplication;
import com.sms.student.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplication, Long> {
    List<AdmissionApplication> findBySchoolId(Long schoolId);

    List<AdmissionApplication> findBySchoolIdAndApplicationStatus(Long schoolId, ApplicationStatus status);

    Optional<AdmissionApplication> findByApplicationNumber(String applicationNumber);
}
