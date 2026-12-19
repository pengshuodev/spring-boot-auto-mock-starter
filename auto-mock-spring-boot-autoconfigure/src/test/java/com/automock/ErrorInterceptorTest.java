package com.automock;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class ErrorInterceptorTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private final Object handler = new Object();

    @Test
    void whenDisabled_shouldPassThroughWithoutTouchingResponse() throws Exception {
        AutoMockProperties.ErrorInjection properties = errorProperties(false, 1.0, 503);
        ErrorInterceptor interceptor = new ErrorInterceptor(properties);

        assertTrue(interceptor.preHandle(request, response, handler));

        verifyNoInteractions(response);
    }

    @Test
    void whenRateIsZero_shouldPassThroughWithoutTouchingResponse() throws Exception {
        AutoMockProperties.ErrorInjection properties = errorProperties(true, 0.0, 503);
        ErrorInterceptor interceptor = new ErrorInterceptor(properties);

        assertTrue(interceptor.preHandle(request, response, handler));

        verifyNoInteractions(response);
    }

    @Test
    void whenRateIsOne_shouldSetStatusAndAbortRequest() throws Exception {
        AutoMockProperties.ErrorInjection properties = errorProperties(true, 1.0, 503);
        ErrorInterceptor interceptor = new ErrorInterceptor(properties);

        assertFalse(interceptor.preHandle(request, response, handler));

        verify(response).setStatus(503);
        verifyNoMoreInteractions(response);
    }

    private static AutoMockProperties.ErrorInjection errorProperties(boolean enabled, double rate, int statusCode) {
        AutoMockProperties.ErrorInjection properties = new AutoMockProperties.ErrorInjection();
        properties.setEnabled(enabled);
        properties.setRate(rate);
        properties.setStatusCode(statusCode);
        return properties;
    }
}
