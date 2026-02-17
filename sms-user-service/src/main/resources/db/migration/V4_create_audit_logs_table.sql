CREATE TABLE IF NOT EXISTS audit_logs (
                                          id BIGSERIAL PRIMARY KEY,
                                          school_id BIGINT NOT NULL,
                                          user_id BIGINT,
                                          action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    old_value TEXT,
    new_value TEXT,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_school FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_audit_action CHECK (action IN (
                                       'CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGOUT',
                                       'LOGIN_FAILED', 'PASSWORD_CHANGE', 'PASSWORD_RESET',
                                       'PERMISSION_CHANGE', 'SETTINGS_CHANGE', 'EXPORT',
                                       'IMPORT', 'APPROVE', 'REJECT', 'PUBLISH'
                                                 ))
    );

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_audit_school ON audit_logs(school_id);
CREATE INDEX IF NOT EXISTS idx_audit_user ON audit_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_created ON audit_logs(created_at);
CREATE INDEX IF NOT EXISTS idx_audit_action ON audit_logs(action);

-- Add comments
COMMENT ON TABLE audit_logs IS 'Stores audit trail of all system activities';
COMMENT ON COLUMN audit_logs.old_value IS 'JSON string of old values before change';
COMMENT ON COLUMN audit_logs.new_value IS 'JSON string of new values after change';