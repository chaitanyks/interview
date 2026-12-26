import java.time.*;

record Coupon(int percent, Instant end) {
    long apply(long cents, Clock clock) {
        if (!clock.instant().isBefore(end)) return cents;
        return cents - cents * percent / 100;
    }
}
