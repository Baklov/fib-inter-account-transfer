package bg.fibank.transfers.ledger;

import bg.fibank.transfers.common.CurrencyCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record LedgerResponse(UUID id, UUID transferId, String accountIban, LedgerEntryType type, BigDecimal amount,
                             CurrencyCode currency, LocalDateTime createdAt) {
    static LedgerResponse from(LedgerEntry e) {
        return new LedgerResponse(e.getId(), e.getTransferId(), e.getAccountIban(), e.getType(), e.getAmount(), e.getCurrency(), e.getCreatedAt());
    }
}
