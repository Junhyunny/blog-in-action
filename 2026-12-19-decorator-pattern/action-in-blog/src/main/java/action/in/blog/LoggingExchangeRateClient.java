package action.in.blog;

import java.math.BigDecimal;

public class LoggingExchangeRateClient extends ExchangeRateClientDecorator {

    public LoggingExchangeRateClient(ExchangeRateClient delegate) {
        super(delegate);
    }

    @Override
    public BigDecimal getRate(String currency) {
        System.out.println("request: " + currency);
        try {
            BigDecimal rate = super.getRate(currency);
            System.out.println("response: " + rate);
            return rate;
        } catch (RuntimeException e) {
            System.out.println("error: " + e.getMessage());
            throw e;
        }
    }
}
