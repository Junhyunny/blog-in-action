package action.in.blog;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExchangeRateClientTests {

    private static final BigDecimal RATE = new BigDecimal("1400.50");

    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private List<String> logs() {
        return output.toString().lines().toList();
    }

    @Test
    void given_logging_wraps_retry_when_remote_fails_twice_then_log_once() {
        ExchangeRateClient sut = new LoggingExchangeRateClient(
                new RetryExchangeRateClient(new RemoteExchangeRateClient(2), 3)
        );

        assertEquals(RATE, sut.getRate("USD"));

        assertEquals(List.of("request: USD", "response: 1400.50"), logs());
    }

    @Test
    void given_retry_wraps_logging_when_remote_fails_twice_then_log_every_attempt() {
        ExchangeRateClient sut = new RetryExchangeRateClient(
                new LoggingExchangeRateClient(new RemoteExchangeRateClient(2)), 3
        );

        assertEquals(RATE, sut.getRate("USD"));

        assertEquals(List.of(
                "request: USD", "error: connection timeout",
                "request: USD", "error: connection timeout",
                "request: USD", "response: 1400.50"
        ), logs());
    }

    @Test
    void given_failures_reach_max_attempts_when_get_rate_then_throw_exception() {
        ExchangeRateClient sut = new RetryExchangeRateClient(new RemoteExchangeRateClient(3), 3);

        assertThrows(IllegalStateException.class, () -> sut.getRate("USD"));
    }
}
