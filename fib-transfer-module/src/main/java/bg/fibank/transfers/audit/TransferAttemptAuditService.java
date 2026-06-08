package bg.fibank.transfers.audit;

import bg.fibank.transfers.transfer.TransferRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferAttemptAuditService {

    private final TransferAttemptRepository repository;

    public TransferAttemptAuditService(TransferAttemptRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSuccess(TransferRequest request, String correlationId) {
        repository.save(new TransferAttempt(
                request.sourceIban(),
                request.destinationIban(),
                request.amount(),
                TransferAttemptStatus.SUCCESS,
                null,
                correlationId
        ));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(TransferRequest request, String correlationId, Throwable error) {
        repository.save(new TransferAttempt(
                request.sourceIban(),
                request.destinationIban(),
                request.amount(),
                TransferAttemptStatus.FAILED,
                shorten(error.getMessage()),
                correlationId
        ));
    }

    private String shorten(String message) {
        if (message == null) {
            return null;
        }
        return message.length() <= 500 ? message : message.substring(0, 500);
    }
}
