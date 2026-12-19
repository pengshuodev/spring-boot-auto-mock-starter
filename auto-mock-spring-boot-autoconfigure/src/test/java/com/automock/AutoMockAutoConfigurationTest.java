package com.automock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the conditional wiring of {@link AutoMockAutoConfiguration}:
 * everything stays off by default and each switch enables only its own beans.
 */
class AutoMockAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AutoMockAutoConfiguration.class));

    @Test
    void whenMasterSwitchIsMissing_nothingIsRegistered() {
        contextRunner.run(context -> {
            assertThat(context).doesNotHaveBean(AutoMockProperties.class);
            assertThat(context).doesNotHaveBean(DelayInterceptor.class);
            assertThat(context).doesNotHaveBean(ErrorInterceptor.class);
            assertThat(context).doesNotHaveBean("autoMockWebMvcConfigurer");
        });
    }

    @Test
    void whenMasterSwitchIsFalse_nothingIsRegistered() {
        contextRunner.withPropertyValues("auto-mock.enabled=false").run(context -> {
            assertThat(context).doesNotHaveBean(DelayInterceptor.class);
            assertThat(context).doesNotHaveBean(ErrorInterceptor.class);
            assertThat(context).doesNotHaveBean("autoMockWebMvcConfigurer");
        });
    }

    @Test
    void whenMasterSwitchIsOn_butFeatureSwitchesAreOff_onlyConfigurerIsRegistered() {
        contextRunner.withPropertyValues("auto-mock.enabled=true").run(context -> {
            assertThat(context).hasSingleBean(AutoMockProperties.class);
            assertThat(context).hasBean("autoMockWebMvcConfigurer");
            assertThat(context).doesNotHaveBean(DelayInterceptor.class);
            assertThat(context).doesNotHaveBean(ErrorInterceptor.class);
        });
    }

    @Test
    void whenAllSwitchesAreOn_beansAreRegisteredAndPropertiesBind() {
        contextRunner.withPropertyValues(
                "auto-mock.enabled=true",
                "auto-mock.delay.enabled=true",
                "auto-mock.delay.rate=0.25",
                "auto-mock.delay.min-ms=100",
                "auto-mock.delay.max-ms=300",
                "auto-mock.error.enabled=true",
                "auto-mock.error.rate=0.5",
                "auto-mock.error.status-code=503"
        ).run(context -> {
            assertThat(context).hasSingleBean(DelayInterceptor.class);
            assertThat(context).hasSingleBean(ErrorInterceptor.class);
            assertThat(context).hasBean("autoMockWebMvcConfigurer");

            AutoMockProperties properties = context.getBean(AutoMockProperties.class);
            assertThat(properties.isEnabled()).isTrue();
            assertThat(properties.getDelay().isEnabled()).isTrue();
            assertThat(properties.getDelay().getRate()).isEqualTo(0.25);
            assertThat(properties.getDelay().getMinMs()).isEqualTo(100);
            assertThat(properties.getDelay().getMaxMs()).isEqualTo(300);
            assertThat(properties.getError().isEnabled()).isTrue();
            assertThat(properties.getError().getRate()).isEqualTo(0.5);
            assertThat(properties.getError().getStatusCode()).isEqualTo(503);
        });
    }
}
