package com.automock;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Auto-configuration for the auto-mock fault simulation layer.
 *
 * <p>The whole configuration is gated by {@code auto-mock.enabled=true}, and
 * each individual interceptor has its own switch. Everything is off by default.</p>
 */
@AutoConfiguration
@ConditionalOnClass(HandlerInterceptor.class)
@ConditionalOnProperty(prefix = "auto-mock", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(AutoMockProperties.class)
public class AutoMockAutoConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "auto-mock.delay", name = "enabled", havingValue = "true")
    public DelayInterceptor delayInterceptor(AutoMockProperties properties) {
        return new DelayInterceptor(properties.getDelay());
    }

    @Bean
    @ConditionalOnProperty(prefix = "auto-mock.error", name = "enabled", havingValue = "true")
    public ErrorInterceptor errorInterceptor(AutoMockProperties properties) {
        return new ErrorInterceptor(properties.getError());
    }

    @Bean
    public WebMvcConfigurer autoMockWebMvcConfigurer(ObjectProvider<DelayInterceptor> delayInterceptors,
                                                      ObjectProvider<ErrorInterceptor> errorInterceptors) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                DelayInterceptor delay = delayInterceptors.getIfAvailable();
                if (delay != null) {
                    registry.addInterceptor(delay).addPathPatterns("/**");
                }
                ErrorInterceptor error = errorInterceptors.getIfAvailable();
                if (error != null) {
                    registry.addInterceptor(error).addPathPatterns("/**");
                }
            }
        };
    }
}
