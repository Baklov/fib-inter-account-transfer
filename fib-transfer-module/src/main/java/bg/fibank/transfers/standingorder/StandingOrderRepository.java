package bg.fibank.transfers.standingorder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface StandingOrderRepository extends JpaRepository<StandingOrder, UUID> {
    List<StandingOrder> findByActiveTrue();
}
