package com.example.claims.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** An amount above the threshold needs a manager's approval. An amount equal to it does not. */
@Validated
@ConfigurationProperties("app.approval")
public record ApprovalProperties(@NotNull @PositiveOrZero BigDecimal managerThreshold) {

    public boolean needsManager(BigDecimal amount) {
        return amount.compareTo(managerThreshold) > 0;
    }
}
