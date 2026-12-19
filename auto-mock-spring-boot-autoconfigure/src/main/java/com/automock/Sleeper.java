package com.automock;

/**
 * Strategy for pausing the current thread.
 *
 * <p>Extracted from {@link DelayInterceptor} so that delay behaviour can be
 * verified in unit tests without actually blocking a thread.</p>
 */
@FunctionalInterface
public interface Sleeper {

    /**
     * Pause the current thread for the given number of milliseconds.
     *
     * @param millis duration to sleep
     * @throws InterruptedException if the thread is interrupted while sleeping
     */
    void sleep(long millis) throws InterruptedException;
}
