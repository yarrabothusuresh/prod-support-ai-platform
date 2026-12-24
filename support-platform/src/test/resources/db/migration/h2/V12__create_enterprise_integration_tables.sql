CREATE TABLE IF NOT EXISTS external_incident_links (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    system_type VARCHAR(40) NOT NULL,
    external_system VARCHAR(60) NOT NULL,
    external_ref_id VARCHAR(150) NOT NULL,
    external_url VARCHAR(500),
    sync_status VARCHAR(30) NOT NULL,
    last_error VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ext_incident_links_incident ON external_incident_links(incident_id);

CREATE TABLE IF NOT EXISTS integration_outbox_events (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT REFERENCES incidents(id) ON DELETE SET NULL,
    target_type VARCHAR(40) NOT NULL,
    target_system VARCHAR(60) NOT NULL,
    event_type VARCHAR(60) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(30) NOT NULL,
    attempt_count INTEGER NOT NULL DEFAULT 0,
    max_attempts INTEGER NOT NULL DEFAULT 3,
    last_error VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_outbox_status ON integration_outbox_events(status);
CREATE INDEX IF NOT EXISTS idx_outbox_incident ON integration_outbox_events(incident_id);
