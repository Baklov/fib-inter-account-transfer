package bg.fibank.transfers.idempotency;

import bg.fibank.transfers.common.BusinessException;
import bg.fibank.transfers.config.FibProperties;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class IdempotencyService {
    private final IdempotencyRepository repo;
    private final FibProperties props;

    public IdempotencyService(IdempotencyRepository repo, FibProperties props) {
        this.repo = repo;
        this.props = props;
    }

    public Optional<IdempotencyRecord> findActive(String key) {
        return repo.findByIdempotencyKeyAndExpiresAtAfter(key, LocalDateTime.now());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean reserve(String key) {
        LocalDateTime now = LocalDateTime.now();
        try {
            repo.deleteByExpiresAtBefore(now);
            repo.flush();
            repo.saveAndFlush(IdempotencyRecord.processing(
                    key,
                    now.plusHours(props.transfers().idempotencyTtlHours())
            ));
            return true;
        } catch (DataIntegrityViolationException e) {
            return false;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(String key, String body, int statusCode) {
        IdempotencyRecord record = repo.findById(key)
                .orElseThrow(() -> new BusinessException("Idempotency record not found", HttpStatus.INTERNAL_SERVER_ERROR));
        record.complete(body, statusCode);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete(String key) {
        repo.deleteById(key);
    }

    public IdempotencyRecord waitForCompleted(String key) {
        long deadline = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < deadline) {
            Optional<IdempotencyRecord> existing = findActive(key);
            if (existing.isPresent() && existing.get().isCompleted()) {
                return existing.get();
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        throw new BusinessException("Request with this X-Idempotency-Key is still processing", HttpStatus.CONFLICT);
    }
}
