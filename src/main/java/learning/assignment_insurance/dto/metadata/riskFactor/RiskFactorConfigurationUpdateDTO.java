package learning.assignment_insurance.dto.metadata.riskFactor;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import learning.assignment_insurance.generated.model.BuildingType;

import learning.assignment_insurance.util.RiskLevel;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RiskFactorConfigurationUpdateDTO {

    private RiskLevel level;
    private Long referenceId;
    private BuildingType buildingType;

    @DecimalMin(value = "-1.0")
    @DecimalMax(value = "1.0")
    private BigDecimal adjustmentPercentage;

    private Boolean active;
}
