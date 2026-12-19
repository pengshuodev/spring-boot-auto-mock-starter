package com.automock;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the auto-mock fault simulation layer.
 *
 * <p>All switches default to {@code false} so that enabling the starter on a
 * development profile never changes behaviour until it is explicitly turned on.</p>
 */
@ConfigurationProperties(prefix = "auto-mock")
public class AutoMockProperties {

    /** Master switch for the whole fault simulation layer. */
    private boolean enabled = false;

    /** Delay injection settings. */
    private final Delay delay = new Delay();

    /** Error injection settings. */
    private final ErrorInjection error = new ErrorInjection();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Delay getDelay() {
        return delay;
    }

    public ErrorInjection getError() {
        return error;
    }

    /** Settings for randomly delaying a request. */
    public static class Delay {

        /** Whether delay injection is active. */
        private boolean enabled = false;

        /** Probability in the range [0, 1] that a request is delayed. */
        private double rate = 0.0;

        /** Lower bound of the delay range in milliseconds. */
        private int minMs = 0;

        /** Upper bound of the delay range in milliseconds. */
        private int maxMs = 1000;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public double getRate() {
            return rate;
        }

        public void setRate(double rate) {
            this.rate = rate;
        }

        public int getMinMs() {
            return minMs;
        }

        public void setMinMs(int minMs) {
            this.minMs = minMs;
        }

        public int getMaxMs() {
            return maxMs;
        }

        public void setMaxMs(int maxMs) {
            this.maxMs = maxMs;
        }
    }

    /** Settings for injecting an HTTP error response. */
    public static class ErrorInjection {

        /** Whether error injection is active. */
        private boolean enabled = false;

        /** Probability in the range [0, 1] that a request fails. */
        private double rate = 0.0;

        /** HTTP status code sent when the fault is injected. */
        private int statusCode = 500;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public double getRate() {
            return rate;
        }

        public void setRate(double rate) {
            this.rate = rate;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public void setStatusCode(int statusCode) {
            this.statusCode = statusCode;
        }
    }
}
