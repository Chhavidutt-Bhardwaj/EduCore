-- Curriculum Table
CREATE TABLE IF NOT EXISTS curriculum (
                                          id BIGSERIAL PRIMARY KEY,
                                          school_id BIGINT NOT NULL,
                                          grade_subject_id BIGINT NOT NULL,
                                          academic_year_id BIGINT NOT NULL,
                                          term_id BIGINT,
                                          chapter_name VARCHAR(255) NOT NULL,
                                          chapter_number INTEGER,
                                          description TEXT,
                                          learning_objectives TEXT,
                                          teaching_hours INTEGER,
                                          sequence_order INTEGER NOT NULL,
                                          is_completed BOOLEAN DEFAULT FALSE,
                                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_curriculum_school ON curriculum(school_id);
CREATE INDEX idx_curriculum_grade_subject ON curriculum(grade_subject_id);
CREATE INDEX idx_curriculum_academic_year ON curriculum(academic_year_id);
CREATE INDEX idx_curriculum_sequence ON curriculum(sequence_order);

COMMENT ON TABLE curriculum IS 'Stores curriculum/syllabus chapters for subjects';

-- Grading Scales Table
CREATE TABLE IF NOT EXISTS grading_scales (
                                              id BIGSERIAL PRIMARY KEY,
                                              school_id BIGINT NOT NULL,
                                              scale_name VARCHAR(255) NOT NULL,
                                              description TEXT,
                                              is_default BOOLEAN DEFAULT FALSE,
                                              is_active BOOLEAN DEFAULT TRUE,
                                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_grading_scale_school ON grading_scales(school_id);

COMMENT ON TABLE grading_scales IS 'Stores different grading scales';

-- Grade Scale Details Table
CREATE TABLE IF NOT EXISTS grade_scale_details (
                                                   id BIGSERIAL PRIMARY KEY,
                                                   grading_scale_id BIGINT NOT NULL,
                                                   grade_letter VARCHAR(10) NOT NULL,
                                                   min_percentage DECIMAL(5,2) NOT NULL,
                                                   max_percentage DECIMAL(5,2) NOT NULL,
                                                   grade_point DECIMAL(4,2),
                                                   description TEXT,
                                                   sequence_order INTEGER NOT NULL
);

CREATE INDEX idx_grade_scale_detail_scale ON grade_scale_details(grading_scale_id);

COMMENT ON TABLE grade_scale_details IS 'Stores grade letter ranges for grading scales';