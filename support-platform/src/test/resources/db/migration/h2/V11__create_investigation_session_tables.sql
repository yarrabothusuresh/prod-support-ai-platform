CREATE TABLE IF NOT EXISTS investigation_sessions (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    incident_id BIGINT REFERENCES incidents(id) ON DELETE SET NULL,
    user_identity VARCHAR(150) NOT NULL,
    application_name VARCHAR(120) NOT NULL,
    environment VARCHAR(60) NOT NULL,
    initial_question TEXT NOT NULL,
    latest_summary TEXT,
    model_name VARCHAR(100),
    provider_name VARCHAR(60),
    evidence_count INTEGER NOT NULL DEFAULT 0,
    grounded BOOLEAN NOT NULL DEFAULT FALSE,
    total_latency_ms BIGINT NOT NULL DEFAULT 0,
    failure_reason VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_investigation_sessions_sid UNIQUE (session_id)
);

CREATE INDEX IF NOT EXISTS idx_inv_sessions_app_env ON investigation_sessions(application_name, environment);
CREATE INDEX IF NOT EXISTS idx_inv_sessions_incident ON investigation_sessions(incident_id);

CREATE TABLE IF NOT EXISTS investigation_messages (
    id BIGSERIAL PRIMARY KEY,
    session_ref_id BIGINT NOT NULL REFERENCES investigation_sessions(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    confidence VARCHAR(20),
    latency_ms BIGINT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_inv_messages_session ON investigation_messages(session_ref_id);

CREATE TABLE IF NOT EXISTS investigation_evidence (
    id BIGSERIAL PRIMARY KEY,
    session_ref_id BIGINT NOT NULL REFERENCES investigation_sessions(id) ON DELETE CASCADE,
    evidence_type VARCHAR(50) NOT NULL,
    source VARCHAR(150) NOT NULL,
    summary TEXT NOT NULL,
    reference_id VARCHAR(150),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_inv_evidence_session ON investigation_evidence(session_ref_id);

CREATE TABLE IF NOT EXISTS tool_execution_history (
    id BIGSERIAL PRIMARY KEY,
    session_ref_id BIGINT NOT NULL REFERENCES investigation_sessions(id) ON DELETE CASCADE,
    tool_name VARCHAR(100) NOT NULL,
    application_name VARCHAR(120) NOT NULL,
    environment VARCHAR(60) NOT NULL,
    success BOOLEAN NOT NULL,
    duration_ms BIGINT NOT NULL,
    error_message VARCHAR(500),
    executed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tool_history_session ON tool_execution_history(session_ref_id);

CREATE TABLE IF NOT EXISTS investigation_feedback (
    id BIGSERIAL PRIMARY KEY,
    session_ref_id BIGINT NOT NULL REFERENCES investigation_sessions(id) ON DELETE CASCADE,
    feedback_type VARCHAR(40) NOT NULL,
    comment TEXT,
    submitted_by VARCHAR(150) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_inv_feedback_session ON investigation_feedback(session_ref_id);
