-- Subjects Table
CREATE TABLE IF NOT EXISTS subjects (
                                        id BIGSERIAL PRIMARY KEY,
                                        school_id BIGINT NOT NULL,
                                        subject_name VARCHAR(255) NOT NULL,
                                        subject_code VARCHAR(50) NOT NULL,
                                        subject_type VARCHAR(50),
                                        description TEXT,
                                        is_active BOOLEAN DEFAULT TRUE,
                                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                        CONSTRAINT uq_subject_school_code UNIQUE (school_id, subject_code),
                                        CONSTRAINT chk_subject_type CHECK (subject_type IN ('CORE', 'ELECTIVE', 'CO_CURRICULAR', 'OPTIONAL'))
);

CREATE INDEX idx_subject_school ON subjects(school_id);
CREATE INDEX idx_subject_type ON subjects(subject_type);

COMMENT ON TABLE subjects IS 'Stores subject/course information';

-- Grade Subjects Table (mapping subjects to grades)
CREATE TABLE IF NOT EXISTS grade_subjects (
                                              id BIGSERIAL PRIMARY KEY,
                                              school_id BIGINT NOT NULL,
                                              grade_id BIGINT NOT NULL,
                                              subject_id BIGINT NOT NULL,
                                              academic_year_id BIGINT NOT NULL,
                                              is_mandatory BOOLEAN DEFAULT TRUE,
                                              credit_hours INTEGER,
                                              total_marks INTEGER DEFAULT 100,
                                              passing_marks INTEGER DEFAULT 40,
                                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                              CONSTRAINT uq_grade_subject_school_grade_subject_year UNIQUE (school_id, grade_id, subject_id, academic_year_id)
);

CREATE INDEX idx_grade_subject_school ON grade_subjects(school_id);
CREATE INDEX idx_grade_subject_grade ON grade_subjects(grade_id);
CREATE INDEX idx_grade_subject_subject ON grade_subjects(subject_id);
CREATE INDEX idx_grade_subject_year ON grade_subjects(academic_year_id);

COMMENT ON TABLE grade_subjects IS 'Maps subjects to grades for specific academic years';

-- Section Subjects Table (assigning teachers to section subjects)
CREATE TABLE IF NOT EXISTS section_subjects (
                                                id BIGSERIAL PRIMARY KEY,
                                                school_id BIGINT NOT NULL,
                                                section_id BIGINT NOT NULL,
                                                subject_id BIGINT NOT NULL,
                                                teacher_id BIGINT NOT NULL,
                                                academic_year_id BIGINT NOT NULL,
                                                term_id BIGINT,
                                                periods_per_week INTEGER,
                                                is_active BOOLEAN DEFAULT TRUE,
                                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                CONSTRAINT uq_section_subject_section_subject_year UNIQUE (section_id, subject_id, academic_year_id)
);

CREATE INDEX idx_section_subject_school ON section_subjects(school_id);
CREATE INDEX idx_section_subject_section ON section_subjects(section_id);
CREATE INDEX idx_section_subject_subject ON section_subjects(subject_id);
CREATE INDEX idx_section_subject_teacher ON section_subjects(teacher_id);

COMMENT ON TABLE section_subjects IS 'Assigns teachers to subjects for specific sections';