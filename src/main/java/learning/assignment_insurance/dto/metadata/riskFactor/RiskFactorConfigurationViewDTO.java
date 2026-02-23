package learning.assignment_insurance.dto.metadata.riskFactor;

import learning.assignment_insurance.generated.model.BuildingType;

import learning.assignment_insurance.util.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RiskFactorConfigurationViewDTO {
    private Long id;
    private RiskLevel level;
    private Long referenceId;
    private BuildingType buildingType;
    private BigDecimal adjustmentPercentage;
    private boolean active;
}
