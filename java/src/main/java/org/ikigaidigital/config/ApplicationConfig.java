package org.ikigaidigital.config;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.service.TimeDepositService;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.ikigaidigital.domain.interest.BasicInterestRule;
import org.ikigaidigital.domain.interest.InterestRule;
import org.ikigaidigital.domain.interest.PremiumInterestRule;
import org.ikigaidigital.domain.interest.StudentInterestRule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;
import java.util.List;

/** Wires the framework-free domain and application code. A new plan is one more {@link InterestRule} bean. */
@Configuration(proxyBeanMethods = false)
class ApplicationConfig {

    @Bean
    InterestRule basicInterestRule() {
        return new BasicInterestRule();
    }

    @Bean
    InterestRule studentInterestRule() {
        return new StudentInterestRule();
    }

    @Bean
    InterestRule premiumInterestRule() {
        return new PremiumInterestRule();
    }

    @Bean
    TimeDepositCalculator timeDepositCalculator(List<InterestRule> interestRules) {
        return new TimeDepositCalculator(interestRules);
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
