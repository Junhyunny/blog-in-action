package action.in.blog;

public class ActionInBlogApplication {

    public static void main(String[] args) {
        System.out.println("=== logging(retry(remote)) ===");
        ExchangeRateClient loggingOutside = new LoggingExchangeRateClient(
                new RetryExchangeRateClient(new RemoteExchangeRateClient(2), 3)
        );
        loggingOutside.getRate("USD");

        System.out.println("=== retry(logging(remote)) ===");
        ExchangeRateClient retryOutside = new RetryExchangeRateClient(
                new LoggingExchangeRateClient(new RemoteExchangeRateClient(2)), 3
        );
        retryOutside.getRate("USD");
    }
}
