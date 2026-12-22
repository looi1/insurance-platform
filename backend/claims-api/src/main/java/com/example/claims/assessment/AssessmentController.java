package com.example.claims.assessment;

import com.example.claims.assessment.dto.ApproveRequest;
import com.example.claims.assessment.dto.AssessmentRequest;
import com.example.claims.assessment.dto.RejectRequest;
import com.example.claims.assessment.dto.StaffClaimResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/claims/{id}")
@PreAuthorize("hasRole('OFFICER')")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    /** Managers can view any claim, and officers only their own. */
    @GetMapping
    @PreAuthorize("hasAnyRole('OFFICER', 'MANAGER')")
    public StaffClaimResponse getClaim(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, HttpServletRequest request) {
        return request.isUserInRole("MANAGER")
                ? assessmentService.getClaimAsManager(id)
                : assessmentService.getClaimAsOfficer(officerId(jwt), id);
    }

    @PutMapping("/assessment")
    public StaffClaimResponse assess(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody AssessmentRequest request) {
        return assessmentService.assess(officerId(jwt), id, request);
    }

    @PostMapping("/approve")
    public StaffClaimResponse approve(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody ApproveRequest request) {
        return assessmentService.approve(officerId(jwt), id, request);
    }

    @PostMapping("/reject")
    public StaffClaimResponse reject(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody RejectRequest request) {
        return assessmentService.reject(officerId(jwt), id, request.reason());
    }

    @PostMapping("/settle")
    public StaffClaimResponse settle(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return assessmentService.settle(officerId(jwt), id);
    }

    private static UUID officerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
