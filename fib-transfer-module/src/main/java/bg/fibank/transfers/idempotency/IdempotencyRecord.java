package bg.fibank.transfers.idempotency;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "idempotency_records")
public class IdempotencyRecord {
    @Id
    @Column(name = "idempotency_key", length = 36)
    private String idempotencyKey;

    @Lob
    @Column(name = "response_body")
    private String responseBody;

    @Column(name = "status_code")
    private Integer statusCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IdempotencyStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    protected IdempotencyRecord() {
    }

    public IdempotencyRecord(String key, String body, int statusCode, LocalDateTime expiresAt) {
        this.idempotencyKey = key;
        this.responseBody = body;
        this.statusCode = statusCode;
        this.status = IdempotencyStatus.COMPLETED;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
    }

    public static IdempotencyRecord processing(String key, LocalDateTime expiresAt) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.idempotencyKey = key;
        record.status = IdempotencyStatus.PROCESSING;
        record.createdAt = LocalDateTime.now();
        record.expiresAt = expiresAt;
        return record;
    }

    public void complete(String responseBody, int statusCode) {
        this.responseBody = responseBody;
        this.statusCode = statusCode;
        this.status = IdempotencyStatus.COMPLETED;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public IdempotencyStatus getStatus() {
        return status;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public boolean isCompleted() {
        return status == IdempotencyStatus.COMPLETED;
    }
}
