package bg.fibank.transfers.standingorder;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "standing_orders")
public class StandingOrder {
    @Id
    private UUID id;
    private String sourceIban;
    private String destinationIban;
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;
    private String cronExpression;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime lastAttemptAt;
    private String lastStatus;
    private String lastError;

    protected StandingOrder() {
    }

    public StandingOrder(String sourceIban, String destinationIban, BigDecimal amount, String cronExpression) {
        this.id = UUID.randomUUID();
        this.sourceIban = sourceIban;
        this.destinationIban = destinationIban;
        this.amount = amount;
        this.cronExpression = cronExpression;
        this.active = true;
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

    public String getCronExpression() {
        return cronExpression;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }

    public String getLastStatus() {
        return lastStatus;
    }

    public String getLastError() {
        return lastError;
    }

    public void cancel() {
        active = false;
        cancelledAt = LocalDateTime.now();
    }

    public void mark(String status, String error) {
        lastAttemptAt = LocalDateTime.now();
        lastStatus = status;
        lastError = error;
    }
}
