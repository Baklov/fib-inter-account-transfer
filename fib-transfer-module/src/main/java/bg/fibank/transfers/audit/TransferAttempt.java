package bg.fibank.transfers.audit;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transfer_attempts")
public class TransferAttempt {

    @Id
    private UUID id;

    @Column(name = "source_iban", length = 34)
    private String sourceIban;

    @Column(name = "destination_iban", length = 34)
    private String destinationIban;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferAttemptStatus status;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "correlation_id", length = 255)
    private String correlationId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected TransferAttempt() {
    }

    public TransferAttempt(
            String sourceIban,
            String destinationIban,
            BigDecimal amount,
            TransferAttemptStatus status,
            String failureReason,
            String correlationId
    ) {
        this.id = UUID.randomUUID();
        this.sourceIban = sourceIban;
        this.destinationIban = destinationIban;
        this.amount = amount;
        this.status = status;
        this.failureReason = failureReason;
        this.correlationId = correlationId;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getSourceIban() {
        return sourceIban;
    }

    public String getDestinationIban() {
        return destinationIban;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransferAttemptStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
