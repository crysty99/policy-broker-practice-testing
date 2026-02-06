package learning.assignment_insurance.service.policy.premium.strategies;

import learning.assignment_insurance.model.entity.Policy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class BrokerCommissionAdjustmentStrategy implements PremiumAdjustmentStrategy {

    @Override
    public BigDecimal getAdjustment(Policy policy, LocalDate asOfDate) {
//        User broker = policy.getBroker();
//        if (broker == null) return BigDecimal.ZERO;

        BigDecimal commission = policy.getBrokerCommissionPercentage();
        if (commission == null) commission = policy.getBroker().getBrokerCommissionPercentage();
        return commission != null ? commission : BigDecimal.ZERO;
    }

    @Override
    public int order() {
        return 15;
    }

    @Override
    public String name() {
        return "BrokerCommission";
    }
}
