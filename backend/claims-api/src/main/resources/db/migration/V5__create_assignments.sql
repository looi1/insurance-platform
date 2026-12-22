CREATE TABLE claims.assignments (
    id              UUID        PRIMARY KEY,
    -- Unique, so a claim can never have two officers.
    claim_id        UUID        NOT NULL UNIQUE REFERENCES claims.claims (id),
    officer_id      UUID        NOT NULL REFERENCES claims.users (id),
    assigned_at     TIMESTAMPTZ NOT NULL,
    -- When the officer last worked on the claim, to spot claims with no progress.
    last_updated_at TIMESTAMPTZ NOT NULL
);
