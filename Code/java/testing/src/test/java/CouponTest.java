import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.time.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CouponTest {
    final Clock noon = Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void anExpiredCouponChangesNothing() {
        var coupon = new Coupon(20, Instant.parse("2026-12-25T11:59:59Z"));
        assertEquals(10_000, coupon.apply(10_000, noon));
    }

    @ParameterizedTest
    @CsvSource({"10000, 8000", "99, 80", "0, 0"})
    void takesTwentyPercentOff(long before, long after) {
        var coupon = new Coupon(20, Instant.parse("2026-12-31T00:00:00Z"));
        assertEquals(after, coupon.apply(before, noon));
    }

    @Test
    void triesAgainWithTheSameKeyWhenTheAnswerIsLost() {
        var bank = mock(Bank.class);
        when(bank.charge("order-7", 500)).thenThrow(new BankTimeout()).thenReturn("paid");
        assertEquals("paid", new Checkout(bank).pay("order-7", 500));
        verify(bank, times(2)).charge("order-7", 500);      // the same key, so nobody pays twice
    }
}
