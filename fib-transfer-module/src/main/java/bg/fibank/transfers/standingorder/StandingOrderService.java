package bg.fibank.transfers.standingorder;

import bg.fibank.transfers.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class StandingOrderService {
    private final StandingOrderRepository repo;

    public StandingOrderService(StandingOrderRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public StandingOrderResponse create(StandingOrderRequest r) {
        if (!CronExpression.isValidExpression(r.cronExpression()))
            throw new BusinessException("Invalid cron expression", HttpStatus.BAD_REQUEST);
        return StandingOrderResponse.from(repo.save(new StandingOrder(r.sourceIban(), r.destinationIban(), r.amount(), r.cronExpression())));
    }

    public List<StandingOrderResponse> all() {
        return repo.findByActiveTrue().stream().map(StandingOrderResponse::from).toList();
    }

    public StandingOrderResponse get(UUID id) {
        return repo.findById(id).map(StandingOrderResponse::from).orElseThrow(() -> new BusinessException("Standing order not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void cancel(UUID id) {
        StandingOrder o = repo.findById(id).orElseThrow(() -> new BusinessException("Standing order not found", HttpStatus.NOT_FOUND));
        o.cancel();
    }
}
