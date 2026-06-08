package bg.fibank.transfers.idempotency;

import org.springframework.data.jpa.repository.*;

import java.time.LocalDateTime;
import java.util.*;

public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, String> {
    Optional<IdempotencyRecord> findByIdempotencyKeyAndExpiresAtAfter(String key, LocalDateTime now);

    void deleteByExpiresAtBefore(LocalDateTime now);
}
