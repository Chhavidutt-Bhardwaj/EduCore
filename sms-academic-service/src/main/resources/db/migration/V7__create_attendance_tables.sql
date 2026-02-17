-- Student Attendance Table
CREATE TABLE IF NOT EXISTS student_attendance (
                                                  id BIGSERIAL PRIMARY KEY,
                                                  school_id BIGINT NOT NULL,
                                                  student_id BIGINT NOT NULL,
                                                  attendance_date DATE NOT NULL,
                                                  attendance_status VARCHAR(50) NOT NULL,
                                                  remarks TEXT,
                                                  marked_by BIGINT,
                                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                  CONSTRAINT uq_student_attendance_student_date UNIQUE (student_id, attendance_date),
                                                  CONSTRAINT chk_attendance_status CHECK (attendance_status IN ('PRESENT', 'ABSENT', 'LATE', 'ON_LEAVE', 'HALF_DAY'))
);

CREATE INDEX idx_student_attendance_school ON student_attendance(school_id);
CREATE INDEX idx_student_attendance_student ON student_attendance(student_id);
CREATE INDEX idx_student_attendance_date ON student_attendance(attendance_date);
CREATE INDEX idx_student_attendance_status ON student_attendance(attendance_status);

COMMENT ON TABLE student_attendance IS 'Stores daily attendance records for students';

-- Student Leave Applications Table
CREATE TABLE IF NOT EXISTS student_leave_applications (
                                                          id BIGSERIAL PRIMARY KEY,
                                                          school_id BIGINT NOT NULL,
                                                          student_id BIGINT NOT NULL,
                                                          from_date DATE NOT NULL,
                                                          to_date DATE NOT NULL,
                                                          total_days DECIMAL(5,2) NOT NULL,
                                                          reason TEXT NOT NULL,
                                                          attachment_url VARCHAR(500),
                                                          status VARCHAR(50) DEFAULT 'PENDING',
                                                          approved_by BIGINT,
                                                          approved_date DATE,
                                                          remarks TEXT,
                                                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                          CONSTRAINT chk_leave_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_leave_application_school ON student_leave_applications(school_id);
CREATE INDEX idx_leave_application_student ON student_leave_applications(student_id);
CREATE INDEX idx_leave_application_status ON student_leave_applications(status);

COMMENT ON TABLE student_leave_applications IS 'Stores student leave applications';

CREATE TABLE student_enrollments (
                                     id BIGSERIAL PRIMARY KEY,
                                     school_id BIGINT NOT NULL,
                                     student_id BIGINT NOT NULL,          -- From user-service
                                     section_id BIGINT NOT NULL,
                                     academic_year_id BIGINT NOT NULL,
                                     enrollment_date DATE NOT NULL,
                                     roll_number INTEGER,
                                     status VARCHAR(20) NOT NULL,         -- ACTIVE, PROMOTED, etc.
                                     promotion_date DATE,
                                     withdrawal_date DATE,
                                     withdrawal_reason TEXT,
                                     remarks TEXT,
                                     created_at TIMESTAMP DEFAULT NOW(),
                                     updated_at TIMESTAMP DEFAULT NOW(),

                                     UNIQUE(school_id, student_id, section_id, academic_year_id)
);

CREATE INDEX idx_enrollment_student ON student_enrollments(student_id);
CREATE INDEX idx_enrollment_section ON student_enrollments(section_id);
CREATE INDEX idx_enrollment_status ON student_enrollments(status);
CREATE INDEX idx_enrollment_roll_number ON student_enrollments(section_id, roll_number);
