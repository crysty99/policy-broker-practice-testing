package learning.assignment_insurance.dto.metadata.riskFactor;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import learning.assignment_insurance.generated.model.BuildingType;

import learning.assignment_insurance.util.RiskLevel;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RiskFactorConfigurationCreateDTO {

    @NotNull
    private RiskLevel level;

    /**
     * COUNTRY/COUNTY/CITY: id Country/County/City.
     * BUILDING_TYPE can be null.
     */
    private Long referenceId;

    private BuildingType buildingType;

    @NotNull
    @DecimalMin(value = "-1.0")
    @DecimalMax(value = "1.0")
    private BigDecimal adjustmentPercentage;

    @NotNull
    private Boolean active;
}
