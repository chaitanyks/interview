/* LLD guide, section 5.2: Rate limiter */
package ratelimiter;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

interface RateLimiter {
    boolean allow(String client);
}

final class TokenBucketLimiter implements RateLimiter {
    private static final class Bucket {
        double tokens;
        long last;
        Bucket(double tokens, long last) { this.tokens = tokens; this.last = last; }
    }

    private final double capacity, tokensPerNano;
    private final LongSupplier clock;                       // System::nanoTime, or a fake in tests
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    TokenBucketLimiter(double capacity, double perSecond, LongSupplier clock) {
        this.capacity = capacity;
        this.tokensPerNano = perSecond / 1e9;
        this.clock = clock;
    }

    @Override public boolean allow(String client) {
        boolean[] allowed = {false};
        buckets.compute(client, (id, b) -> {                // one thread at a time for a client
            long now = clock.getAsLong();                   // in here, so it never goes backwards
            if (b == null) b = new Bucket(capacity, now);
            refill(b, now);
            if (b.tokens >= 1) { b.tokens -= 1; allowed[0] = true; }
            return b;
        });
        return allowed[0];
    }

    void sweep() {                                          // once a minute: forget full buckets
        for (String client : buckets.keySet())
            buckets.computeIfPresent(client, (id, b) -> {
                refill(b, clock.getAsLong());
                return b.tokens >= capacity ? null : b;     // null removes it
            });
    }

    private void refill(Bucket b, long now) {
        b.tokens = Math.min(capacity, b.tokens + (now - b.last) * tokensPerNano);
        b.last = now;
    }
}


final class SlidingWindowLimiter implements RateLimiter {
    private final int limit;
    private final long windowNanos;
    private final LongSupplier clock;
    private final ConcurrentHashMap<String, ArrayDeque<Long>> calls = new ConcurrentHashMap<>();

    SlidingWindowLimiter(int limit, long windowNanos, LongSupplier clock) {
        this.limit = limit;
        this.windowNanos = windowNanos;
        this.clock = clock;
    }

    @Override public boolean allow(String client) {
        ArrayDeque<Long> times = calls.computeIfAbsent(client, id -> new ArrayDeque<>());
        synchronized (times) {
            long now = clock.getAsLong();
            while (!times.isEmpty() && now - times.peekFirst() >= windowNanos) times.pollFirst();
            if (times.size() >= limit) return false;
            times.addLast(now);
            return true;
        }
    }
}
