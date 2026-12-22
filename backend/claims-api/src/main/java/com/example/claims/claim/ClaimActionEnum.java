package com.example.claims.claim;

/** What can appear in a claim's history. Each feature adds its own actions. */
public enum ClaimActionEnum {
    SUBMITTED,
    EDITED,
    PICKED_UP,
    RETURNED_TO_QUEUE,
    ASSESSED,
    SENT_FOR_APPROVAL,
    SENT_BACK,
    APPROVED,
    REJECTED,
    SETTLED
}
