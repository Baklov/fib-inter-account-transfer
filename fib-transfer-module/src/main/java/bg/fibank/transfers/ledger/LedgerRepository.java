package bg.fibank.transfers.ledger;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public interface LedgerRepository extends JpaRepository<LedgerEntry, UUID>, JpaSpecificationExecutor<LedgerEntry> {
}
