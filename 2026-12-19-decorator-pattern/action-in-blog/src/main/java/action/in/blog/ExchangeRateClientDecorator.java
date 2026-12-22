package action.in.blog;

import java.math.BigDecimal;

public abstract class ExchangeRateClientDecorator implements ExchangeRateClient {

    private final ExchangeRateClient delegate;

    protected ExchangeRateClientDecorator(ExchangeRateClient delegate) {
        this.delegate = delegate;
    }

    @Override
    public BigDecimal getRate(String currency) {
        return delegate.getRate(currency);
    }
}
