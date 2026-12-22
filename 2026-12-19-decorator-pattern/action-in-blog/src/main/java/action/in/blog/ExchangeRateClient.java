package action.in.blog;

import java.math.BigDecimal;

public interface ExchangeRateClient {

    BigDecimal getRate(String currency);
}
