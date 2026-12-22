CREATE TABLE claims.claim_history (
    id           UUID        PRIMARY KEY,
    claim_id     UUID        NOT NULL REFERENCES claims.claims (id),
    action       VARCHAR(30) NOT NULL,
    performed_by UUID        NOT NULL REFERENCES claims.users (id),
    created_at   TIMESTAMPTZ NOT NULL
);

CREATE INDEX claim_history_claim_idx ON claims.claim_history (claim_id);
