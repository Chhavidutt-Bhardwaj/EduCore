-- Assignments Table
CREATE TABLE IF NOT EXISTS assignments (
                                           id BIGSERIAL PRIMARY KEY,
                                           school_id BIGINT NOT NULL,
                                           section_subject_id BIGINT NOT NULL,
                                           title VARCHAR(255) NOT NULL,
                                           description TEXT,
                                           assignment_date DATE NOT NULL,
                                           due_date DATE NOT NULL,
                                           max_marks DECIMAL(10,2),
                                           attachment_url VARCHAR(500),
                                           is_active BOOLEAN DEFAULT TRUE,
                                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_assignment_school ON assignments(school_id);
CREATE INDEX idx_assignment_section_subject ON assignments(section_subject_id);
CREATE INDEX idx_assignment_due_date ON assignments(due_date);

COMMENT ON TABLE assignments IS 'Stores assignment information';

-- Assignment Submissions Table
CREATE TABLE IF NOT EXISTS assignment_submissions (
                                                      id BIGSERIAL PRIMARY KEY,
                                                      school_id BIGINT NOT NULL,
                                                      assignment_id BIGINT NOT NULL,
                                                      student_id BIGINT NOT NULL,
                                                      submission_date TIMESTAMP,
                                                      submission_text TEXT,
                                                      attachment_url VARCHAR(500),
                                                      marks_obtained DECIMAL(10,2),
                                                      feedback TEXT,
                                                      graded_by BIGINT,
                                                      graded_at TIMESTAMP,
                                                      status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                      CONSTRAINT uq_assignment_submission_assignment_student UNIQUE (assignment_id, student_id),
                                                      CONSTRAINT chk_submission_status CHECK (status IN ('PENDING', 'SUBMITTED', 'GRADED', 'LATE'))
);

CREATE INDEX idx_assignment_submission_school ON assignment_submissions(school_id);
CREATE INDEX idx_assignment_submission_assignment ON assignment_submissions(assignment_id);
CREATE INDEX idx_assignment_submission_student ON assignment_submissions(student_id);
CREATE INDEX idx_assignment_submission_status ON assignment_submissions(status);

COMMENT ON TABLE assignment_submissions IS 'Stores student assignment submissions';