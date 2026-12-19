package com.automock;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Injects an HTTP error response with a configurable probability and aborts
 * the request by returning {@code false} from {@link #preHandle}.
 */
public class ErrorInterceptor implements HandlerInterceptor {

    private final AutoMockProperties.ErrorInjection properties;

    public ErrorInterceptor(AutoMockProperties.ErrorInjection properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!properties.isEnabled() || !shouldApply(properties.getRate())) {
            return true;
        }
        // Set the status and return false so the dispatcher stops right here without
        // triggering an /error dispatch that could re-enter this interceptor.
        response.setStatus(properties.getStatusCode());
        return false;
    }

    /** Returns true when a fault should be applied for this request. */
    private boolean shouldApply(double rate) {
        return rate > 0.0 && ThreadLocalRandom.current().nextDouble() < rate;
    }
}
