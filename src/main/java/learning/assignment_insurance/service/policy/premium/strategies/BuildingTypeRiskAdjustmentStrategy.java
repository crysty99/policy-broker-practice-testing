package learning.assignment_insurance.service.policy.premium.strategies;

import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.model.entity.metadata.RiskFactorConfiguration;
import learning.assignment_insurance.repository.RiskFactorConfigurationRepository;
import learning.assignment_insurance.util.RiskLevel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class BuildingTypeRiskAdjustmentStrategy implements PremiumAdjustmentStrategy {

    private final RiskFactorConfigurationRepository riskRepository;

    public BuildingTypeRiskAdjustmentStrategy(RiskFactorConfigurationRepository riskRepository) {
        this.riskRepository = riskRepository;
    }

    @Override
    public BigDecimal getAdjustment(Policy policy, LocalDate asOfDate) {
        Building building = policy.getBuilding();
        if (building == null || building.getBuildingType() == null) {
            return BigDecimal.ZERO;
        }

        List<RiskFactorConfiguration> byType =
                riskRepository.findByActiveTrueAndLevelAndBuildingType(RiskLevel.BUILDING_TYPE, building.getBuildingType());

        BigDecimal sum = BigDecimal.ZERO;
        for (RiskFactorConfiguration risk : byType) {
            if (risk.getAdjustmentPercentage() != null) {
                sum = sum.add(risk.getAdjustmentPercentage());
            }
        }
        return sum;
    }

    @Override
    public int order() {
        return 30;
    }

    @Override
    public String name() {
        return "BuildingTypeRisk";
    }
}
