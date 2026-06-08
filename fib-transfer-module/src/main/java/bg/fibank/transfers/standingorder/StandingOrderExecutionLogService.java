package bg.fibank.transfers.standingorder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class StandingOrderExecutionLogService {

    private final StandingOrderRepository repo;

    public StandingOrderExecutionLogService(StandingOrderRepository repo) {
        this.repo = repo;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markSuccess(UUID orderId) {
        StandingOrder order = repo.findById(orderId).orElseThrow();
        order.mark("SUCCESS", null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(UUID orderId, String error) {
        StandingOrder order = repo.findById(orderId).orElseThrow();
        order.mark("FAILED", error);
    }
}