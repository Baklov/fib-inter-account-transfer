package bg.fibank.transfers.transfer;

import bg.fibank.transfers.common.CurrencyCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransferResponse(UUID id, String sourceIban, String destinationIban, CurrencyCode sourceCurrency,
                               CurrencyCode destinationCurrency, BigDecimal sourceAmount, BigDecimal destinationAmount,
                               BigDecimal fxRate, TransferStatus status, LocalDateTime createdAt,
                               String correlationId) {
    public static TransferResponse from(Transfer t) {
        return new TransferResponse(t.getId(), t.getSourceIban(), t.getDestinationIban(), t.getSourceCurrency(), t.getDestinationCurrency(), t.getSourceAmount(), t.getDestinationAmount(), t.getFxRate(), t.getStatus(), t.getCreatedAt(), t.getCorrelationId());
    }
}
