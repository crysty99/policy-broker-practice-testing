package learning.assignment_insurance.dto.building;

import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.util.BuildingType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BuildingDTO {

    private Long cityId;
    private Address address;
    private Integer constructionYear;
    private BuildingType buildingType;
    private Integer numberOfFloors;
    private Double surfaceArea;
    private BigDecimal insuredValue;
    private RiskIndicators riskIndicators;
}
