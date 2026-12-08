package org.ikigaidigital.config;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.service.TimeDepositService;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.ikigaidigital.domain.interest.ProductionInterestRules;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Wires the framework-free domain and application code. Plans are not beans: they come from
 * {@link ProductionInterestRules}, so there is one list of production plans.
 */
@Configuration(proxyBeanMethods = false)
class ApplicationConfig {

    /** Built from {@link ProductionInterestRules}, the same list as {@code new TimeDepositCalculator()}. */
    @Bean
    TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator(ProductionInterestRules.all());
    }

    /** "Today" for the balance update. Uses the JVM's zone unless {@code time-deposits.time-zone} is set. */
    @Bean
    Clock clock(@Value("${time-deposits.time-zone:}") String timeZone) {
        return timeZone.isBlank() ? Clock.systemDefaultZone() : Clock.system(ZoneId.of(timeZone));
    }

    @Bean
    TimeDepositService timeDepositService(TimeDepositRepository repository, TimeDepositCalculator calculator,
                                          Clock clock) {
        return new TimeDepositService(repository, calculator, clock);
    }
}
