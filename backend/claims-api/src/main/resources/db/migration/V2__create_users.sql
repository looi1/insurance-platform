CREATE TABLE claims.users (
    id            UUID         PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    market        VARCHAR(2),

    -- Stored in lower case, so the same email cannot be registered twice with different casing.
    CONSTRAINT users_email_lower_case CHECK (email = lower(email)),
    CONSTRAINT users_role_valid CHECK (role IN ('CLAIMANT', 'OFFICER', 'MANAGER')),
    -- An officer's market decides which claims they see. Managers see all markets.
    CONSTRAINT users_officer_has_market CHECK (role <> 'OFFICER' OR market IS NOT NULL)
);
