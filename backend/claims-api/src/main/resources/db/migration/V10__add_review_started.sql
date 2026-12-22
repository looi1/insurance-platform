-- Stays true if the claim returns to the queue, so the claimant still cannot edit it.
ALTER TABLE claims.claims ADD COLUMN review_started BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE claims.claims c SET review_started = TRUE
WHERE EXISTS (SELECT 1 FROM claims.claim_history h WHERE h.claim_id = c.id AND h.action = 'PICKED_UP');
