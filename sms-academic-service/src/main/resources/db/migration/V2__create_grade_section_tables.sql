-- Grades Table
CREATE TABLE IF NOT EXISTS grades (
                                      id BIGSERIAL PRIMARY KEY,
                                      school_id BIGINT NOT NULL,
                                      grade_name VARCHAR(255) NOT NULL,
                                      grade_code VARCHAR(50) NOT NULL,
                                      grade_order INTEGER NOT NULL,
                                      description TEXT,
                                      is_active BOOLEAN DEFAULT TRUE,
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT uq_grade_school_code UNIQUE (school_id, grade_code)
);

CREATE INDEX idx_grade_school ON grades(school_id);
CREATE INDEX idx_grade_order ON grades(grade_order);

COMMENT ON TABLE grades IS 'Stores grade/class information';

-- Sections Table
CREATE TABLE IF NOT EXISTS sections (
                                        id BIGSERIAL PRIMARY KEY,
                                        school_id BIGINT NOT NULL,
                                        grade_id BIGINT NOT NULL,
                                        academic_year_id BIGINT NOT NULL,
                                        section_name VARCHAR(50) NOT NULL,
                                        section_code VARCHAR(50) NOT NULL,
                                        max_students INTEGER DEFAULT 40,
                                        current_strength INTEGER DEFAULT 0,
                                        class_teacher_id BIGINT,
                                        room_number VARCHAR(50),
                                        is_active BOOLEAN DEFAULT TRUE,
                                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                        CONSTRAINT uq_section_school_grade_year_code UNIQUE (school_id, grade_id, academic_year_id, section_code)
);

CREATE INDEX idx_section_school ON sections(school_id);
CREATE INDEX idx_section_grade ON sections(grade_id);
CREATE INDEX idx_section_academic_year ON sections(academic_year_id);

COMMENT ON TABLE sections IS 'Stores section/division information for each grade';