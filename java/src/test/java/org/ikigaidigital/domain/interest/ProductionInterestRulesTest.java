package org.ikigaidigital.domain.interest;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProductionInterestRulesTest {

    @Test
    void listsTheThreeProductionPlans() {
        assertThat(ProductionInterestRules.all())
                .extracting(InterestRule::planType)
                .containsExactly("basic", "student", "premium");
    }
}
