package bg.fibank.transfers.ledger;

import bg.fibank.transfers.common.CurrencyCode;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "ledger_entries")
public class LedgerEntry {
    @Id
    private UUID id;
    @Column(name = "transfer_id", nullable = false)
    private UUID transferId;
    @Column(name = "account_iban", nullable = false)
    private String accountIban;
    @Enumerated(EnumType.STRING)
    private LedgerEntryType type;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    private CurrencyCode currency;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected LedgerEntry() {
    }

    public LedgerEntry(UUID transferId, String accountIban, LedgerEntryType type, BigDecimal amount, CurrencyCode currency) {
        this.id = UUID.randomUUID();
        this.transferId = transferId;
        this.accountIban = accountIban;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public String getAccountIban() {
        return accountIban;
    }

    public LedgerEntryType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public CurrencyCode getCurrency() {
        return currency;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
