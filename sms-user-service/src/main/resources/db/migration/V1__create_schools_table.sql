CREATE TABLE IF NOT EXISTS schools (
                                       id BIGSERIAL PRIMARY KEY,
                                       subdomain VARCHAR(100) NOT NULL UNIQUE,
    school_name VARCHAR(255) NOT NULL,
    school_code VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),
    subscription_plan VARCHAR(50) NOT NULL DEFAULT 'BASIC',
    subscription_status VARCHAR(50) NOT NULL DEFAULT 'TRIAL',
    trial_end_date TIMESTAMP,
    subscription_start_date TIMESTAMP,
    subscription_end_date TIMESTAMP,
    max_students INTEGER DEFAULT 500,
    logo_url VARCHAR(500),
    website VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_school_subdomain ON schools(subdomain);
CREATE INDEX IF NOT EXISTS idx_school_code ON schools(school_code);
CREATE INDEX IF NOT EXISTS idx_school_email ON schools(email);
CREATE INDEX IF NOT EXISTS idx_school_subscription_status ON schools(subscription_status);

-- Add comments
COMMENT ON TABLE schools IS 'Stores information about schools/institutions';
COMMENT ON COLUMN schools.subdomain IS 'Unique subdomain for school (e.g., school1.sms.com)';
COMMENT ON COLUMN schools.subscription_plan IS 'BASIC, PROFESSIONAL, ENTERPRISE, CUSTOM';
COMMENT ON COLUMN schools.subscription_status IS 'TRIAL, ACTIVE, EXPIRED, SUSPENDED, CANCELLED';