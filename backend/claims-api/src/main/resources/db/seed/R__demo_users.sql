-- Demo teams and accounts, loaded only with the local profile. Every password is Password123!
INSERT INTO claims.teams (id, name)
VALUES
    (gen_random_uuid(), 'Team SG'),
    (gen_random_uuid(), 'Team MY')
ON CONFLICT (name) DO NOTHING;

INSERT INTO claims.users (id, email, password_hash, full_name, role, team_id)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'claimant1@example.com',  '$2a$10$1CcDI2naueMW2mebBNMWWO3wIOenTmkTMdVUdlpSBGnX0V7baifQq', 'Alice Lim',    'CLAIMANT', NULL),
    ('00000000-0000-0000-0000-000000000002', 'claimant2@example.com',  '$2a$10$1CcDI2naueMW2mebBNMWWO3wIOenTmkTMdVUdlpSBGnX0V7baifQq', 'Ben Kumar',    'CLAIMANT', NULL),
    ('00000000-0000-0000-0000-000000000003', 'officer.sg@example.com', '$2a$10$1CcDI2naueMW2mebBNMWWO3wIOenTmkTMdVUdlpSBGnX0V7baifQq', 'Mei Tan',      'OFFICER',  (SELECT id FROM claims.teams WHERE name = 'Team SG')),
    ('00000000-0000-0000-0000-000000000004', 'officer.my@example.com', '$2a$10$1CcDI2naueMW2mebBNMWWO3wIOenTmkTMdVUdlpSBGnX0V7baifQq', 'Farid Rahman', 'OFFICER',  (SELECT id FROM claims.teams WHERE name = 'Team MY')),
    ('00000000-0000-0000-0000-000000000005', 'manager@example.com',    '$2a$10$1CcDI2naueMW2mebBNMWWO3wIOenTmkTMdVUdlpSBGnX0V7baifQq', 'Grace Wong',   'MANAGER',  NULL)
ON CONFLICT (email) DO NOTHING;
