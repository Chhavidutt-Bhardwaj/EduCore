-- V11__create_promotion_history_table.sql
-- Tracks all student promotions/detentions for audit trail.

CREATE TABLE IF NOT EXISTS student_promotion_history (
                                                         id                  BIGSERIAL PRIMARY KEY,
                                                         school_id           BIGINT NOT NULL,
                                                         student_id          BIGINT NOT NULL,
                                                         exam_id             BIGINT,
                                                         from_section_id     BIGINT,
                                                         to_section_id       BIGINT NOT NULL,
                                                         from_academic_year_id BIGINT,
                                                         to_academic_year_id BIGINT NOT NULL,
                                                         promotion_status    VARCHAR(20) NOT NULL CHECK (promotion_status IN ('PROMOTED', 'DETAINED')),
                                                         exam_percentage     DECIMAL(5,2),
                                                         attendance_percentage DECIMAL(5,2),
                                                         promoted_by         BIGINT,
                                                         remarks             TEXT,
                                                         promoted_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                                         CONSTRAINT fk_promo_from_section FOREIGN KEY (from_section_id) REFERENCES sections(id),
                                                         CONSTRAINT fk_promo_to_section   FOREIGN KEY (to_section_id)   REFERENCES sections(id),
                                                         CONSTRAINT fk_promo_to_year      FOREIGN KEY (to_academic_year_id) REFERENCES academic_years(id)
);

CREATE INDEX idx_promotion_school      ON student_promotion_history(school_id);
CREATE INDEX idx_promotion_student     ON student_promotion_history(student_id);
CREATE INDEX idx_promotion_from_year   ON student_promotion_history(from_academic_year_id);
CREATE INDEX idx_promotion_status      ON student_promotion_history(promotion_status);
CREATE INDEX idx_promotion_promoted_at ON student_promotion_history(promoted_at);

COMMENT ON TABLE student_promotion_history IS 'Audit trail of all student promotions and detentions at year-end';