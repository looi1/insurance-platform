package com.example.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class ClaimTest {

    /** Every action, with the only status it is allowed in and the status it leads to. */
    private enum Action {
        PICK_UP(Claim::pickUp, ClaimStatusEnum.SUBMITTED, ClaimStatusEnum.UNDER_REVIEW),
        DROP(Claim::drop, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.SUBMITTED),
        REQUEST_INFORMATION(Claim::requestInformation, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.INFO_REQUESTED),
        PROVIDE_INFORMATION(Claim::provideInformation, ClaimStatusEnum.INFO_REQUESTED, ClaimStatusEnum.UNDER_REVIEW),
        APPROVE(Claim::approve, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.APPROVED),
        REQUEST_APPROVAL(Claim::requestApproval, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.PENDING_APPROVAL),
        APPROVE_AS_MANAGER(Claim::approveAsManager, ClaimStatusEnum.PENDING_APPROVAL, ClaimStatusEnum.APPROVED),
        SEND_BACK(Claim::sendBack, ClaimStatusEnum.PENDING_APPROVAL, ClaimStatusEnum.UNDER_REVIEW),
        REJECT(Claim::reject, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.REJECTED),
        ACCEPT_OUTCOME(Claim::acceptOutcome, ClaimStatusEnum.APPROVED, ClaimStatusEnum.ACCEPTED),
        DECLINE_OUTCOME(Claim::declineOutcome, ClaimStatusEnum.APPROVED, ClaimStatusEnum.UNDER_REVIEW),
        SETTLE(Claim::settle, ClaimStatusEnum.ACCEPTED, ClaimStatusEnum.SETTLED);

        private final Consumer<Claim> perform;
        private final ClaimStatusEnum allowedIn;
        private final ClaimStatusEnum leadsTo;

        Action(Consumer<Claim> perform, ClaimStatusEnum allowedIn, ClaimStatusEnum leadsTo) {
            this.perform = perform;
            this.allowedIn = allowedIn;
            this.leadsTo = leadsTo;
        }
    }

    @Test
    void newClaimIsSubmitted() {
        Claim claim = newClaim();

        assertThat(claim.getStatus()).isEqualTo(ClaimStatusEnum.SUBMITTED);
        assertThat(claim.getSubmittedAt()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource
    void allowedActionChangesTheStatus(Action action) {
        Claim claim = claimWithStatus(action.allowedIn);

        action.perform.accept(claim);

        assertThat(claim.getStatus()).isEqualTo(action.leadsTo);
    }

    @ParameterizedTest(name = "{0} is rejected in {1}")
    @MethodSource("actionsInTheWrongStatus")
    void actionInTheWrongStatusIsRejected(Action action, ClaimStatusEnum status) {
        Claim claim = claimWithStatus(status);

        assertThatThrownBy(() -> action.perform.accept(claim))
                .isInstanceOf(InvalidClaimStatusException.class)
                .hasMessageContaining("CLM-1001")
                .hasMessageContaining(status.name());
        assertThat(claim.getStatus()).isEqualTo(status);
    }

    @Test
    void submittedClaimCanBeEdited() {
        Claim claim = newClaim();

        claim.edit(detailsWithAmount("3000.00"));

        assertThat(claim.getEstimatedAmount()).isEqualByComparingTo("3000.00");
    }

    @ParameterizedTest
    @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "SUBMITTED")
    void claimCannotBeEditedAfterPickup(ClaimStatusEnum status) {
        Claim claim = claimWithStatus(status);

        assertThatThrownBy(() -> claim.edit(detailsWithAmount("3000.00")))
                .isInstanceOf(InvalidClaimStatusException.class);
        assertThat(claim.getEstimatedAmount()).isEqualByComparingTo("2500.00");
    }

    @Test
    void claimCannotBeEditedAfterItReturnsToTheQueue() {
        Claim claim = newClaim();
        claim.pickUp();
        claim.drop();

        assertThat(claim.getStatus()).isEqualTo(ClaimStatusEnum.SUBMITTED);
        assertThat(claim.isEditable()).isFalse();
        assertThatThrownBy(() -> claim.edit(detailsWithAmount("3000.00")))
                .isInstanceOf(InvalidClaimStatusException.class)
                .hasMessageContaining("review has started");
    }

    private static Stream<Arguments> actionsInTheWrongStatus() {
        return Arrays.stream(Action.values())
                .flatMap(action -> Arrays.stream(ClaimStatusEnum.values())
                        .filter(status -> status != action.allowedIn)
                        .map(status -> Arguments.of(action, status)));
    }

    /** Reaches the status through real actions, as a claim would. */
    private static Claim claimWithStatus(ClaimStatusEnum status) {
        Claim claim = newClaim();
        if (status == ClaimStatusEnum.SUBMITTED) {
            return claim;
        }
        claim.pickUp();
        switch (status) {
            case INFO_REQUESTED -> claim.requestInformation();
            case PENDING_APPROVAL -> claim.requestApproval();
            case APPROVED -> claim.approve();
            case REJECTED -> claim.reject();
            case ACCEPTED -> {
                claim.approve();
                claim.acceptOutcome();
            }
            case SETTLED -> {
                claim.approve();
                claim.acceptOutcome();
                claim.settle();
            }
            default -> { }
        }
        return claim;
    }

    private static Claim newClaim() {
        return new Claim("CLM-1001", UUID.randomUUID(), detailsWithAmount("2500.00"));
    }

    private static ClaimDetails detailsWithAmount(String amount) {
        return new ClaimDetails(
                ClaimTypeEnum.MOTOR,
                "POL-123",
                new BigDecimal(amount),
                LocalDate.of(2026, 1, 15),
                "Orchard Road",
                "Rear-ended at a traffic light",
                "SGX1234A",
                null,
                null);
    }
}
