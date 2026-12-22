CREATE TABLE claims.notifications (
    id          UUID         PRIMARY KEY,
    -- Unique, because Kafka can deliver the same event more than once.
    event_id    UUID         NOT NULL UNIQUE,
    claimant_id UUID         NOT NULL REFERENCES claims.users (id),
    claim_id    UUID         NOT NULL REFERENCES claims.claims (id),
    message     VARCHAR(255) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    read_at     TIMESTAMPTZ
);

CREATE INDEX notifications_claimant_idx ON claims.notifications (claimant_id, created_at DESC);
