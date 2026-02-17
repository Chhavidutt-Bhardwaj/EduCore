-- Exam Types Table
CREATE TABLE IF NOT EXISTS exam_types (
                                          id BIGSERIAL PRIMARY KEY,
                                          school_id BIGINT NOT NULL,
                                          exam_type_name VARCHAR(255) NOT NULL,
                                          exam_code VARCHAR(50) NOT NULL,
                                          weightage DECIMAL(5,2),
                                          description TEXT,
                                          is_active BOOLEAN DEFAULT TRUE,
                                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                          CONSTRAINT uq_exam_type_school_code UNIQUE (school_id, exam_code)
);

CREATE INDEX idx_exam_type_school ON exam_types(school_id);

COMMENT ON TABLE exam_types IS 'Stores different types of exams (Midterm, Final, Quiz, etc.)';

-- Exams Table
CREATE TABLE IF NOT EXISTS exams (
                                     id BIGSERIAL PRIMARY KEY,
                                     school_id BIGINT NOT NULL,
                                     exam_type_id BIGINT NOT NULL,
                                     academic_year_id BIGINT NOT NULL,
                                     term_id BIGINT,
                                     exam_name VARCHAR(255) NOT NULL,
                                     exam_code VARCHAR(50),
                                     start_date DATE NOT NULL,
                                     end_date DATE NOT NULL,
                                     grading_scale_id BIGINT,
                                     result_publish_date DATE,
                                     is_published BOOLEAN DEFAULT FALSE,
                                     remarks TEXT,
                                     is_active BOOLEAN DEFAULT TRUE,
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_exam_school ON exams(school_id);
CREATE INDEX idx_exam_type ON exams(exam_type_id);
CREATE INDEX idx_exam_academic_year ON exams(academic_year_id);
CREATE INDEX idx_exam_term ON exams(term_id);

COMMENT ON TABLE exams IS 'Stores exam information';

-- Exam Schedules Table
CREATE TABLE IF NOT EXISTS exam_schedules (
                                              id BIGSERIAL PRIMARY KEY,
                                              school_id BIGINT NOT NULL,
                                              exam_id BIGINT NOT NULL,
                                              section_subject_id BIGINT NOT NULL,
                                              exam_date DATE NOT NULL,
                                              start_time TIME NOT NULL,
                                              end_time TIME NOT NULL,
                                              total_marks DECIMAL(10,2) NOT NULL,
                                              passing_marks DECIMAL(10,2) NOT NULL,
                                              room_number VARCHAR(50),
                                              invigilator_id BIGINT,
                                              instructions TEXT,
                                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_exam_schedule_school ON exam_schedules(school_id);
CREATE INDEX idx_exam_schedule_exam ON exam_schedules(exam_id);
CREATE INDEX idx_exam_schedule_section_subject ON exam_schedules(section_subject_id);
CREATE INDEX idx_exam_schedule_date ON exam_schedules(exam_date);

COMMENT ON TABLE exam_schedules IS 'Stores detailed schedule for each exam subject';

-- Student Exam Marks Table
CREATE TABLE IF NOT EXISTS student_exam_marks (
                                                  id BIGSERIAL PRIMARY KEY,
                                                  school_id BIGINT NOT NULL,
                                                  exam_schedule_id BIGINT NOT NULL,
                                                  student_id BIGINT NOT NULL,
                                                  marks_obtained DECIMAL(10,2),
                                                  total_marks DECIMAL(10,2) NOT NULL,
                                                  grade_letter VARCHAR(10),
                                                  grade_point DECIMAL(4,2),
                                                  is_absent BOOLEAN DEFAULT FALSE,
                                                  remarks TEXT,
                                                  entered_by BIGINT,
                                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                  CONSTRAINT uq_student_exam_mark_schedule_student UNIQUE (exam_schedule_id, student_id)
);

CREATE INDEX idx_student_exam_mark_school ON student_exam_marks(school_id);
CREATE INDEX idx_student_exam_mark_schedule ON student_exam_marks(exam_schedule_id);
CREATE INDEX idx_student_exam_mark_student ON student_exam_marks(student_id);

COMMENT ON TABLE student_exam_marks IS 'Stores marks obtained by students in exams';