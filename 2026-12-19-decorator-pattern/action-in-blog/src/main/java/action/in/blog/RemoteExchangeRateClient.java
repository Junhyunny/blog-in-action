package action.in.blog;

import java.math.BigDecimal;

public class RemoteExchangeRateClient implements ExchangeRateClient {

    private int remainingFailures;

    public RemoteExchangeRateClient(int failures) {
        this.remainingFailures = failures;
    }

    @Override
    public BigDecimal getRate(String currency) {
        if (remainingFailures > 0) {
            remainingFailures--;
            throw new IllegalStateException("connection timeout");
        }
        return new BigDecimal("1400.50");
    }
}
