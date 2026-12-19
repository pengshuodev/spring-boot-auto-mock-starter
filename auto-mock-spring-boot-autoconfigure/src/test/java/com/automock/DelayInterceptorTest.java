package com.automock;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class DelayInterceptorTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Sleeper sleeper;

    private final Object handler = new Object();

    @Test
    void whenDisabled_shouldPassThroughWithoutSleeping() throws Exception {
        AutoMockProperties.Delay properties = delayProperties(false, 1.0, 10, 20);
        DelayInterceptor interceptor = new DelayInterceptor(properties, sleeper);

        assertTrue(interceptor.preHandle(request, response, handler));

        verifyNoInteractions(sleeper);
    }

    @Test
    void whenRateIsZero_shouldPassThroughWithoutSleeping() throws Exception {
        AutoMockProperties.Delay properties = delayProperties(true, 0.0, 10, 20);
        DelayInterceptor interceptor = new DelayInterceptor(properties, sleeper);

        assertTrue(interceptor.preHandle(request, response, handler));

        verifyNoInteractions(sleeper);
    }

    @Test
    void whenRateIsOne_shouldSleepWithinConfiguredRange() throws Exception {
        AutoMockProperties.Delay properties = delayProperties(true, 1.0, 10, 20);
        DelayInterceptor interceptor = new DelayInterceptor(properties, sleeper);

        assertTrue(interceptor.preHandle(request, response, handler));

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(sleeper).sleep(captor.capture());
        long slept = captor.getValue();
        assertTrue(slept >= 10 && slept <= 20, () -> "delay " + slept + "ms outside [10, 20]");
    }

    private static AutoMockProperties.Delay delayProperties(boolean enabled, double rate, int minMs, int maxMs) {
        AutoMockProperties.Delay properties = new AutoMockProperties.Delay();
        properties.setEnabled(enabled);
        properties.setRate(rate);
        properties.setMinMs(minMs);
        properties.setMaxMs(maxMs);
        return properties;
    }
}
