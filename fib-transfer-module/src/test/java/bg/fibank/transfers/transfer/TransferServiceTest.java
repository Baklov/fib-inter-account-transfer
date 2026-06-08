package bg.fibank.transfers.transfer;

import bg.fibank.transfers.account.*;
import bg.fibank.transfers.audit.TransferAttemptAuditService;
import bg.fibank.transfers.common.CurrencyCode;
import bg.fibank.transfers.config.FibProperties;
import bg.fibank.transfers.ledger.LedgerRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransferServiceTest {
    TransferAttemptAuditService attemptAudit = mock(TransferAttemptAuditService.class);
    AccountRepository accounts = mock(AccountRepository.class);
    TransferRepository transfers = mock(TransferRepository.class);
    LedgerRepository ledger = mock(LedgerRepository.class);
    FibProperties props = new FibProperties(new FibProperties.Security("k"), new FibProperties.Fx(new FibProperties.Fx.Rate(new BigDecimal("0.86"))), new FibProperties.Transfers(new BigDecimal("20000.00"), 24));
    TransferService service;

    @BeforeEach
    void setup() {
        service = new TransferService(accounts, transfers, ledger,
                attemptAudit,new FxService(props), props);

        when(transfers.save(any(Transfer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(transfers.outgoingTotal(
                any(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(BigDecimal.ZERO);
    }

    @Test
    void successfulSameCurrencyTransfer() {
        mockAccounts(CurrencyCode.USD, CurrencyCode.USD, new BigDecimal("1000"));
        TransferResponse r = service.execute(
                new TransferRequest("A", "B", new BigDecimal("100")),
                "c");
        assertThat(r.destinationAmount()).isEqualByComparingTo("100.00");
        verify(ledger, times(2)).save(any());
    }

    @Test
    void successfulCrossCurrencyTransfer() {
        mockAccounts(CurrencyCode.USD, CurrencyCode.EUR, new BigDecimal("1000"));
        TransferResponse r = service.execute(new TransferRequest("A", "B", new BigDecimal("100")), "c");
        assertThat(r.destinationAmount()).isEqualByComparingTo("86.00");
        assertThat(r.fxRate()).isEqualByComparingTo("0.86000000");
    }

    @Test
    void insufficientFunds() {
        mockAccounts(CurrencyCode.USD, CurrencyCode.USD, new BigDecimal("10"));
        assertThatThrownBy(() -> service.execute(new TransferRequest("A", "B", new BigDecimal("100")), "c")).hasMessageContaining("Insufficient funds");
    }

    @Test
    void dailyLimitExceeded() {
        mockAccounts(CurrencyCode.USD, CurrencyCode.USD, new BigDecimal("50000"));
        when(transfers.outgoingTotal(any(), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(new BigDecimal("19950"));
        assertThatThrownBy(() -> service.execute(new TransferRequest("A", "B", new BigDecimal("100")), "c")).hasMessageContaining("Daily transfer limit exceeded");
    }

    private void mockAccounts(CurrencyCode s, CurrencyCode d, BigDecimal srcBalance) {
        when(accounts.findByIbanForUpdate("A")).thenReturn(Optional.of(new Account("A", "Source", s, srcBalance)));
        when(accounts.findByIbanForUpdate("B")).thenReturn(Optional.of(new Account("B", "Dest", d, new BigDecimal("0"))));
    }
}
