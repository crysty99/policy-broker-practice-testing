package learning.assignment_insurance.service.policy.premium;

import learning.assignment_insurance.model.entity.Policy;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PremiumCalculationService {
    BigDecimal calculateFinalPremium(Policy policy, LocalDate asOfDate);
    void recalculatePolicyPremium(Policy policy, LocalDate asOfDate);
}
