package bg.fibank.transfers.transfer;

import bg.fibank.transfers.config.FibProperties;
import bg.fibank.transfers.idempotency.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TransferControllerTest {

    @Test
    void duplicateIdempotencyKeyReturnsStoredResponseWithoutExecutingTransferAgain() throws Exception {
        TransferService service = mock(TransferService.class);
        IdempotencyRepository repo = mock(IdempotencyRepository.class);

        FibProperties props = new FibProperties(
                new FibProperties.Security("k"),
                new FibProperties.Fx(new FibProperties.Fx.Rate(new BigDecimal("0.86"))),
                new FibProperties.Transfers(new BigDecimal("20000.00"), 24)
        );

        IdempotencyService idempotency = spy(new IdempotencyService(repo, props));
        ObjectMapper mapper = new ObjectMapper();

        TransferController controller = new TransferController(service, idempotency, mapper);

        String key = UUID.randomUUID().toString();

        IdempotencyRecord record = new IdempotencyRecord(
                key,
                "{\"id\":\"123\"}",
                201,
                LocalDateTime.now().plusHours(24)
        );

        when(repo.findByIdempotencyKeyAndExpiresAtAfter(
                eq(key),
                any(LocalDateTime.class)
        )).thenReturn(Optional.of(record));

        TransferRequest request = new TransferRequest("A", "B", new BigDecimal("100"));

        ResponseEntity<String> response = controller.create(key, null, request);

        verify(service, never()).execute(any(), any());

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).contains("123");
    }
}
