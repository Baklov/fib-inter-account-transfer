package bg.fibank.transfers.standingorder;

import bg.fibank.transfers.transfer.*;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.apache.logging.log4j.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class StandingOrderScheduler {

    private static final Logger log = LogManager.getLogger(StandingOrderScheduler.class);

    private final StandingOrderRepository repo;
    private final TransferService transfers;
    private final StandingOrderExecutionLogService logService;

    public StandingOrderScheduler(
            StandingOrderRepository repo,
            TransferService transfers,
            StandingOrderExecutionLogService logService
    ) {
        this.repo = repo;
        this.transfers = transfers;
        this.logService = logService;
    }

    @Scheduled(fixedDelayString = "PT30S")
    @SchedulerLock(name = "standingOrderJob", lockAtMostFor = "PT5M", lockAtLeastFor = "PT5S")
    public void run() {
        LocalDateTime now = LocalDateTime.now();

        for (StandingOrder o : repo.findByActiveTrue()) {
            try {
                CronExpression cron = CronExpression.parse(o.getCronExpression());
                LocalDateTime last = o.getLastAttemptAt() == null
                        ? o.getCreatedAt()
                        : o.getLastAttemptAt();

                LocalDateTime next = cron.next(last);

                if (next != null && !next.isAfter(now)) {
                    String correlationId = "standing-order-" + o.getId() + "-" + UUID.randomUUID();

                    transfers.execute(
                            new TransferRequest(
                                    o.getSourceIban(),
                                    o.getDestinationIban(),
                                    o.getAmount()
                            ),
                            correlationId
                    );

                    logService.markSuccess(o.getId());
                    log.info("standing order executed id={}", o.getId());
                }

            } catch (Exception e) {
                logService.markFailed(o.getId(), e.getMessage());
                log.warn("standing order failed id={} reason={}", o.getId(), e.getMessage());
            }
        }
    }
}