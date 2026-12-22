CREATE TABLE claims.claim_questions (
    id          UUID          PRIMARY KEY,
    claim_id    UUID          NOT NULL REFERENCES claims.claims (id),
    question    VARCHAR(1000) NOT NULL,
    asked_at    TIMESTAMPTZ   NOT NULL,
    answer      VARCHAR(2000),
    answered_at TIMESTAMPTZ
);

CREATE INDEX claim_questions_claim_idx ON claims.claim_questions (claim_id);
