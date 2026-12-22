-- Lets the API reject one of two officer actions on the same claim at the same moment.
ALTER TABLE claims.assignments ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
