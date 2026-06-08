package bg.fibank.transfers.standingorder;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record StandingOrderRequest(@NotBlank String sourceIban, @NotBlank String destinationIban,
                                   @NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String cronExpression) {
}
