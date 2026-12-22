package com.example.claims.claim;

import com.example.claims.claim.dto.ClaimRequest;
import com.example.claims.claim.dto.ClaimResponse;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;

    public ClaimService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @Transactional
    public ClaimResponse submit(UUID claimantId, ClaimRequest request) {
        String claimNumber = "CLM-" + claimRepository.nextClaimNumber();
        Claim claim = claimRepository.save(new Claim(claimNumber, claimantId, request.toDetails()));
        return ClaimResponse.from(claim);
    }

    @Transactional(readOnly = true)
    public ClaimResponse getOwnClaim(UUID claimantId, UUID claimId) {
        return claimRepository.findByIdAndClaimantId(claimId, claimantId)
                .map(ClaimResponse::from)
                .orElseThrow(() -> new ClaimNotFoundException(claimId));
    }
}
