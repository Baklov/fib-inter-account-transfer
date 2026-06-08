package bg.fibank.transfers.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransferFlowIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Test
    void fullTransferFlow() throws Exception {
        String body = "{\"sourceIban\":\"BG01FINV001\",\"destinationIban\":\"BG01FINV003\",\"amount\":\"100.00\"}";
        mvc.perform(post("/api/v1/transfers").header("X-FIB-AUTH", "change-me-dev-key").header("X-Idempotency-Key", UUID.randomUUID().toString()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.sourceAmount").value(100.00));
        mvc.perform(get("/api/v1/ledger").header("X-FIB-AUTH", "change-me-dev-key").param("accountIban", "BG01FINV001")).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].type").value("DEBIT"));
    }
}
