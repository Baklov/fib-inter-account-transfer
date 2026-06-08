package bg.fibank.transfers.transfer;

import bg.fibank.transfers.common.CurrencyCode;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    private UUID id;
    @Column(name = "source_iban")
    private String sourceIban;
    @Column(name = "destination_iban")
    private String destinationIban;
    @Enumerated(EnumType.STRING)
    private CurrencyCode sourceCurrency;
    @Enumerated(EnumType.STRING)
    private CurrencyCode destinationCurrency;
    @Column(precision = 19, scale = 2)
    private BigDecimal sourceAmount;
    @Column(precision = 19, scale = 2)
    private BigDecimal destinationAmount;
    @Column(precision = 19, scale = 8)
    private BigDecimal fxRate;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private LocalDateTime createdAt;
    private String correlationId;

    protected Transfer() {
    }

    public Transfer(UUID id, String sourceIban, String destinationIban, CurrencyCode sourceCurrency, CurrencyCode destinationCurrency, BigDecimal sourceAmount, BigDecimal destinationAmount, BigDecimal fxRate, String correlationId) {
        this.id = id;
        this.sourceIban = sourceIban;
        this.destinationIban = destinationIban;
        this.sourceCurrency = sourceCurrency;
        this.destinationCurrency = destinationCurrency;
        this.sourceAmount = sourceAmount;
        this.destinationAmount = destinationAmount;
        this.fxRate = fxRate;
        this.status = TransferStatus.SUCCESS;
        this.createdAt = LocalDateTime.now();
        this.correlationId = correlationId;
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

    public CurrencyCode getSourceCurrency() {
        return sourceCurrency;
    }

    public CurrencyCode getDestinationCurrency() {
        return destinationCurrency;
    }

    public BigDecimal getSourceAmount() {
        return sourceAmount;
    }

    public BigDecimal getDestinationAmount() {
        return destinationAmount;
    }

    public BigDecimal getFxRate() {
        return fxRate;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCorrelationId() {
        return correlationId;
    }
}
