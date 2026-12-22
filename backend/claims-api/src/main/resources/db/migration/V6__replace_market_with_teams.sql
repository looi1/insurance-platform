CREATE TABLE claims.teams (
    id   UUID         PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

ALTER TABLE claims.users ADD COLUMN team_id UUID REFERENCES claims.teams (id);

-- Officers who already exist move into a team named after their old market.
INSERT INTO claims.teams (id, name)
SELECT gen_random_uuid(), 'Team ' || market
FROM (SELECT DISTINCT market FROM claims.users WHERE role = 'OFFICER') AS officer_markets;

UPDATE claims.users
SET team_id = teams.id
FROM claims.teams
WHERE role = 'OFFICER' AND teams.name = 'Team ' || market;

ALTER TABLE claims.users DROP CONSTRAINT users_officer_has_market;
ALTER TABLE claims.users DROP COLUMN market;
ALTER TABLE claims.users ADD CONSTRAINT users_officer_has_team CHECK (role <> 'OFFICER' OR team_id IS NOT NULL);
