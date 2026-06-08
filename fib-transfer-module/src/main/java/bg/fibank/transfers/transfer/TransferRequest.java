package bg.fibank.transfers.transfer;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(@NotBlank String sourceIban, @NotBlank String destinationIban,
                              @NotNull @DecimalMin(value = "0.01") BigDecimal amount) {
}
