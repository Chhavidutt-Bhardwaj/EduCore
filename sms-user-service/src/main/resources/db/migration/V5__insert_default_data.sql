-- Insert default super admin school (for system administration)
INSERT INTO schools (
    subdomain, school_name, school_code, email, phone,
    subscription_plan, subscription_status, is_active
) VALUES (
             'admin', 'System Administration', 'ADMIN001', 'admin@sms.com', '+1234567890',
             'ENTERPRISE', 'ACTIVE', TRUE
         ) ON CONFLICT (subdomain) DO NOTHING;

-- Insert default super admin user
INSERT INTO users (
    school_id, username, email, password_hash,
    first_name, last_name, user_type,
    is_active, is_email_verified
) VALUES (
             (SELECT id FROM schools WHERE subdomain = 'admin'),
             'superadmin',
             'superadmin@sms.com',
             '$2a$10$N9qo8uLOickgx2ZMRZoMye7VPxEH7aSPKe1sJxS1J3prNmLNn8bW2', -- password: Admin@123
             'Super',
             'Admin',
             'SUPER_ADMIN',
             TRUE,
             TRUE
         ) ON CONFLICT (school_id, email) DO NOTHING;

-- Insert default system roles
DO $$
DECLARE
v_school_id BIGINT;
BEGIN
SELECT id INTO v_school_id FROM schools WHERE subdomain = 'admin';

INSERT INTO roles (school_id, role_name, role_code, description, is_system_role, is_active)
VALUES
    (v_school_id, 'SUPER_ADMIN', 'SUPER_ADMIN', 'Full system access', TRUE, TRUE),
    (v_school_id, 'SCHOOL_ADMIN', 'SCHOOL_ADMIN', 'School administrator with full school access', TRUE, TRUE),
    (v_school_id, 'PRINCIPAL', 'PRINCIPAL', 'Principal with management access', TRUE, TRUE),
    (v_school_id, 'TEACHER', 'TEACHER', 'Teacher with classroom access', TRUE, TRUE),
    (v_school_id, 'STUDENT', 'STUDENT', 'Student with limited access', TRUE, TRUE),
    (v_school_id, 'PARENT', 'PARENT', 'Parent with child information access', TRUE, TRUE),
    (v_school_id, 'ACCOUNTANT', 'ACCOUNTANT', 'Accountant with financial access', TRUE, TRUE)
    ON CONFLICT (school_id, role_name) DO NOTHING;
END $$;

-- Insert default permissions
DO $$
DECLARE
v_school_id BIGINT;
BEGIN
SELECT id INTO v_school_id FROM schools WHERE subdomain = 'admin';

-- User Management Permissions
INSERT INTO permissions (school_id, permission_name, permission_code, module, action, description, is_active)
VALUES
    (v_school_id, 'Create User', 'USER_CREATE', 'USER_MANAGEMENT', 'CREATE', 'Create new users', TRUE),
    (v_school_id, 'Read User', 'USER_READ', 'USER_MANAGEMENT', 'READ', 'View user information', TRUE),
    (v_school_id, 'Update User', 'USER_UPDATE', 'USER_MANAGEMENT', 'UPDATE', 'Update user information', TRUE),
    (v_school_id, 'Delete User', 'USER_DELETE', 'USER_MANAGEMENT', 'DELETE', 'Delete users', TRUE),

    -- Student Management Permissions
    (v_school_id, 'Create Student', 'STUDENT_CREATE', 'STUDENT_MANAGEMENT', 'CREATE', 'Add new students', TRUE),
    (v_school_id, 'Read Student', 'STUDENT_READ', 'STUDENT_MANAGEMENT', 'READ', 'View student information', TRUE),
    (v_school_id, 'Update Student', 'STUDENT_UPDATE', 'STUDENT_MANAGEMENT', 'UPDATE', 'Update student information', TRUE),
    (v_school_id, 'Delete Student', 'STUDENT_DELETE', 'STUDENT_MANAGEMENT', 'DELETE', 'Delete students', TRUE),

    -- Academic Management Permissions
    (v_school_id, 'Create Academic Year', 'ACADEMIC_CREATE', 'ACADEMIC_MANAGEMENT', 'CREATE', 'Create academic years', TRUE),
    (v_school_id, 'Read Academic', 'ACADEMIC_READ', 'ACADEMIC_MANAGEMENT', 'READ', 'View academic information', TRUE),
    (v_school_id, 'Update Academic', 'ACADEMIC_UPDATE', 'ACADEMIC_MANAGEMENT', 'UPDATE', 'Update academic information', TRUE),

    -- Fee Management Permissions
    (v_school_id, 'Create Fee', 'FEE_CREATE', 'FEE_MANAGEMENT', 'CREATE', 'Create fee structures', TRUE),
    (v_school_id, 'Read Fee', 'FEE_READ', 'FEE_MANAGEMENT', 'READ', 'View fee information', TRUE),
    (v_school_id, 'Update Fee', 'FEE_UPDATE', 'FEE_MANAGEMENT', 'UPDATE', 'Update fee information', TRUE),

    -- Attendance Permissions
    (v_school_id, 'Mark Attendance', 'ATTENDANCE_CREATE', 'ATTENDANCE', 'CREATE', 'Mark student attendance', TRUE),
    (v_school_id, 'Read Attendance', 'ATTENDANCE_READ', 'ATTENDANCE', 'READ', 'View attendance records', TRUE),

    -- Exam Management Permissions
    (v_school_id, 'Create Exam', 'EXAM_CREATE', 'EXAM_MANAGEMENT', 'CREATE', 'Create exams', TRUE),
    (v_school_id, 'Read Exam', 'EXAM_READ', 'EXAM_MANAGEMENT', 'READ', 'View exam information', TRUE),
    (v_school_id, 'Update Exam', 'EXAM_UPDATE', 'EXAM_MANAGEMENT', 'UPDATE', 'Update exam information', TRUE),
    (v_school_id, 'Publish Results', 'EXAM_PUBLISH', 'EXAM_MANAGEMENT', 'PUBLISH', 'Publish exam results', TRUE),

    -- Report Permissions
    (v_school_id, 'Generate Reports', 'REPORT_CREATE', 'REPORTS', 'CREATE', 'Generate various reports', TRUE),
    (v_school_id, 'Export Reports', 'REPORT_EXPORT', 'REPORTS', 'EXPORT', 'Export reports', TRUE)
    ON CONFLICT (school_id, permission_name) DO NOTHING;
END $$;

-- Assign all permissions to SUPER_ADMIN role
DO $$
DECLARE
v_super_admin_role_id BIGINT;
    v_permission_id BIGINT;
BEGIN
SELECT id INTO v_super_admin_role_id
FROM roles
WHERE role_code = 'SUPER_ADMIN' AND school_id = (SELECT id FROM schools WHERE subdomain = 'admin');

FOR v_permission_id IN
SELECT id FROM permissions WHERE school_id = (SELECT id FROM schools WHERE subdomain = 'admin')
    LOOP
INSERT INTO role_permissions (role_id, permission_id)
VALUES (v_super_admin_role_id, v_permission_id)
ON CONFLICT DO NOTHING;
END LOOP;
END $$;

-- Add comments
COMMENT ON TABLE schools IS 'Default super admin school created for system administration';
COMMENT ON TABLE users IS 'Default super admin user with credentials: superadmin@sms.com / Admin@123';