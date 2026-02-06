package learning.assignment_insurance.service.policy.premium.strategies;

import learning.assignment_insurance.model.entity.metadata.FeeConfiguration;
import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.repository.FeeConfigurationRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class ActiveFeeAdjustmentStrategy implements PremiumAdjustmentStrategy {

    private final FeeConfigurationRepository feeRepository;

    public ActiveFeeAdjustmentStrategy(FeeConfigurationRepository feeRepository) {
        this.feeRepository = feeRepository;
    }

    @Override
    public BigDecimal getAdjustment(Policy policy, LocalDate asOfDate) {
        List<FeeConfiguration> activeFees = feeRepository.findActiveForDate(asOfDate);

        BigDecimal sum = BigDecimal.ZERO;
        for (FeeConfiguration fee : activeFees) {
            if (fee.getPercentage() != null) {
                sum = sum.add(fee.getPercentage());
            }
        }
        return sum;
    }

    @Override
    public int order() {
        return 10;
    }

    @Override
    public String name() {
        return "ActiveFees";
    }
}
