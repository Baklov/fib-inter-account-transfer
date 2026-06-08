package bg.fibank.transfers.audit;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferAttemptResponse(
        UUID id,
        String sourceIban,
        String destinationIban,
        BigDecimal amount,
        TransferAttemptStatus status,
        String failureReason,
        String correlationId,
        LocalDateTime createdAt
) {
    public static TransferAttemptResponse from(TransferAttempt attempt) {
        return new TransferAttemptResponse(
                attempt.getId(),
                attempt.getSourceIban(),
                attempt.getDestinationIban(),
                attempt.getAmount(),
                attempt.getStatus(),
                attempt.getFailureReason(),
                attempt.getCorrelationId(),
                attempt.getCreatedAt()
        );
    }
}
