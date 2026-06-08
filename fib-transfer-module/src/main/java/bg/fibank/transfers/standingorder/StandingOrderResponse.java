package bg.fibank.transfers.standingorder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record StandingOrderResponse(UUID id, String sourceIban, String destinationIban, BigDecimal amount,
                                    String cronExpression, boolean active, LocalDateTime createdAt,
                                    LocalDateTime cancelledAt, LocalDateTime lastAttemptAt, String lastStatus,
                                    String lastError) {
    static StandingOrderResponse from(StandingOrder o) {
        return new StandingOrderResponse(o.getId(), o.getSourceIban(), o.getDestinationIban(), o.getAmount(), o.getCronExpression(), o.isActive(), o.getCreatedAt(), o.getCancelledAt(), o.getLastAttemptAt(), o.getLastStatus(), o.getLastError());
    }
}
