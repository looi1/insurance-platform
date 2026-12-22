package com.example.claims.claim;

import com.example.claims.claim.dto.ClaimHistoryResponse;
import com.example.claims.claim.dto.ClaimRequest;
import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.dto.EditClaimRequest;
import com.example.claims.claim.dto.PolicyNumberResponse;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    private static final int QUEUE_PAGE_SIZE = 20;

    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ClaimService(
            ClaimRepository claimRepository,
            ClaimHistoryRepository claimHistoryRepository,
            ApplicationEventPublisher eventPublisher) {
        this.claimRepository = claimRepository;
        this.claimHistoryRepository = claimHistoryRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ClaimResponse submit(UUID claimantId, ClaimRequest request) {
        String claimNumber = "CLM-" + claimRepository.nextClaimNumber();
        Claim claim = claimRepository.save(new Claim(claimNumber, claimantId, request.toDetails()));
        recordHistory(claim, ClaimActionEnum.SUBMITTED, claimantId);
        return ClaimResponse.from(claim);
    }

    /** Newest first. */
    @Transactional(readOnly = true)
    public List<ClaimResponse> getOwnClaims(UUID claimantId) {
        return claimRepository.findByClaimantIdOrderBySubmittedAtDesc(claimantId).stream()
                .map(ClaimResponse::from)
                .toList();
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

    /** Oldest first, so nobody waits longer than those who came after them. */
    @Transactional(readOnly = true)
    public Page<Claim> findWaitingForPickup(int page) {
        return claimRepository.findByStatusOrderBySubmittedAt(
                ClaimStatusEnum.SUBMITTED, PageRequest.of(page, QUEUE_PAGE_SIZE));
    }

    @Transactional
    public Claim pickUp(UUID claimId, UUID officerId) {
        Claim claim = perform(claimId, Claim::pickUp, ClaimActionEnum.PICKED_UP, officerId);
        // Checks the version now, so the second of two officers gets a clear error before anything else is saved.
        claimRepository.flush();
        return claim;
    }

    /** For staff. The caller decides who may see the claim. */
    @Transactional(readOnly = true)
    public Claim getClaim(UUID claimId) {
        return findClaim(claimId);
    }

    @Transactional
    public Claim drop(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::drop, ClaimActionEnum.RETURNED_TO_QUEUE, officerId);
    }

    @Transactional
    public Claim assess(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::assess, ClaimActionEnum.ASSESSED, officerId);
    }

    @Transactional
    public Claim requestInformation(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::requestInformation, ClaimActionEnum.INFO_REQUESTED, officerId);
    }

    @Transactional
    public Claim provideInformation(UUID claimantId, UUID claimId) {
        return performOnOwnClaim(claimantId, claimId, Claim::provideInformation, ClaimActionEnum.INFO_PROVIDED);
    }

    @Transactional
    public Claim acceptOutcome(UUID claimantId, UUID claimId) {
        return performOnOwnClaim(claimantId, claimId, Claim::acceptOutcome, ClaimActionEnum.OUTCOME_ACCEPTED);
    }

    @Transactional
    public Claim declineOutcome(UUID claimantId, UUID claimId) {
        return performOnOwnClaim(claimantId, claimId, Claim::declineOutcome, ClaimActionEnum.OUTCOME_DECLINED);
    }

    @Transactional
    public Claim approve(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::approve, ClaimActionEnum.APPROVED, officerId);
    }

    @Transactional
    public Claim requestApproval(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::requestApproval, ClaimActionEnum.SENT_FOR_APPROVAL, officerId);
    }

    @Transactional
    public Claim approveAsManager(UUID claimId, UUID managerId) {
        return perform(claimId, Claim::approveAsManager, ClaimActionEnum.APPROVED, managerId);
    }

    @Transactional
    public Claim sendBack(UUID claimId, UUID managerId) {
        return perform(claimId, Claim::sendBack, ClaimActionEnum.SENT_BACK, managerId);
    }

    @Transactional
    public Claim reject(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::reject, ClaimActionEnum.REJECTED, officerId);
    }

    @Transactional
    public Claim settle(UUID claimId, UUID officerId) {
        return perform(claimId, Claim::settle, ClaimActionEnum.SETTLED, officerId);
    }

    private Claim performOnOwnClaim(
            UUID claimantId, UUID claimId, Consumer<Claim> change, ClaimActionEnum action) {
        Claim claim = findOwnClaim(claimantId, claimId);
        change.accept(claim);
        recordHistory(claim, action, claimantId);
        return claim;
    }

    private Claim perform(UUID claimId, Consumer<Claim> change, ClaimActionEnum action, UUID performedBy) {
        Claim claim = findClaim(claimId);
        change.accept(claim);
        recordHistory(claim, action, performedBy);
        return claim;
    }

    /** Runs in the caller's transaction, so a change is never saved without its history. */
    private void recordHistory(Claim claim, ClaimActionEnum action, UUID performedBy) {
        claimHistoryRepository.save(new ClaimHistory(claim.getId(), action, performedBy));
        // Reaches Kafka only after the transaction commits. See ClaimEventPublisher.
        eventPublisher.publishEvent(ClaimEvent.of(claim, action));
    }

    private Claim findClaim(UUID claimId) {
        return claimRepository.findById(claimId).orElseThrow(() -> new ClaimNotFoundException(claimId));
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
