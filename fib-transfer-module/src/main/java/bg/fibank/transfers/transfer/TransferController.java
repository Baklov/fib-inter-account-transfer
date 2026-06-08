package bg.fibank.transfers.transfer;

import bg.fibank.transfers.common.BusinessException;
import bg.fibank.transfers.idempotency.IdempotencyRecord;
import bg.fibank.transfers.idempotency.IdempotencyService;
import tools.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransferService service;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper mapper;

    public TransferController(
            TransferService service,
            IdempotencyService idempotencyService,
            ObjectMapper mapper
    ) {
        this.service = service;
        this.idempotencyService = idempotencyService;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<String> create(
            @RequestHeader("X-Idempotency-Key") String key,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @Valid @RequestBody TransferRequest request
    ) throws Exception {

        validateUuid(key);

        Optional<IdempotencyRecord> existing = idempotencyService.findActive(key);

        if (existing.isPresent()) {
            IdempotencyRecord record = existing.get();

            if (record.isCompleted()) {
                return toResponse(record);
            }

            IdempotencyRecord completed = idempotencyService.waitForCompleted(key);
            return toResponse(completed);
        }

        boolean reserved = idempotencyService.reserve(key);

        if (!reserved) {
            IdempotencyRecord completed = idempotencyService.waitForCompleted(key);
            return toResponse(completed);
        }

        String cid = correlationId == null || correlationId.isBlank()
                ? UUID.randomUUID().toString()
                : correlationId;

        try {
            TransferResponse response = service.execute(request, cid);
            String body = mapper.writeValueAsString(response);

            idempotencyService.complete(key, body, HttpStatus.CREATED.value());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (Exception e) {
            idempotencyService.delete(key);
            throw e;
        }
    }

    @GetMapping("/{id}")
    public TransferResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    private ResponseEntity<String> toResponse(IdempotencyRecord record) {
        return ResponseEntity
                .status(record.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(record.getResponseBody());
    }

    private void validateUuid(String key) {
        try {
            UUID.fromString(key);
        } catch (Exception e) {
            throw new BusinessException(
                    "X-Idempotency-Key must be a valid UUID",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}