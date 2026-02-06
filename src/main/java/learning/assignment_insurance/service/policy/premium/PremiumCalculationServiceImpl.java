package learning.assignment_insurance.service.policy.premium;

import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.service.policy.premium.strategies.PremiumAdjustmentStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class PremiumCalculationServiceImpl implements PremiumCalculationService {

    private final List<PremiumAdjustmentStrategy> strategies;

    public PremiumCalculationServiceImpl(List<PremiumAdjustmentStrategy> strategies) {
        this.strategies = strategies.stream()
                .sorted(Comparator.comparingInt(PremiumAdjustmentStrategy::order))
                .toList();
    }

    @Override
    public BigDecimal calculateFinalPremium(Policy policy, LocalDate asOfDate) {
        if (policy == null) throw new IllegalArgumentException("policy is required");
        if (asOfDate == null) throw new IllegalArgumentException("asOfDate is required");
        if (policy.getBasePremium() == null) throw new IllegalArgumentException("basePremium is required");
        if (policy.getBuilding() == null) throw new IllegalArgumentException("building is required");

        BigDecimal percentageSum = BigDecimal.ZERO;
        for (PremiumAdjustmentStrategy strategy : strategies) {
            BigDecimal adjustment = strategy.getAdjustment(policy, asOfDate);
            if (adjustment != null) {
                percentageSum = percentageSum.add(adjustment);
            }
        }

        BigDecimal finalPremium = policy.getBasePremium().multiply(BigDecimal.ONE.add(percentageSum));
        return finalPremium.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(readOnly = true)
    public void recalculatePolicyPremium(Policy policy, LocalDate asOfDate) {
        BigDecimal finalPremium = calculateFinalPremium(policy, asOfDate);
        policy.setFinalPremium(finalPremium);
    }
}
