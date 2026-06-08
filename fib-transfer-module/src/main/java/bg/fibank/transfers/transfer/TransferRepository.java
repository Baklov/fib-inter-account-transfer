package bg.fibank.transfers.transfer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    @Query("""
            select coalesce(sum(t.sourceAmount), 0)
            from Transfer t
            where t.sourceIban = :iban
              and t.createdAt >= :from
              and t.createdAt < :to
            """)
    BigDecimal outgoingTotal(
            @Param("iban") String iban,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}