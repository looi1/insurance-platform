ALTER TABLE claims.claims DROP CONSTRAINT claims_status_valid;
ALTER TABLE claims.claims ADD CONSTRAINT claims_status_valid CHECK (status IN
    ('SUBMITTED', 'UNDER_REVIEW', 'INFO_REQUESTED', 'PENDING_APPROVAL', 'APPROVED', 'ACCEPTED', 'REJECTED', 'SETTLED'));

-- Why the claimant did not accept the approved amount.
ALTER TABLE claims.assessments ADD COLUMN decline_reason VARCHAR(1000);
