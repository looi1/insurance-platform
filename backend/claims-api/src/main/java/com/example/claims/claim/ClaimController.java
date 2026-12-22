package com.example.claims.claim;

import com.example.claims.claim.dto.ClaimHistoryResponse;
import com.example.claims.claim.dto.ClaimRequest;
import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.dto.EditClaimRequest;
import com.example.claims.claim.dto.PolicyNumberRequest;
import com.example.claims.claim.dto.PolicyNumberResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The claimant always comes from the token, never from the request, so nobody can act as someone else. */
@RestController
@RequestMapping("/api/claims")
@PreAuthorize("hasRole('CLAIMANT')")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ClaimRequest request) {
        return claimService.submit(claimantId(jwt), request);
    }

    @GetMapping
    public List<ClaimResponse> getOwnClaims(@AuthenticationPrincipal Jwt jwt) {
        return claimService.getOwnClaims(claimantId(jwt));
    }

    @GetMapping("/{id}")
    public ClaimResponse getOwnClaim(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return claimService.getOwnClaim(claimantId(jwt), id);
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getOwnClaimHistory(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return claimService.getOwnClaimHistory(claimantId(jwt), id);
    }

    @PutMapping("/{id}")
    public ClaimResponse edit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody EditClaimRequest request) {
        return claimService.edit(claimantId(jwt), id, request);
    }

    /** A POST, so that the answer is sent in the body and never appears in a URL. */
    @PostMapping("/{id}/policy-number")
    public PolicyNumberResponse revealPolicyNumber(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody PolicyNumberRequest request) {
        return claimService.revealPolicyNumber(claimantId(jwt), id, request.answer());
    }

    private static UUID claimantId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
