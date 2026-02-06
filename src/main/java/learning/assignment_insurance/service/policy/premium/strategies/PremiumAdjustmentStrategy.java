package learning.assignment_insurance.service.policy.premium.strategies;

import learning.assignment_insurance.model.entity.Policy;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PremiumAdjustmentStrategy {

    BigDecimal getAdjustment(Policy policy, LocalDate asOfDate);

    int order();

    String name();
}
