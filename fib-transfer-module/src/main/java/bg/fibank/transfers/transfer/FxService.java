package bg.fibank.transfers.transfer;

import bg.fibank.transfers.common.CurrencyCode;
import bg.fibank.transfers.config.FibProperties;
import org.springframework.stereotype.Service;

import java.math.*;

@Service
public class FxService {
    private final FibProperties props;

    public FxService(FibProperties props) {
        this.props = props;
    }

    public BigDecimal rate(CurrencyCode from, CurrencyCode to) {
        if (from == to) return BigDecimal.ONE.setScale(8);
        BigDecimal usdToEur = props.fx().rate().usdToEur();
        if (from == CurrencyCode.USD && to == CurrencyCode.EUR) return usdToEur.setScale(8, RoundingMode.HALF_UP);
        if (from == CurrencyCode.EUR && to == CurrencyCode.USD)
            return BigDecimal.ONE.divide(usdToEur, 8, RoundingMode.HALF_UP);
        throw new IllegalArgumentException("Unsupported currency pair");
    }

    public BigDecimal convert(BigDecimal amount, CurrencyCode from, CurrencyCode to) {
        return amount.multiply(rate(from, to)).setScale(2, RoundingMode.HALF_UP);
    }
}
