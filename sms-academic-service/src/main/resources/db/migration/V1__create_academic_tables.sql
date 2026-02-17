-- Academic Years Table
CREATE TABLE IF NOT EXISTS academic_years (
                                              id BIGSERIAL PRIMARY KEY,
                                              school_id BIGINT NOT NULL,
                                              year_name VARCHAR(255) NOT NULL,
                                              start_date DATE NOT NULL,
                                              end_date DATE NOT NULL,
                                              is_current BOOLEAN DEFAULT FALSE,
                                              is_active BOOLEAN DEFAULT TRUE,
                                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                              CONSTRAINT uq_academic_year_school_name UNIQUE (school_id, year_name)
);

CREATE INDEX idx_academic_year_school ON academic_years(school_id);
CREATE INDEX idx_academic_year_current ON academic_years(is_current);

COMMENT ON TABLE academic_years IS 'Stores academic year information';
COMMENT ON COLUMN academic_years.is_current IS 'Indicates if this is the current active academic year';

-- Terms Table
CREATE TABLE IF NOT EXISTS terms (
                                     id BIGSERIAL PRIMARY KEY,
                                     school_id BIGINT NOT NULL,
                                     academic_year_id BIGINT NOT NULL,
                                     term_name VARCHAR(255) NOT NULL,
                                     term_number INTEGER NOT NULL,
                                     start_date DATE NOT NULL,
                                     end_date DATE NOT NULL,
                                     is_current BOOLEAN DEFAULT FALSE,
                                     is_active BOOLEAN DEFAULT TRUE,
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT uq_term_school_year_number UNIQUE (school_id, academic_year_id, term_number)
);

CREATE INDEX idx_term_school ON terms(school_id);
CREATE INDEX idx_term_academic_year ON terms(academic_year_id);
CREATE INDEX idx_term_current ON terms(is_current);

COMMENT ON TABLE terms IS 'Stores academic term/semester information';