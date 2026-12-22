package com.example.claims.assessment;

import com.example.claims.assessment.dto.DecisionResponse;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Lets claimants read the decision on their own claim. */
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
        return ResponseEntity.of(assessmentService.getOwnDecision(UUID.fromString(jwt.getSubject()), id));
    }
}
