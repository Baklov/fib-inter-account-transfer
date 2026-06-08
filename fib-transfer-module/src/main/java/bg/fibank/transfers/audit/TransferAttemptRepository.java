package bg.fibank.transfers.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface TransferAttemptRepository extends JpaRepository<TransferAttempt, UUID>, JpaSpecificationExecutor<TransferAttempt> {
}
