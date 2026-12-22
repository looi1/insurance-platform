package com.example.claims.assessment;

import com.example.claims.assessment.dto.AcceptRequest;
import com.example.claims.assessment.dto.DecisionResponse;
import com.example.claims.assessment.dto.DeclineRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Lets claimants read the decision on their own claim, and accept or decline an approved amount. */
@RestController
@PreAuthorize("hasRole('CLAIMANT')")
public class DecisionController {

    private final AssessmentService assessmentService;

    public DecisionController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    /** Returns 404 until there is a decision. */
    @GetMapping("/api/claims/{id}/decision")
    public ResponseEntity<DecisionResponse> getOwnDecision(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ResponseEntity.of(assessmentService.getOwnDecision(claimantId(jwt), id));
    }

    @PostMapping("/api/claims/{id}/decision/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accept(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody AcceptRequest request) {
        assessmentService.acceptOutcome(claimantId(jwt), id, request.approvedAmount());
    }

    @PostMapping("/api/claims/{id}/decision/decline")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decline(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody DeclineRequest request) {
        assessmentService.declineOutcome(claimantId(jwt), id, request.reason());
    }

    private static UUID claimantId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
