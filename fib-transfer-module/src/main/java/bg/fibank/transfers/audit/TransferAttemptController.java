package bg.fibank.transfers.audit;

import bg.fibank.transfers.common.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/transfer-attempts")
public class TransferAttemptController {

    private final TransferAttemptRepository repo;

    public TransferAttemptController(TransferAttemptRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public PageResponse<TransferAttemptResponse> query(
            @RequestParam(required = false) String sourceIban,
            @RequestParam(required = false) String destinationIban,
            @RequestParam(required = false) TransferAttemptStatus status,
            @RequestParam(required = false) String correlationId,
            @RequestParam(required = false) LocalDateTime dateFrom,
            @RequestParam(required = false) LocalDateTime dateTo,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Specification<TransferAttempt> s = (root, query, cb) -> cb.conjunction();

        if (sourceIban != null) {
            s = s.and((root, query, cb) -> cb.equal(root.get("sourceIban"), sourceIban));
        }
        if (destinationIban != null) {
            s = s.and((root, query, cb) -> cb.equal(root.get("destinationIban"), destinationIban));
        }
        if (status != null) {
            s = s.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (correlationId != null) {
            s = s.and((root, query, cb) -> cb.equal(root.get("correlationId"), correlationId));
        }
        if (dateFrom != null) {
            s = s.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), dateFrom));
        }
        if (dateTo != null) {
            s = s.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), dateTo));
        }
        if (minAmount != null) {
            s = s.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("amount"), minAmount));
        }
        if (maxAmount != null) {
            s = s.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("amount"), maxAmount));
        }

        Page<TransferAttemptResponse> result = repo.findAll(
                s,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).map(TransferAttemptResponse::from);

        return PageResponse.from(result);
    }
}
