package com.sms.user.repository;

import com.sms.user.entity.User;
import com.sms.user.enums.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmailVerificationToken(String token);
    
    Optional<User> findByPasswordResetToken(String token);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
    
    Page<User> findBySchoolId(Long schoolId, Pageable pageable);
    
    Page<User> findBySchoolIdAndUserType(Long schoolId, UserType userType, Pageable pageable);
    
    Page<User> findBySchoolIdAndIsActive(Long schoolId, Boolean isActive, Pageable pageable);
    
    Page<User> findBySchoolIdAndUserTypeAndIsActive(
        Long schoolId, UserType userType, Boolean isActive, Pageable pageable);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.school.id = :schoolId AND u.isActive = true")
    long countActiveUsersBySchoolId(@Param("schoolId") Long schoolId);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.school.id = :schoolId AND u.userType = :userType AND u.isActive = true")
    long countActiveUsersBySchoolIdAndType(@Param("schoolId") Long schoolId, @Param("userType") UserType userType);
}