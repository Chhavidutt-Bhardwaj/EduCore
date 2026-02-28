-- V10__remove_attendance_from_academic_service.sql
-- Attendance management has been moved to sms-attendance-service.
-- This migration removes attendance-related tables from sms_academic_db.
-- The sms-attendance-service has its own database (sms_attendance_db) and manages
-- student_attendance, student_leave_applications, and student_enrollments.
--
-- NOTE: Run this only after verifying sms-attendance-service is fully operational.

-- Drop attendance tables (data should have been migrated to sms-attendance-service first)
DROP TABLE IF EXISTS student_leave_applications CASCADE;
DROP TABLE IF EXISTS student_attendance CASCADE;

-- student_enrollments is retained as a reference table for academic queries.
-- The authoritative enrollment record lives in sms-attendance-service / sms-student-service.
-- We keep a read-only view here for academic reporting.

-- Drop indexes for removed tables
DROP INDEX IF EXISTS idx_attendance_student;
DROP INDEX IF EXISTS idx_attendance_date;
DROP INDEX IF EXISTS idx_attendance_status;
DROP INDEX IF EXISTS idx_leave_application_student;
DROP INDEX IF EXISTS idx_leave_application_status;
DROP INDEX IF EXISTS idx_leave_application_school;