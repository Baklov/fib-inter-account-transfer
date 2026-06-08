package bg.fibank.transfers.ledger;

import bg.fibank.transfers.common.PageResponse;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {
    private final LedgerRepository repo;

    public LedgerController(LedgerRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public PageResponse<LedgerResponse> query(@RequestParam(required = false) String accountIban, @RequestParam(required = false) LocalDateTime dateFrom, @RequestParam(required = false) LocalDateTime dateTo, @RequestParam(required = false) LedgerEntryType type, @RequestParam(required = false) BigDecimal minAmount, @RequestParam(required = false) BigDecimal maxAmount, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Specification<LedgerEntry> s =
                (root, query, cb) -> cb.conjunction();
        if (accountIban != null) s = s.and((r, q, cb) -> cb.equal(r.get("accountIban"), accountIban));
        if (dateFrom != null) s = s.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("createdAt"), dateFrom));
        if (dateTo != null) s = s.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("createdAt"), dateTo));
        if (type != null) s = s.and((r, q, cb) -> cb.equal(r.get("type"), type));
        if (minAmount != null) s = s.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("amount"), minAmount));
        if (maxAmount != null) s = s.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("amount"), maxAmount));
        Page<LedgerResponse> result = repo.findAll(
                s,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).map(LedgerResponse::from);

        return PageResponse.from(result);
    }
}
