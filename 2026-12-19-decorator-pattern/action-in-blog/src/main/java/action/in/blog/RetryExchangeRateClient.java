package action.in.blog;

import java.math.BigDecimal;

public class RetryExchangeRateClient extends ExchangeRateClientDecorator {

    private final int maxAttempts;

    public RetryExchangeRateClient(ExchangeRateClient delegate, int maxAttempts) {
        super(delegate);
        this.maxAttempts = maxAttempts;
    }

    @Override
    public BigDecimal getRate(String currency) {
        for (int attempt = 1; ; attempt++) {
            try {
                return super.getRate(currency);
            } catch (RuntimeException e) {
                if (attempt >= maxAttempts) {
                    throw e;
                }
            }
        }
    }
}
