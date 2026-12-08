package org.ikigaidigital.domain.interest;

import java.util.List;

/**
 * The plans offered in production: the single list used by both {@code new TimeDepositCalculator()} and the
 * application wiring. To add or change a plan, write an {@link InterestRule} and list it here.
 */
public final class ProductionInterestRules {

    private ProductionInterestRules() {
    }

    public static List<InterestRule> all() {
        return List.of(new BasicInterestRule(), new StudentInterestRule(), new PremiumInterestRule());
    }
}
