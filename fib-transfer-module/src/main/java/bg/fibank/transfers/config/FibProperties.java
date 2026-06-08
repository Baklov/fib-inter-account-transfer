package bg.fibank.transfers.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "fib")
public record FibProperties(Security security, Fx fx, Transfers transfers) {
    public record Security(String apiKey) {
    }

    public record Fx(Rate rate) {
        public record Rate(BigDecimal usdToEur) {
        }
    }

    public record Transfers(BigDecimal dailyLimit, int idempotencyTtlHours) {
    }
}
