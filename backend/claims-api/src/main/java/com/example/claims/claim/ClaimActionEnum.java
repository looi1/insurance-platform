package com.example.claims.claim;

/** What can appear in a claim's history. Each feature adds its own actions. */
public enum ClaimActionEnum {
    SUBMITTED,
    EDITED,
    PICKED_UP,
    RETURNED_TO_QUEUE,
    INFO_REQUESTED,
    INFO_PROVIDED,
    ASSESSED,
    SENT_FOR_APPROVAL,
    SENT_BACK,
    APPROVED,
    REJECTED,
    OUTCOME_ACCEPTED,
    OUTCOME_DECLINED,
    SETTLED
}
