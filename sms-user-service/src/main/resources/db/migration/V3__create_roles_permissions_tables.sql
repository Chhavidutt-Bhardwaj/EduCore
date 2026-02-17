-- Create roles table
CREATE TABLE IF NOT EXISTS roles (
                                     id BIGSERIAL PRIMARY KEY,
                                     school_id BIGINT NOT NULL,
                                     role_name VARCHAR(100) NOT NULL,
    role_code VARCHAR(50) NOT NULL,
    description TEXT,
    is_system_role BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_role_school FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE,
    CONSTRAINT uq_role_school_name UNIQUE (school_id, role_name)
    );

-- Create permissions table
CREATE TABLE IF NOT EXISTS permissions (
                                           id BIGSERIAL PRIMARY KEY,
                                           school_id BIGINT NOT NULL,
                                           permission_name VARCHAR(100) NOT NULL,
    permission_code VARCHAR(50) NOT NULL,
    module VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_permission_school FOREIGN KEY (school_id) REFERENCES schools(id) ON DELETE CASCADE,
    CONSTRAINT uq_permission_school_name UNIQUE (school_id, permission_name),
    CONSTRAINT chk_permission_module CHECK (module IN (
                                            'USER_MANAGEMENT', 'STUDENT_MANAGEMENT', 'ACADEMIC_MANAGEMENT',
                                            'FEE_MANAGEMENT', 'STAFF_MANAGEMENT', 'ATTENDANCE',
                                            'EXAM_MANAGEMENT', 'LIBRARY', 'TRANSPORT',
                                            'COMMUNICATION', 'REPORTS', 'SETTINGS'
                                                      )),
    CONSTRAINT chk_permission_action CHECK (action IN (
                                            'CREATE', 'READ', 'UPDATE', 'DELETE',
                                            'APPROVE', 'PUBLISH', 'EXPORT'
                                                      ))
    );

-- Create user_roles junction table
CREATE TABLE IF NOT EXISTS user_roles (
                                          user_id BIGINT NOT NULL,
                                          role_id BIGINT NOT NULL,

                                          PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
    );

-- Create role_permissions junction table
CREATE TABLE IF NOT EXISTS role_permissions (
                                                role_id BIGINT NOT NULL,
                                                permission_id BIGINT NOT NULL,

                                                PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
    );

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_role_school ON roles(school_id);
CREATE INDEX IF NOT EXISTS idx_role_name ON roles(role_name);
CREATE INDEX IF NOT EXISTS idx_permission_school ON permissions(school_id);
CREATE INDEX IF NOT EXISTS idx_permission_module ON permissions(module);
CREATE INDEX IF NOT EXISTS idx_user_roles_user ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role ON user_roles(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_role ON role_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_permission ON role_permissions(permission_id);

-- Add comments
COMMENT ON TABLE roles IS 'Stores custom roles for role-based access control';
COMMENT ON TABLE permissions IS 'Stores granular permissions for different modules';
COMMENT ON TABLE user_roles IS 'Junction table linking users to roles';
COMMENT ON TABLE role_permissions IS 'Junction table linking roles to permissions';