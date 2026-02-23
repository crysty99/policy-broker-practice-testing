package learning.assignment_insurance.dto.building;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.generated.model.BuildingType;

import lombok.Data;

import java.math.BigDecimal;
@Deprecated
@Data
public class BuildingCreateDTO {

    @NotNull(message = "cityId is required")
    private Long cityId;

    private Address address;

    @Min(value = 0, message = "Construction year must be valid")
    @Max(value = 9999, message = "Construction year must be valid")
    private Integer constructionYear = 0;

    @NotNull(message = "building type is required")
    private BuildingType buildingType;

    @Min(value = 1, message = "Number of floors must be valid")
    @Max(value = 9999, message = "Number of floors must be valid")
    private Integer numberOfFloors = 1;

    @DecimalMin(value = "0.0", message = "Surface area must be greater than 0")
    private Double surfaceArea = 0.0;

    @DecimalMin(value = "0.0", message = "Insured value must not be negative")
    private BigDecimal insuredValue = BigDecimal.ZERO;

    private RiskIndicators riskIndicators;
}
