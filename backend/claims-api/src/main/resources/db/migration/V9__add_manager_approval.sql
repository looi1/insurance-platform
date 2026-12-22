ALTER TABLE claims.claims DROP CONSTRAINT claims_status_valid;
ALTER TABLE claims.claims ADD CONSTRAINT claims_status_valid CHECK (status IN
    ('SUBMITTED', 'UNDER_REVIEW', 'INFO_REQUESTED', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'SETTLED'));

-- Why a manager returned the claim to its officer.
ALTER TABLE claims.assessments ADD COLUMN send_back_reason VARCHAR(1000);
