-- Gives each claim a short number that people can read out, such as CLM-1001.
CREATE SEQUENCE claims.claim_number_seq START WITH 1001;

CREATE TABLE claims.claims (
    id                   UUID           PRIMARY KEY,
    claim_number         VARCHAR(20)    NOT NULL UNIQUE,
    claimant_id          UUID           NOT NULL REFERENCES claims.users (id),
    type                 VARCHAR(20)    NOT NULL,
    status               VARCHAR(20)    NOT NULL,
    policy_number        VARCHAR(50)    NOT NULL,
    -- All amounts are in US dollars.
    estimated_amount     NUMERIC(15, 2) NOT NULL,
    incident_date        DATE           NOT NULL,
    incident_location    VARCHAR(255)   NOT NULL,
    description          VARCHAR(2000)  NOT NULL,
    vehicle_registration VARCHAR(20),
    property_address     VARCHAR(255),
    property_postcode    VARCHAR(10),
    submitted_at         TIMESTAMPTZ    NOT NULL,
    -- Goes up with every change, so two people cannot overwrite each other's update.
    version              BIGINT         NOT NULL,

    CONSTRAINT claims_status_valid CHECK (status IN
        ('SUBMITTED', 'UNDER_REVIEW', 'INFO_REQUESTED', 'APPROVED', 'REJECTED', 'SETTLED')),
    CONSTRAINT claims_amount_positive CHECK (estimated_amount > 0),
    CONSTRAINT claims_type_has_details CHECK (
        (type = 'MOTOR' AND vehicle_registration IS NOT NULL)
        OR (type = 'PROPERTY' AND property_address IS NOT NULL AND property_postcode IS NOT NULL))
);

CREATE INDEX claims_claimant_idx ON claims.claims (claimant_id);
