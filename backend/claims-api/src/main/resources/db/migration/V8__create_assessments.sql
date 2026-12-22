CREATE TABLE claims.assessments (
    id                 UUID           PRIMARY KEY,
    -- Unique, so a claim has one assessment, which stays with it if the officer changes.
    claim_id           UUID           NOT NULL UNIQUE REFERENCES claims.claims (id),
    coverage_confirmed BOOLEAN        NOT NULL,
    -- What the claim is expected to cost.
    reserve_amount     NUMERIC(15, 2) NOT NULL CHECK (reserve_amount >= 0),
    notes              VARCHAR(2000),
    assessed_at        TIMESTAMPTZ    NOT NULL,
    approved_amount    NUMERIC(15, 2) CHECK (approved_amount > 0),
    decision_reason    VARCHAR(1000),
    decided_at         TIMESTAMPTZ,
    settled_at         TIMESTAMPTZ
);
