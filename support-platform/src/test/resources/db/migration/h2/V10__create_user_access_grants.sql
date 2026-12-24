CREATE TABLE IF NOT EXISTS user_access_grants (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(150) NOT NULL,
    role VARCHAR(40) NOT NULL,
    application_name VARCHAR(120) NOT NULL,
    environment VARCHAR(60) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    granted_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_access_grant UNIQUE (username, role, application_name, environment)
);

CREATE INDEX IF NOT EXISTS idx_user_access_grants_user ON user_access_grants(username);
CREATE INDEX IF NOT EXISTS idx_user_access_grants_app_env ON user_access_grants(application_name, environment);
