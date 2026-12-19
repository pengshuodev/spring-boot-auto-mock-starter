package com.automock;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Injects a random delay into the request lifecycle with a configurable probability.
 *
 * <p>The actual pause is delegated to a {@link Sleeper} so the interceptor is
 * straightforward to unit test. Production instances use {@link Thread#sleep(long)}.</p>
 */
public class DelayInterceptor implements HandlerInterceptor {

    private final AutoMockProperties.Delay properties;
    private final Sleeper sleeper;

    public DelayInterceptor(AutoMockProperties.Delay properties) {
        this(properties, Thread::sleep);
    }

    DelayInterceptor(AutoMockProperties.Delay properties, Sleeper sleeper) {
        this.properties = properties;
        this.sleeper = sleeper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!properties.isEnabled() || !shouldApply(properties.getRate())) {
            return true;
        }
        try {
            sleeper.sleep(resolveDelayMillis());
        } catch (InterruptedException ex) {
            // Never swallow an interrupt, but do not turn a fault-layer pause into a 500 either.
            Thread.currentThread().interrupt();
        }
        return true;
    }

    /** Returns true when a fault should be applied for this request. */
    private boolean shouldApply(double rate) {
        return rate > 0.0 && ThreadLocalRandom.current().nextDouble() < rate;
    }

    /** Pick a delay uniformly within the configured [minMs, maxMs] range. */
    private long resolveDelayMillis() {
        long min = Math.max(0L, properties.getMinMs());
        long max = Math.max(min, properties.getMaxMs());
        if (max == min) {
            return min;
        }
        return ThreadLocalRandom.current().nextLong(min, max + 1);
    }
}
