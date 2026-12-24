ALTER TABLE incidents ADD COLUMN correlation_fingerprint VARCHAR(160);
ALTER TABLE incidents ADD COLUMN signal_family VARCHAR(80);
ALTER TABLE incidents ADD COLUMN ack_due_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE incidents ADD COLUMN resolve_due_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE incidents ADD COLUMN ack_sla_breached BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE incidents ADD COLUMN resolve_sla_breached BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE incidents ADD COLUMN escalation_level INTEGER NOT NULL DEFAULT 0;
ALTER TABLE incidents ADD COLUMN duplicate_suppressed_count INTEGER NOT NULL DEFAULT 0;

CREATE INDEX IF NOT EXISTS idx_incidents_fingerprint ON incidents(correlation_fingerprint);

CREATE TABLE IF NOT EXISTS sla_policies (
    id BIGSERIAL PRIMARY KEY,
    severity VARCHAR(10) NOT NULL,
    acknowledge_minutes INTEGER NOT NULL,
    resolve_minutes INTEGER NOT NULL,
    escalation_target VARCHAR(150) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_sla_policies_severity UNIQUE (severity)
);

CREATE TABLE IF NOT EXISTS incident_escalations (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    escalation_level INTEGER NOT NULL,
    escalation_target VARCHAR(150) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    triggered_by VARCHAR(120) NOT NULL,
    escalated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_incident_escalations_incident ON incident_escalations(incident_id);

INSERT INTO sla_policies (severity, acknowledge_minutes, resolve_minutes, escalation_target, enabled)
VALUES
    ('SEV1', 5, 60, 'on-call-lead', TRUE),
    ('SEV2', 15, 240, 'team-lead', TRUE),
    ('SEV3', 60, 1440, 'support-queue', TRUE),
    ('SEV4', 240, 4320, 'support-queue', TRUE);
