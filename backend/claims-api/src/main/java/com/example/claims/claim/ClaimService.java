package com.example.claims.claim;

import com.example.claims.claim.dto.ClaimHistoryResponse;
import com.example.claims.claim.dto.ClaimRequest;
import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.dto.EditClaimRequest;
import com.example.claims.claim.dto.PolicyNumberResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository claimHistoryRepository;

    public ClaimService(ClaimRepository claimRepository, ClaimHistoryRepository claimHistoryRepository) {
        this.claimRepository = claimRepository;
        this.claimHistoryRepository = claimHistoryRepository;
    }

    @Transactional
    public ClaimResponse submit(UUID claimantId, ClaimRequest request) {
        String claimNumber = "CLM-" + claimRepository.nextClaimNumber();
        Claim claim = claimRepository.save(new Claim(claimNumber, claimantId, request.toDetails()));
        recordHistory(claim, ClaimActionEnum.SUBMITTED, claimantId);
        return ClaimResponse.from(claim);
    }

    @Transactional(readOnly = true)
    public ClaimResponse getOwnClaim(UUID claimantId, UUID claimId) {
        return ClaimResponse.from(findOwnClaim(claimantId, claimId));
    }

    @Transactional
    public ClaimResponse edit(UUID claimantId, UUID claimId, EditClaimRequest request) {
        Claim claim = findOwnClaim(claimantId, claimId);
        requireCorrectAnswer(claim, request.answer());
        claim.edit(request.toDetails(claim));
        recordHistory(claim, ClaimActionEnum.EDITED, claimantId);
        return ClaimResponse.from(claim);
    }

    @Transactional(readOnly = true)
    public PolicyNumberResponse revealPolicyNumber(UUID claimantId, UUID claimId, String answer) {
        Claim claim = findOwnClaim(claimantId, claimId);
        requireCorrectAnswer(claim, answer);
        return new PolicyNumberResponse(claim.getPolicyNumber());
    }

    @Transactional(readOnly = true)
    public List<ClaimHistoryResponse> getOwnClaimHistory(UUID claimantId, UUID claimId) {
        Claim claim = findOwnClaim(claimantId, claimId);
        return claimHistoryRepository.findByClaimIdOrderByCreatedAt(claim.getId()).stream()
                .map(ClaimHistoryResponse::from)
                .toList();
    }

    /** Runs in the caller's transaction, so a change is never saved without its history. */
    private void recordHistory(Claim claim, ClaimActionEnum action, UUID performedBy) {
        claimHistoryRepository.save(new ClaimHistory(claim.getId(), action, performedBy));
    }

    private Claim findOwnClaim(UUID claimantId, UUID claimId) {
        return claimRepository.findByIdAndClaimantId(claimId, claimantId)
                .orElseThrow(() -> new ClaimNotFoundException(claimId));
    }

    private void requireCorrectAnswer(Claim claim, String answer) {
        if (!claim.isCorrectAnswer(answer)) {
            throw new WrongAnswerException();
        }
    }
}
