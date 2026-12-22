package com.example.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.claims.common.MarketEnum;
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
        REQUEST_INFORMATION(Claim::requestInformation, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.INFO_REQUESTED),
        PROVIDE_INFORMATION(Claim::provideInformation, ClaimStatusEnum.INFO_REQUESTED, ClaimStatusEnum.UNDER_REVIEW),
        APPROVE(Claim::approve, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.APPROVED),
        REJECT(Claim::reject, ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.REJECTED),
        SETTLE(Claim::settle, ClaimStatusEnum.APPROVED, ClaimStatusEnum.SETTLED);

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
    void newClaimIsSubmittedInTheCurrencyOfItsMarket() {
        Claim claim = newClaim();

        assertThat(claim.getStatus()).isEqualTo(ClaimStatusEnum.SUBMITTED);
        assertThat(claim.getCurrency()).isEqualTo("SGD");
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
            case APPROVED -> claim.approve();
            case REJECTED -> claim.reject();
            case SETTLED -> {
                claim.approve();
                claim.settle();
            }
            default -> { }
        }
        return claim;
    }

    private static Claim newClaim() {
        var details = new ClaimDetails(
                ClaimTypeEnum.MOTOR,
                "POL-123",
                MarketEnum.SG,
                new BigDecimal("2500.00"),
                LocalDate.of(2026, 1, 15),
                "Orchard Road",
                "Rear-ended at a traffic light",
                "SGX1234A",
                null);
        return new Claim("CLM-1001", UUID.randomUUID(), details);
    }
}
