package bg.fibank.transfers.transfer;

import bg.fibank.transfers.account.*;
import bg.fibank.transfers.audit.TransferAttemptAuditService;
import bg.fibank.transfers.common.*;
import bg.fibank.transfers.config.FibProperties;
import bg.fibank.transfers.ledger.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
public class TransferService {
    private static final Logger log = LogManager.getLogger(TransferService.class);

    private final AccountRepository accounts;
    private final TransferRepository transfers;
    private final LedgerRepository ledger;
    private final TransferAttemptAuditService attemptAudit;
    private final FxService fx;
    private final FibProperties props;

    public TransferService(
            AccountRepository accounts,
            TransferRepository transfers,
            LedgerRepository ledger,
            TransferAttemptAuditService attemptAudit,
            FxService fx,
            FibProperties props
    ) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.ledger = ledger;
        this.attemptAudit = attemptAudit;
        this.fx = fx;
        this.props = props;
    }

    @Transactional
    public TransferResponse execute(TransferRequest req, String correlationId) {
        log.info("transfer attempt correlationId={} source={} destination={} amount={}",
                correlationId, req.sourceIban(), req.destinationIban(), req.amount());
        try {
            TransferResponse response = doExecute(req, correlationId);
            attemptAudit.recordSuccess(req, correlationId);
            log.info("transfer success correlationId={} transferId={}", correlationId, response.id());
            return response;
        } catch (RuntimeException e) {
            try {
                attemptAudit.recordFailure(req, correlationId, e);
            } catch (RuntimeException auditError) {
                log.error("failed to persist transfer attempt audit correlationId={}", correlationId, auditError);
            }
            log.warn("transfer failed correlationId={} reason={}", correlationId, e.getMessage());
            throw e;
        }
    }

    private TransferResponse doExecute(TransferRequest req, String correlationId) {
        if (req.sourceIban().equals(req.destinationIban()))
            throw new BusinessException("Source and destination accounts must be different");
        if (req.amount().compareTo(BigDecimal.ZERO) <= 0)
            throw new BusinessException("Transfer amount must be greater than zero");
        if (req.amount().compareTo(props.transfers().dailyLimit()) > 0)
            throw new BusinessException("Transfer amount exceeds daily transfer limit");

        Account src = accounts.findByIbanForUpdate(req.sourceIban())
                .orElseThrow(() -> new BusinessException("Source account not found", HttpStatus.NOT_FOUND));
        Account dst = accounts.findByIbanForUpdate(req.destinationIban())
                .orElseThrow(() -> new BusinessException("Destination account not found", HttpStatus.NOT_FOUND));

        LocalDate today = LocalDate.now();
        BigDecimal used = transfers.outgoingTotal(
                src.getIban(),
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );

        if (used.add(req.amount()).compareTo(props.transfers().dailyLimit()) > 0)
            throw new BusinessException("Daily transfer limit exceeded");
        if (src.getBalance().compareTo(req.amount()) < 0)
            throw new BusinessException("Insufficient funds in source account");

        BigDecimal dstAmount = fx.convert(req.amount(), src.getCurrency(), dst.getCurrency());
        BigDecimal rate = fx.rate(src.getCurrency(), dst.getCurrency());
        UUID id = UUID.randomUUID();

        src.debit(req.amount());
        dst.credit(dstAmount);

        Transfer transfer = transfers.save(new Transfer(
                id,
                src.getIban(),
                dst.getIban(),
                src.getCurrency(),
                dst.getCurrency(),
                req.amount(),
                dstAmount,
                rate,
                correlationId
        ));

        ledger.save(new LedgerEntry(id, src.getIban(), LedgerEntryType.DEBIT, req.amount(), src.getCurrency()));
        ledger.save(new LedgerEntry(id, dst.getIban(), LedgerEntryType.CREDIT, dstAmount, dst.getCurrency()));

        return TransferResponse.from(transfer);
    }

    public TransferResponse get(UUID id) {
        return transfers.findById(id)
                .map(TransferResponse::from)
                .orElseThrow(() -> new BusinessException("Transfer not found", HttpStatus.NOT_FOUND));
    }
}
